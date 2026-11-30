package edu.yeditepe.comp301.vehicle.dto;

import lombok.Data;

@Data
public class AvailabilityResponse {
    private Long partId;
    private Integer requestedQuantity;
    private Integer availableQuantity;
    private boolean available;
}