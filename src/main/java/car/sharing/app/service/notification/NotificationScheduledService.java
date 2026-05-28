package car.sharing.app.service.notification;

import car.sharing.app.model.Rental;
import car.sharing.app.repository.RentalRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationScheduledService {
    private final RentalRepository rentalRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 12 21 * * *")
    public void checkOverdueRentals() {
        List<Rental> overdueRentals = rentalRepository
                .findAllByReturnDateBeforeAndActualReturnDateIsNull(LocalDateTime.now());
        if (overdueRentals.isEmpty()) {
            notificationService.sendMessage("No overdue rent today!");
            return;
        }

        StringBuilder message = new StringBuilder(
                "Return date is tomorrow or earlier, and the car is still not returned.\n\n"
                        + "Overdue rentals:*\n"
        );
        for (Rental rental : overdueRentals) {
            message.append("\n Rental: ").append(rental.getId())
                    .append("\n User id: ").append(rental.getUserId())
                    .append("\n Should have returned: ").append(rental.getReturnDate())
                    .append("\n--------------------------\n");
        }
        notificationService.sendMessage(message.toString());
    }
}
