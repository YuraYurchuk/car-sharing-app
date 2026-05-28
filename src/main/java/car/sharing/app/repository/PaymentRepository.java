package car.sharing.app.repository;

import car.sharing.app.model.Payment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    @Query("SELECT p FROM Payment p JOIN Rental r ON p.rentalId = r.id WHERE r.userId = :userId")
    Page<Payment> findAllByUserId(@Param("userId") Long userId, Pageable pageable);

    boolean existsByRentalIdAndTypeAndStatus(
            Long rentalId, Payment.Type type, Payment.Status status
    );

    Optional<Payment> findBySessionId(String sessionId);

    List<Payment> findAllByStatus(Payment.Status status);
}
