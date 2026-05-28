package car.sharing.app.service.payment;

import car.sharing.app.dto.payment.PaymentDto;
import car.sharing.app.dto.payment.PaymentRequestDto;
import car.sharing.app.dto.payment.PaymentResponseDto;
import car.sharing.app.exception.DataProcessingException;
import car.sharing.app.exception.EntityNotFoundException;
import car.sharing.app.mapper.payment.PaymentMapper;
import car.sharing.app.model.Car;
import car.sharing.app.model.Payment;
import car.sharing.app.model.Rental;
import car.sharing.app.model.User;
import car.sharing.app.repository.CarRepository;
import car.sharing.app.repository.PaymentRepository;
import car.sharing.app.repository.RentalRepository;
import car.sharing.app.security.AuthenticationService;
import car.sharing.app.service.notification.NotificationService;
import car.sharing.app.service.payment.calculator.PaymentCalculator;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StripePaymentService implements PaymentService {
    private final List<PaymentCalculator> calculators;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final NotificationService notificationService;
    private final AuthenticationService authenticationService;
    @Value("${stripe.success.url}")
    private String stripeSuccessUrl;
    @Value("${stripe.cancel.url}")
    private String stripeCancelUrl;

    @Override
    public PaymentResponseDto createPaymentSession(PaymentRequestDto requestDto)
            throws StripeException, MalformedURLException {
        User user = authenticationService.getAuthenticatedUser();
        Rental rental = rentalRepository.findById(requestDto.getRentalId()).orElseThrow(
                () -> new EntityNotFoundException(
                        "Can't find rental by id " + requestDto.getRentalId()
                ));
        if (!authenticationService.isManager(user) && !rental.getUserId().equals(user.getId())) {
            throw new DataProcessingException("You can only pay for your rent.");
        }
        if (!authenticationService.isManager(user)
                && requestDto.getType().equals(Payment.Type.FINE)) {
            throw new DataProcessingException("Only manager can create fine");
        }
        boolean isAlreadyPayed = paymentRepository.existsByRentalIdAndTypeAndStatus(
                requestDto.getRentalId(), requestDto.getType(), Payment.Status.PAID);
        if (isAlreadyPayed) {
            throw new DataProcessingException(
                    "This " + requestDto.getType() + " is already paid for this rental id "
                            + requestDto.getRentalId());
        }
        Car car = carRepository.findById(rental.getCarId()).orElseThrow(
                () -> new EntityNotFoundException("Can't find car by id " + rental.getCarId())
        );
        if (requestDto.getType() == Payment.Type.FINE) {
            if (!rental.getActualReturnDate().isAfter(rental.getReturnDate())) {
                throw new DataProcessingException(
                        "Cannot create fine: rental was not overdue for rental id "
                                + rental.getId()
                );
            }
        }

        PaymentCalculator calculator = calculators.stream()
                .filter(c -> c.getType() == requestDto.getType())
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Calculator not found for this payment type " + requestDto.getType()));
        BigDecimal amountToPay = calculator.calculate(rental, car);
        Long amountInCents = amountToPay.multiply(BigDecimal.valueOf(100)).longValue();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(stripeSuccessUrl)
                .setCancelUrl(stripeCancelUrl)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("usd")
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams
                                                                .LineItem
                                                                .PriceData
                                                                .ProductData
                                                                .builder()
                                                                .setName(
                                                                        "Rental #" + rental.getId()
                                                                )
                                                                .setDescription(
                                                                        "Car: " + car.getModel()
                                                                )
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .build();
        Session session = Session.create(params);

        Payment payment = new Payment();
        payment.setRentalId(rental.getId());
        payment.setSessionUrl(new URL(session.getUrl()));
        payment.setSessionId(session.getId());
        payment.setAmountToPay(amountToPay);
        payment.setStatus(Payment.Status.PENDING);
        payment.setType(requestDto.getType());

        paymentRepository.save(payment);

        PaymentResponseDto paymentResponseDto = new PaymentResponseDto();
        paymentResponseDto.setPaymentUrl(session.getUrl());
        paymentResponseDto.setSessionId(session.getId());
        paymentResponseDto.setAmount(amountToPay);
        String message = String.format(
                "✅ <b>Payment created</b>\n\n"
                        + "Rental ID: <code>%d</code>\n"
                        + "Amount to pay: <b>$%.2f</b>\n\n"
                        + "<a href=\"%s\">Click here to pay for your rental</a>",
                requestDto.getRentalId(), amountToPay, session.getUrl()
        );
        notificationService.sendMessage(message);
        return paymentResponseDto;
    }

    @Override
    public void handleSuccess(String sessionId) throws StripeException {
        Payment payment = paymentRepository.findBySessionId(sessionId).orElseThrow(
                () -> new EntityNotFoundException("Can't find payment by session id " + sessionId)
        );
        Session session = Session.retrieve(sessionId);
        if (!session.getPaymentStatus().equals("paid")) {
            throw new DataProcessingException("Session is not paid");
        }
        payment.setStatus(Payment.Status.PAID);
        paymentRepository.save(payment);

        String message = String.format(
                "<b>✅ New payment confirmed!</b>\n"
                        + "Rental ID: <code>%d</code>\n"
                        + "Amount to pay: <b>$%.2f</b>\n"
                        + "Type: %s",
                payment.getRentalId(), payment.getAmountToPay(), payment.getType()
        );
        notificationService.sendMessage(message);
    }

    @Override
    public Page<PaymentDto> findPayments(Long userId, Pageable pageable) {
        User user = authenticationService.getAuthenticatedUser();
        boolean isManager = authenticationService.isManager(user);
        Long targetUserId = (isManager && userId != null) ? userId : user.getId();
        Page<Payment> page = paymentRepository.findAllByUserId(targetUserId, pageable);
        return page.map(paymentMapper::toDto);
    }

}
