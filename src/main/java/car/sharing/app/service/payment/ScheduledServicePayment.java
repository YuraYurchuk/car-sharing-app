package car.sharing.app.service.payment;

import car.sharing.app.model.Payment;
import car.sharing.app.repository.PaymentRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScheduledServicePayment {
    private final PaymentRepository paymentRepository;

    @Scheduled(cron = "0 * * * * *")
    public void checkPaymentsExpiration() {
        List<Payment> checkExpiredPayments = paymentRepository.findAllByStatus(
                Payment.Status.PENDING);
        if (checkExpiredPayments.isEmpty()) {
            return;
        }
        for (Payment payment : checkExpiredPayments) {
            try {
                Session session = Session.retrieve(payment.getSessionId());
                if ("expired".equals(session.getStatus())) {
                    payment.setStatus(Payment.Status.EXPIRED);
                    paymentRepository.save(payment);
                }
            } catch (StripeException e) {
                throw new RuntimeException(("Error retrieving Stripe session"
                        + " for payment ID: " + payment.getId()), e);
            }
        }
    }
}
