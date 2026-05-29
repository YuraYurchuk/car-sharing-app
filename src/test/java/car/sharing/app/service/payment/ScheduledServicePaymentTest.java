package car.sharing.app.service.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import car.sharing.app.model.Payment;
import car.sharing.app.repository.PaymentRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScheduledServicePaymentTest {
    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private ScheduledServicePayment scheduledServicePayment;

    private Payment pendingPayment;

    @BeforeEach
    void setUp() {
        pendingPayment = new Payment();
        pendingPayment.setId(1L);
        pendingPayment.setSessionId("session_123");
        pendingPayment.setStatus(Payment.Status.PENDING);
    }

    @Test
    @DisplayName("No pending payments — repository save never called")
    void checkPaymentsExpiration_NoPendingPayments_DoesNothing() {
        when(paymentRepository.findAllByStatus(
                eq(Payment.Status.PENDING)))
                .thenReturn(List.of());

        scheduledServicePayment.checkPaymentsExpiration();

        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Stripe session is expired — payment status set to EXPIRED")
    void checkPaymentsExpiration_SessionExpired_SetsPaymentExpired() throws StripeException {
        when(paymentRepository.findAllByStatus(
                eq(Payment.Status.PENDING)))
                .thenReturn(List.of(pendingPayment));

        Session mockSession = mock(Session.class);
        when(mockSession.getStatus()).thenReturn("expired");

        try (MockedStatic<Session> mockedStatic = mockStatic(Session.class)) {
            mockedStatic.when(() -> Session.retrieve("session_123")).thenReturn(mockSession);

            scheduledServicePayment.checkPaymentsExpiration();

            assertEquals(Payment.Status.EXPIRED, pendingPayment.getStatus());
            verify(paymentRepository, times(1)).save(pendingPayment);
            verifyNoMoreInteractions(paymentRepository);
        }
    }

    @Test
    @DisplayName("Stripe throws StripeException — RuntimeException is thrown")
    void checkPaymentsExpiration_StripeException_ThrowsRuntimeException() {
        when(paymentRepository.findAllByStatus(
                eq(Payment.Status.PENDING)))
                .thenReturn(List.of(pendingPayment));

        try (MockedStatic<Session> mockedStatic = mockStatic(Session.class)) {
            mockedStatic.when(() -> Session.retrieve("session_123"))
                    .thenThrow(mock(StripeException.class));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> scheduledServicePayment.checkPaymentsExpiration());

            String expected = "Error retrieving Stripe session "
                    + "for payment ID: 1";

            assertEquals(expected, ex.getMessage());
            verify(paymentRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("Multiple payments — only expired ones are saved")
    void checkPaymentsExpiration_MultiplePayments_SavesOnlyExpired() throws StripeException {
        Payment expiredPayment = new Payment();
        expiredPayment.setId(2L);
        expiredPayment.setSessionId("session_expired");
        expiredPayment.setStatus(Payment.Status.PENDING);

        Payment openPayment = new Payment();
        openPayment.setId(3L);
        openPayment.setSessionId("session_open");
        openPayment.setStatus(Payment.Status.PENDING);

        when(paymentRepository.findAllByStatus(
                eq(Payment.Status.PENDING)))
                .thenReturn(List.of(expiredPayment, openPayment));

        Session expiredSession = mock(Session.class);
        when(expiredSession.getStatus()).thenReturn("expired");

        Session openSession = mock(Session.class);
        when(openSession.getStatus()).thenReturn("open");

        try (MockedStatic<Session> mockedStatic = mockStatic(Session.class)) {
            mockedStatic.when(() -> Session.retrieve("session_expired")).thenReturn(expiredSession);
            mockedStatic.when(() -> Session.retrieve("session_open")).thenReturn(openSession);

            scheduledServicePayment.checkPaymentsExpiration();

            assertEquals(Payment.Status.EXPIRED, expiredPayment.getStatus());
            assertEquals(Payment.Status.PENDING, openPayment.getStatus());
            verify(paymentRepository, times(1)).save(expiredPayment);
            verify(paymentRepository, never()).save(openPayment);
        }
    }
}
