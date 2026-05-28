package car.sharing.app.service.notification;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import car.sharing.app.model.Rental;
import car.sharing.app.notification.TelegramNotificationBot;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TelegramNotificationServiceTest {
    @Mock
    private TelegramNotificationBot telegramNotificationBot;

    @InjectMocks
    private TelegramNotificationService telegramNotificationService;
    private Rental rental;

    @BeforeEach
    void setUp() {
        rental = new Rental()
                .setUserId(1L)
                .setCarId(1L)
                .setReturnDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("Send notification when new rental created - Success")
    void sendMessageWhenCreatedNewRental_validRental_shouldSendMessage() {
        String userId = rental.getUserId().toString();
        String carId = rental.getCarId().toString();
        LocalDateTime dateTime = rental.getReturnDate();

        telegramNotificationService.sendMessageWhenCreatedNewRental(rental);

        verify(telegramNotificationBot, times(1))
                .sendMessage(argThat(message ->
                        message.contains("🆕 New rental created!")
                                && message.contains("User ID: " + userId)
                                && message.contains("Car ID: " + carId)
                                && message.contains("Return Date: " + dateTime)
                ));
    }
}
