package car.sharing.app.controller;

import car.sharing.app.dto.rental.RentalDto;
import car.sharing.app.dto.rental.RentalRequestDto;
import car.sharing.app.service.rental.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rentals")
@RequiredArgsConstructor
@Tag(name = "Rental Management", description = "Endpoints for managing car sharing rentals")
public class RentalsController {
    private final RentalService rentalService;

    @PostMapping()
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new rental",
            description = "Create a new car rental session for a customer "
                    + "and decrease car inventory by 1")
    public RentalDto createRental(@RequestBody @Valid RentalRequestDto requestDto) {
        return rentalService.createRental(requestDto);
    }

    @GetMapping()
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get rentals",
            description = "Retrieve a paginated list of rentals. "
                    + "Customers can see only their own rentals. "
                    + "Managers can filter rentals by user ID and active status.")
    public Page<RentalDto> getRentals(
            @RequestParam(name = "user_id", required = false)
            @Parameter(description = "User ID to filter rentals (Manager only)") Long userId,
            @RequestParam(name = "is_active", required = false)
            @Parameter(description = "Filter by active rentals status (true - actual "
                    + "return date is null, false - car is returned)") Boolean isActive,
            Pageable pageable
    ) {
        return rentalService.findRentals(userId, isActive, pageable);
    }

    @GetMapping("/{rentalId}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get rental by ID",
            description = "Retrieve detailed information about a specific rental by its ID")
    public RentalDto getSpecificRental(
            @PathVariable
            @Parameter(description = "Target rental ID") Long rentalId
    ) {
        return rentalService.findSpecificRental(rentalId);
    }

    @PostMapping("/{rentalId}/return")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Close rental session",
            description = "Process a car return, set the actual return date "
                    + "to current time, and increase car inventory by 1")
    public RentalDto returnCarCloseRental(
            @PathVariable
            @Parameter(description = "ID of the rental to close") Long rentalId
    ) {
        return rentalService.returnCarCloseRental(rentalId);
    }
}
