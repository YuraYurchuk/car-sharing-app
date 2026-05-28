package car.sharing.app.service.notification;

import car.sharing.app.model.Rental;
import car.sharing.app.notification.TelegramNotificationBot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelegramNotificationService implements NotificationService {
    private final TelegramNotificationBot telegramBot;

    @Override
    public void sendMessage(String message) {
        telegramBot.sendMessage(message);
    }

    @Override
    public void sendMessageWhenCreatedNewRental(Rental rental) {
        telegramBot.sendMessage("🆕 New rental created! \n"
                + "User ID: " + rental.getUserId() + "\n"
                + "Car ID: " + rental.getCarId() + "\n"
                + "Return Date: " + rental.getReturnDate());
    }
}
