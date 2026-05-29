package car.sharing.app.service.payment;

import car.sharing.app.dto.payment.PaymentDto;
import car.sharing.app.dto.payment.PaymentRequestDto;
import car.sharing.app.dto.payment.PaymentResponseDto;
import com.stripe.exception.StripeException;
import java.net.MalformedURLException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentService {
    PaymentResponseDto createPaymentSession(PaymentRequestDto requestDto)
            throws StripeException, MalformedURLException;

    void handleSuccess(String sessionId) throws StripeException;

    Page<PaymentDto> findPayments(Long userId, Pageable pageable);
}
