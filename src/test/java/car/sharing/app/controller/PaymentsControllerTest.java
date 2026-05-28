package car.sharing.app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import car.sharing.app.dto.payment.PaymentDto;
import car.sharing.app.dto.payment.PaymentRequestDto;
import car.sharing.app.dto.payment.PaymentResponseDto;
import car.sharing.app.model.Payment;
import car.sharing.app.service.payment.PaymentService;
import java.math.BigDecimal;
import java.net.URI;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

public class PaymentsControllerTest extends AbstractControllerTest {

    @MockitoBean
    private PaymentService paymentService;

    @Test
    @DisplayName("findPayment: Success - returns paginated payments for Customer")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void findPayment_AsCustomer_ReturnsPageOfPayments() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        PaymentDto paymentDto = new PaymentDto(
                1L,
                Payment.Status.PENDING,
                Payment.Type.PAYMENT,
                1L,
                URI.create("https://checkout.stripe.com/pay/cs_test_123").toURL(),
                "cs_test_123",
                BigDecimal.valueOf(150.00)
        );

        PageImpl<PaymentDto> paymentPage = new PageImpl<>(Collections
                .singletonList(paymentDto), pageable, 1);

        when(paymentService.findPayments(null, pageable)).thenReturn(paymentPage);

        mockMvc.perform(get("/payments")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].sessionUrl")
                        .value("https://checkout.stripe.com/pay/cs_test_123"));
    }

    @Test
    @DisplayName("findPayment: Success - Manager filters payments by User ID")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    void findPayment_AsManagerWithUserId_ReturnsFilteredPayments() throws Exception {
        Long userId = 5L;
        Pageable pageable = PageRequest.of(0, 10);
        PageImpl<PaymentDto> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(paymentService.findPayments(eq(userId), any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/payments")
                        .param("user_id", userId.toString())
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    @DisplayName("createPayment: Success - returns Stripe session details")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void createPayment_ValidRequest_ReturnsPaymentResponseDto() throws Exception {
        PaymentRequestDto requestDto = new PaymentRequestDto();
        requestDto.setRentalId(1L);
        requestDto.setType(Payment.Type.PAYMENT);

        PaymentResponseDto responseDto = new PaymentResponseDto();
        responseDto.setPaymentUrl("https://checkout.stripe.com/pay/cs_test_123");
        responseDto.setSessionId("cs_test_123");
        responseDto.setAmount(BigDecimal.valueOf(200.00));

        when(paymentService.createPaymentSession(any(PaymentRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(post("/payments")
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentUrl")
                        .value("https://checkout.stripe.com/pay/cs_test_123"))
                .andExpect(jsonPath("$.sessionId").value("cs_test_123"))
                .andExpect(jsonPath("$.amount").value(BigDecimal.valueOf(200.00)));
    }

    @Test
    @DisplayName("handleSuccess: Success - processes successful webhook/callback")
    void handleSuccess_ValidSessionId_ReturnsThankYouMessage() throws Exception {
        String sessionId = "cs_test_b1a2c3";

        doNothing().when(paymentService).handleSuccess(sessionId);

        mockMvc.perform(get("/payments/success")
                        .param("session_id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Thank you! The payment was successful."));
    }

    @Test
    @DisplayName("handleCanceled: Success - returns cancel message")
    void handleCanceled_ReturnsCancelMessage() throws Exception {
        mockMvc.perform(get("/payments/cancel")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("The payment has been canceled. You can try again later."));
    }
}
