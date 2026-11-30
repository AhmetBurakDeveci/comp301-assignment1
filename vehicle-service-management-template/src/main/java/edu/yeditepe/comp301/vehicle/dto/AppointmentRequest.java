package edu.yeditepe.comp301.vehicle.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class AppointmentRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotNull(message = "Appointment date is required")
    private LocalDate appointmentDate;

    @NotEmpty(message = "Appointment items cannot be empty")
    @Valid
    private List<AppointmentItemRequest> items;

    @Data
    public static class AppointmentItemRequest {
        private String description;

        @NotNull(message = "Part ID is required")
        private Long partId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
    }
}