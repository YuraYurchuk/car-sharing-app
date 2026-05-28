package car.sharing.app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import car.sharing.app.dto.rental.RentalDto;
import car.sharing.app.dto.rental.RentalRequestDto;
import car.sharing.app.service.rental.RentalService;
import java.time.LocalDateTime;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

public class RentalsControllerTest extends AbstractControllerTest {

    private final LocalDateTime rentalDate = LocalDateTime.of(2026, 5, 26, 10, 0, 0);
    private final LocalDateTime returnDate = LocalDateTime.of(2026, 6, 1, 12, 0, 0);
    private final LocalDateTime actualReturnDate = LocalDateTime.of(2026, 5, 26, 19, 0, 0);
    @MockitoBean
    private RentalService rentalService;

    @Test
    @DisplayName("createRental: Success - Customer creates a new rental")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void createRental_ValidRequest_ReturnsCreatedRentalDto() throws Exception {
        RentalRequestDto requestDto = new RentalRequestDto();
        requestDto.setCarId(1L);
        requestDto.setReturnDate(returnDate);

        RentalDto responseDto = new RentalDto(
                1L,
                rentalDate,
                returnDate,
                null,
                1L,
                2L
        );

        when(rentalService.createRental(any(RentalRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/rentals")
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.carId").value(1L))
                .andExpect(jsonPath("$.userId").value(2L))
                .andExpect(jsonPath("$.rentalDate").exists())
                .andExpect(jsonPath("$.returnDate").exists());
    }

    @Test
    @DisplayName("getRentals: Success - Customer retrieves their own rentals")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void getRentals_AsCustomer_ReturnsPageOfRentals() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        RentalDto rentalDto = new RentalDto(
                1L, rentalDate, returnDate, null, 1L, 2L
        );
        PageImpl<RentalDto> rentalPage = new PageImpl<>(
                Collections.singletonList(rentalDto), pageable, 1);

        when(rentalService.findRentals(null, null, pageable)).thenReturn(rentalPage);

        mockMvc.perform(get("/rentals")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("getRentals: Success - Manager filters rentals by User ID and active status")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    void getRentals_AsManagerWithFilters_ReturnsFilteredRentals() throws Exception {
        Long targetUserId = 5L;
        Boolean isActive = true;
        Pageable pageable = PageRequest.of(0, 10);

        RentalDto activeRentalDto = new RentalDto(
                1L,
                LocalDateTime.of(2026, 5, 26, 10, 0),
                LocalDateTime.of(2026, 6, 1, 12, 0),
                null,
                2L,
                targetUserId
        );

        PageImpl<RentalDto> rentalPage = new PageImpl<>(
                Collections.singletonList(activeRentalDto), pageable, 1);

        when(rentalService.findRentals(eq(targetUserId),
                eq(isActive),
                any(Pageable.class))).thenReturn(rentalPage);

        mockMvc.perform(get("/rentals")
                        .param("user_id", targetUserId.toString())
                        .param("is_active", isActive.toString())
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].userId").value(targetUserId))
                .andExpect(jsonPath("$.content[0].actualReturnDate").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("getSpecificRental: Success - Manager retrieves specific rental details")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    void getSpecificRental_AsManager_ReturnsRentalDto() throws Exception {
        Long rentalId = 1L;
        RentalDto rentalDto = new RentalDto(
                rentalId, rentalDate, returnDate, null, 1L, 5L
        );

        when(rentalService.findSpecificRental(rentalId)).thenReturn(rentalDto);

        mockMvc.perform(get("/rentals/{rentalId}", rentalId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(rentalId))
                .andExpect(jsonPath("$.userId").value(5L));
    }

    @Test
    @DisplayName("returnCarCloseRental: Success - Manager processes car return")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    void returnCarCloseRental_AsManager_ReturnsUpdatedRentalDto() throws Exception {
        Long rentalId = 1L;

        RentalDto closedRentalDto = new RentalDto(
                rentalId,
                rentalDate.minusDays(5),
                rentalDate.plusDays(2),
                actualReturnDate,
                1L,
                5L
        );

        when(rentalService.returnCarCloseRental(rentalId)).thenReturn(closedRentalDto);

        mockMvc.perform(post("/rentals/{rentalId}/return", rentalId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(rentalId))
                .andExpect(jsonPath("$.actualReturnDate").exists());
    }
}
