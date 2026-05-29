package car.sharing.app.repository;

import car.sharing.app.model.Rental;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    Page<Rental> findByUserIdAndActualReturnDateIsNull(Long userId, Pageable pageable);

    Page<Rental> findByUserIdAndActualReturnDateIsNotNull(Long userId, Pageable pageable);

    Page<Rental> findByUserId(Long userId, Pageable pageable);

    Page<Rental> findByActualReturnDateIsNull(Pageable pageable);

    List<Rental> findAllByReturnDateBeforeAndActualReturnDateIsNull(LocalDateTime dateTime);

    boolean existsByUserIdAndActualReturnDateIsNull(Long userId);
}
