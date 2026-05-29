package car.sharing.app.service.notification;

import car.sharing.app.model.Rental;

public interface NotificationService {
    void sendMessage(String message);

    void sendMessageWhenCreatedNewRental(Rental rental);
}
