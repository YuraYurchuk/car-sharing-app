package car.sharing.app.controller;

import car.sharing.app.dto.payment.PaymentDto;
import car.sharing.app.dto.payment.PaymentRequestDto;
import car.sharing.app.dto.payment.PaymentResponseDto;
import car.sharing.app.service.payment.PaymentService;
import com.stripe.exception.StripeException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.MalformedURLException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Management",
        description = "Endpoints for managing car sharing payments and Stripe sessions")
public class PaymentsController {
    private final PaymentService paymentService;

    @GetMapping()
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get payments",
            description = "Retrieve a paginated list of payments. "
                    + "Customers can see only their own payments, "
                    + "while Managers can filter by user ID.")
    public Page<PaymentDto> findPayment(
            @RequestParam(name = "user_id", required = false)
            @Parameter(description = "User ID to filter payments (Manager only)") Long userId,
            Pageable pageable
    ) {
        return paymentService.findPayments(userId, pageable);
    }

    @PostMapping()
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create payment session",
            description = "Create a new Stripe checkout session for a rental")
    public PaymentResponseDto createPayment(@RequestBody PaymentRequestDto requestDto)
            throws StripeException, MalformedURLException {
        return paymentService.createPaymentSession(requestDto);
    }

    @GetMapping("/success")
    @Operation(summary = "Handle successful payment",
            description = "Callback endpoint triggered by "
                    + "Stripe upon successful checkout completion")
    public String handleSuccess(
            @RequestParam("session_id")
            @Parameter(description = "Stripe checkout session ID") String sessionId
    ) throws StripeException {
        paymentService.handleSuccess(sessionId);
        return "Thank you! The payment was successful.";
    }

    @GetMapping("/cancel")
    @Operation(summary = "Handle canceled payment",
            description = "Callback endpoint triggered when a user "
                    + "cancels their Stripe checkout session")
    public String handleCanceled() {
        return "The payment has been canceled. You can try again later.";
    }
}
