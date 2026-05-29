package car.sharing.app.controller;

import car.sharing.app.dto.car.CarDto;
import car.sharing.app.dto.car.CarRequestDto;
import car.sharing.app.service.car.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Cars Management",
        description = "Endpoints for managing the car fleet,"
                + " including viewing, adding, and updating cars"
)
@RestController
@RequestMapping("/cars")
@RequiredArgsConstructor
public class CarsController {
    private final CarService carService;

    @PostMapping()
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Create a new car",
            description = "Allows managers to add a new car to the inventory. Role: MANAGER"
    )
    @ResponseStatus(HttpStatus.CREATED)
    public CarDto createCar(@Valid @RequestBody CarRequestDto requestDto) {
        return carService.save(requestDto);
    }

    @GetMapping()
    @Operation(
            summary = "Get a paginated list of all cars",
            description = "Public access. Provides a list of all available cars in the system."
    )
    public Page<CarDto> findAll(Pageable pageable) {
        return carService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(
            summary = "Get car details by ID",
            description = "Accessible by authenticated users (CUSTOMER or MANAGER)."
    )
    public CarDto getCarById(@PathVariable Long id) {
        return carService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Update car details",
            description = "Update information about an existing car. Role: MANAGER"
    )
    public CarDto updateCarById(
            @PathVariable Long id, @Valid @RequestBody CarRequestDto requestDto
    ) {
        return carService.updateById(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Delete a car",
            description = "Remove a car from the system by its ID. Role: MANAGER"
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCarById(@PathVariable Long id) {
        carService.deleteCarById(id);
    }
}
