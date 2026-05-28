package car.sharing.app.service.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class StripePaymentServiceTest {
    private static User regularUser;
    private static User managerUser;
    private static Car car;
    @Mock
    private AuthenticationService authenticationService;
    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private CarRepository carRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private PaymentCalculator paymentCalculator;
    private StripePaymentService paymentService;
    private Rental rental;
    private PaymentRequestDto requestDto;
    private Payment payment;
    private Pageable pageable;

    @BeforeAll
    static void beforeAll() {
        regularUser = new User();
        regularUser.setId(1L);

        managerUser = new User();
        managerUser.setId(2L);

        car = new Car();
        car.setId(1L);
        car.setModel("Toyota Camry");
        car.setDailyFee(BigDecimal.valueOf(50.00));
    }

    @BeforeEach
    void setUp() {
        paymentService = new StripePaymentService(
                List.of(paymentCalculator),
                paymentRepository,
                paymentMapper,
                rentalRepository,
                carRepository,
                notificationService,
                authenticationService
        );
        ReflectionTestUtils.setField(paymentService, "stripeSuccessUrl",
                "http://localhost:8080/payments/success");
        ReflectionTestUtils.setField(paymentService, "stripeCancelUrl",
                "http://localhost:8080/payments/cancel");

        rental = new Rental();
        rental.setId(1L);
        rental.setUserId(1L);
        rental.setCarId(1L);
        rental.setRentalDate(LocalDateTime.of(2025, 1, 1, 12, 0));
        rental.setReturnDate(LocalDateTime.of(2025, 1, 10, 12, 0));
        rental.setActualReturnDate(LocalDateTime.of(2025, 1, 13, 12, 0));

        requestDto = new PaymentRequestDto();
        requestDto.setRentalId(1L);
        requestDto.setType(Payment.Type.PAYMENT);

        payment = new Payment();
        payment.setId(1L);
        payment.setRentalId(1L);
        payment.setSessionId("session_123");
        payment.setAmountToPay(BigDecimal.valueOf(150.00));
        payment.setType(Payment.Type.PAYMENT);
        payment.setStatus(Payment.Status.PENDING);

        pageable = Pageable.ofSize(10);
    }

    @Test
    @DisplayName("Successfully creates regular payment session")
    void createPaymentSession_RegularPayment_ReturnsResponseDto()
            throws StripeException, MalformedURLException {
        when(authenticationService.getAuthenticatedUser()).thenReturn(regularUser);
        when(authenticationService.isManager(regularUser)).thenReturn(false);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(paymentRepository.existsByRentalIdAndTypeAndStatus(
                1L, Payment.Type.PAYMENT, Payment.Status.PAID)).thenReturn(false);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(paymentCalculator.getType()).thenReturn(Payment.Type.PAYMENT);
        when(paymentCalculator.calculate(rental, car)).thenReturn(BigDecimal.valueOf(150.00));

        Session mockSession = mock(Session.class);
        when(mockSession.getUrl()).thenReturn("https://stripe.com/pay/session_123");
        when(mockSession.getId()).thenReturn("session_123");

        try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {
            mockedSession.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenReturn(mockSession);

            PaymentResponseDto result = paymentService.createPaymentSession(requestDto);

            assertNotNull(result);
            assertEquals("https://stripe.com/pay/session_123", result.getPaymentUrl());
            assertEquals("session_123", result.getSessionId());
            assertEquals(0, BigDecimal.valueOf(150.00).compareTo(result.getAmount()));
            verify(paymentRepository).save(any(Payment.class));
            verify(notificationService).sendMessage(anyString());
        }
    }

    @Test
    @DisplayName("Manager successfully creates fine session")
    void createPaymentSession_ManagerCreatesFine_ReturnsResponseDto()
            throws StripeException, MalformedURLException {
        requestDto.setType(Payment.Type.FINE);

        when(authenticationService.getAuthenticatedUser()).thenReturn(managerUser);
        when(authenticationService.isManager(managerUser)).thenReturn(true);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(paymentRepository.existsByRentalIdAndTypeAndStatus(
                1L, Payment.Type.FINE, Payment.Status.PAID)).thenReturn(false);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(paymentCalculator.getType()).thenReturn(Payment.Type.FINE);
        when(paymentCalculator.calculate(rental, car)).thenReturn(BigDecimal.valueOf(300.00));

        Session mockSession = mock(Session.class);
        when(mockSession.getUrl()).thenReturn("https://stripe.com/pay/session_456");
        when(mockSession.getId()).thenReturn("session_456");

        try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {
            mockedSession.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenReturn(mockSession);

            PaymentResponseDto result = paymentService.createPaymentSession(requestDto);

            assertNotNull(result);
            assertEquals(0, BigDecimal.valueOf(300.00).compareTo(result.getAmount()));
            verify(paymentRepository).save(any(Payment.class));
        }
    }

    @Test
    @DisplayName("User tries to pay for someone else's rental — throws DataProcessingException")
    void createPaymentSession_UserPaysForOthersRental_ThrowsException() {
        rental.setUserId(99L);

        when(authenticationService.getAuthenticatedUser()).thenReturn(regularUser);
        when(authenticationService.isManager(regularUser)).thenReturn(false);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        DataProcessingException ex = assertThrows(DataProcessingException.class,
                () -> paymentService.createPaymentSession(requestDto));

        String expected = "You can only pay for your rent.";
        String actual = ex.getMessage();

        assertEquals(expected, actual);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Non-manager tries to create fine — throws DataProcessingException")
    void createPaymentSession_NonManagerCreatesFine_ThrowsException() {
        requestDto.setType(Payment.Type.FINE);

        when(authenticationService.getAuthenticatedUser()).thenReturn(regularUser);
        when(authenticationService.isManager(regularUser)).thenReturn(false);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        DataProcessingException ex = assertThrows(DataProcessingException.class,
                () -> paymentService.createPaymentSession(requestDto));

        String expected = "Only manager can create fine";
        String actual = ex.getMessage();

        assertEquals(expected, actual);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Payment already paid — throws DataProcessingException")
    void createPaymentSession_AlreadyPaid_ThrowsException() {
        when(authenticationService.getAuthenticatedUser()).thenReturn(regularUser);
        when(authenticationService.isManager(regularUser)).thenReturn(false);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(paymentRepository.existsByRentalIdAndTypeAndStatus(
                1L, Payment.Type.PAYMENT, Payment.Status.PAID)).thenReturn(true);

        DataProcessingException ex = assertThrows(DataProcessingException.class,
                () -> paymentService.createPaymentSession(requestDto));

        String expected = "This PAYMENT is already paid for this rental id 1";
        String actual = ex.getMessage();

        assertEquals(expected, actual);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rental not found — throws EntityNotFoundException")
    void createPaymentSession_RentalNotFound_ThrowsException() {
        when(authenticationService.getAuthenticatedUser()).thenReturn(regularUser);
        when(rentalRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> paymentService.createPaymentSession(requestDto));
    }

    @Test
    @DisplayName("Car not found — throws EntityNotFoundException")
    void createPaymentSession_CarNotFound_ThrowsException() {
        when(authenticationService.getAuthenticatedUser()).thenReturn(regularUser);
        when(authenticationService.isManager(regularUser)).thenReturn(false);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(paymentRepository.existsByRentalIdAndTypeAndStatus(
                1L, Payment.Type.PAYMENT, Payment.Status.PAID)).thenReturn(false);
        when(carRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> paymentService.createPaymentSession(requestDto));
    }

    @Test
    @DisplayName("Fine for non-overdue rental — throws DataProcessingException")
    void createPaymentSession_FineForNonOverdueRental_ThrowsException() {
        requestDto.setType(Payment.Type.FINE);
        rental.setActualReturnDate(LocalDateTime.of(2025, 1, 9, 12, 0)); // повернув раніше

        when(authenticationService.getAuthenticatedUser()).thenReturn(managerUser);
        when(authenticationService.isManager(managerUser)).thenReturn(true);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(paymentRepository.existsByRentalIdAndTypeAndStatus(
                1L, Payment.Type.FINE, Payment.Status.PAID)).thenReturn(false);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        DataProcessingException ex = assertThrows(DataProcessingException.class,
                () -> paymentService.createPaymentSession(requestDto));

        String expected = "Cannot create fine: rental was not overdue for rental id 1";
        String actual = ex.getMessage();

        assertEquals(expected, actual);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("handleSuccess — session is paid, payment status set to PAID")
    void handleSuccess_SessionIsPaid_SetsPaymentPaid() throws StripeException {
        when(paymentRepository.findBySessionId("session_123")).thenReturn(Optional.of(payment));

        Session mockSession = mock(Session.class);
        when(mockSession.getPaymentStatus()).thenReturn("paid");

        try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {
            mockedSession.when(() -> Session.retrieve("session_123")).thenReturn(mockSession);

            paymentService.handleSuccess("session_123");

            assertEquals(Payment.Status.PAID, payment.getStatus());
            verify(paymentRepository).save(payment);
            verify(notificationService).sendMessage(anyString());
        }
    }

    @Test
    @DisplayName("handleSuccess — payment not found, throws EntityNotFoundException")
    void handleSuccess_PaymentNotFound_ThrowsEntityNotFoundException() {
        when(paymentRepository.findBySessionId("session_123")).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> paymentService.handleSuccess("session_123"));

        String expected = "Can't find payment by session id session_123";
        String actual = ex.getMessage();

        assertEquals(expected, actual);
        verify(paymentRepository, never()).save(any());
        verify(notificationService, never()).sendMessage(anyString());
    }

    @Test
    @DisplayName("handleSuccess — session not paid, throws DataProcessingException")
    void handleSuccess_SessionNotPaid_ThrowsDataProcessingException() throws StripeException {
        payment.setStatus(Payment.Status.PENDING);

        when(paymentRepository.findBySessionId("session_123")).thenReturn(Optional.of(payment));

        Session mockSession = mock(Session.class);
        when(mockSession.getPaymentStatus()).thenReturn("unpaid");

        try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {
            mockedSession.when(() -> Session.retrieve("session_123")).thenReturn(mockSession);

            DataProcessingException ex = assertThrows(DataProcessingException.class,
                    () -> paymentService.handleSuccess("session_123"));

            String expected = "Session is not paid";
            String actual = ex.getMessage();

            assertEquals(expected, actual);
            assertEquals(Payment.Status.PENDING, payment.getStatus());
            verify(paymentRepository, never()).save(any());
            verify(notificationService, never()).sendMessage(anyString());
        }
    }

    @Test
    @DisplayName("findPayments — manager with userId, returns payments for target user")
    void findPayments_ManagerWithUserId_ReturnsTargetUserPayments() {
        PaymentDto paymentDto = paymentMapper.toDto(payment);
        Page<Payment> paymentPage = new PageImpl<>(List.of(payment));

        when(authenticationService.getAuthenticatedUser()).thenReturn(managerUser);
        when(authenticationService.isManager(managerUser)).thenReturn(true);
        when(paymentRepository.findAllByUserId(1L, pageable)).thenReturn(paymentPage);
        when(paymentMapper.toDto(payment)).thenReturn(paymentDto);

        Page<PaymentDto> result = paymentService.findPayments(1L, pageable);

        assertEquals(1, result.getTotalElements());
        verify(paymentRepository).findAllByUserId(1L, pageable);
    }

    @Test
    @DisplayName("findPayments — manager without userId, returns own payments")
    void findPayments_ManagerWithoutUserId_ReturnsOwnPayments() {
        Page<Payment> paymentPage = new PageImpl<>(List.of());

        when(authenticationService.getAuthenticatedUser()).thenReturn(managerUser);
        when(authenticationService.isManager(managerUser)).thenReturn(true);
        when(paymentRepository.findAllByUserId(
                managerUser.getId(), pageable))
                .thenReturn(paymentPage);

        paymentService.findPayments(null, pageable);

        verify(paymentRepository).findAllByUserId(managerUser.getId(), pageable);
    }

    @Test
    @DisplayName("findPayments — regular user, always returns own payments ignoring userId param")
    void findPayments_RegularUser_ReturnsOwnPayments() {
        PaymentDto paymentDto = paymentMapper.toDto(payment);
        Page<Payment> paymentPage = new PageImpl<>(List.of(payment));

        when(authenticationService.getAuthenticatedUser()).thenReturn(regularUser);
        when(authenticationService.isManager(regularUser)).thenReturn(false);
        when(paymentRepository.findAllByUserId(
                regularUser.getId(), pageable))
                .thenReturn(paymentPage);
        when(paymentMapper.toDto(payment)).thenReturn(paymentDto);

        Page<PaymentDto> result = paymentService.findPayments(99L, pageable);

        assertEquals(1, result.getTotalElements());
        verify(paymentRepository).findAllByUserId(regularUser.getId(), pageable);
        verify(paymentRepository, never()).findAllByUserId(99L, pageable);
    }
}
