package car.sharing.app.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import car.sharing.app.dto.car.CarRequestDto;
import car.sharing.app.model.Car;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;

public class CarsControllerTest extends AbstractControllerTest {

    private static final String ADD_CARS_SQL = "classpath:database/add-cars.sql";
    private static final String DELETE_CARS_SQL = "classpath:database/delete-cars.sql";

    @Test
    @DisplayName("createCar: Success - returns created car DTO")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Sql(scripts = DELETE_CARS_SQL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void createCar_ValidRequestDto_ReturnsCreatedCarDto() throws Exception {
        CarRequestDto requestDto = new CarRequestDto();
        requestDto.setModel("Camry");
        requestDto.setBrand("Toyota");
        requestDto.setCarType(Car.Type.SEDAN);
        requestDto.setInventory(10);
        requestDto.setDailyFee(BigDecimal.valueOf(80.00));

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        mockMvc.perform(post("/cars")
                        .with(csrf())
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.model").value("Camry"))
                .andExpect(jsonPath("$.brand").value("Toyota"))
                .andExpect(jsonPath("$.inventory").value(10));
    }

    @Test
    @DisplayName("findAll: Success - returns paginated page of car DTOs")
    @Sql(scripts = ADD_CARS_SQL, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_CARS_SQL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAll_ValidPageable_ReturnsPageOfCarDtos() throws Exception {
        mockMvc.perform(get("/cars")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].model").value("Model S"))
                .andExpect(jsonPath("$.content[1].model").value("X5"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    @DisplayName("getCarById: Success - returns specific car DTO")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    @Sql(scripts = ADD_CARS_SQL, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_CARS_SQL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getCarById_ValidId_ReturnsCarDto() throws Exception {
        Long carId = 1L;

        mockMvc.perform(get("/cars/{id}", carId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(carId))
                .andExpect(jsonPath("$.model").value("Model S"))
                .andExpect(jsonPath("$.brand").value("Tesla"));
    }

    @Test
    @DisplayName("updateCarById: Success - returns updated car DTO")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Sql(scripts = ADD_CARS_SQL, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_CARS_SQL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void updateCarById_ValidRequest_ReturnsUpdatedCarDto() throws Exception {
        final Long carId = 2L;

        CarRequestDto updateDto = new CarRequestDto();
        updateDto.setModel("X5 M-Sport");
        updateDto.setBrand("BMW");
        updateDto.setCarType(Car.Type.SUV);
        updateDto.setInventory(1);
        updateDto.setDailyFee(BigDecimal.valueOf(250.00));

        String jsonRequest = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/cars/{id}", carId)
                        .with(csrf())
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(carId))
                .andExpect(jsonPath("$.model").value("X5 M-Sport"))
                .andExpect(jsonPath("$.inventory").value(1))
                .andExpect(jsonPath("$.dailyFee").value(250.00));
    }

    @Test
    @DisplayName("deleteCarById: Success - returns 204 No Content status")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Sql(scripts = ADD_CARS_SQL, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_CARS_SQL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void deleteCarById_ValidId_ReturnsNoContentStatus() throws Exception {
        Long carId = 1L;

        mockMvc.perform(delete("/cars/{id}", carId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }
}
