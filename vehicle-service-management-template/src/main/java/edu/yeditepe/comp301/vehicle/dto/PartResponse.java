package edu.yeditepe.comp301.vehicle.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PartResponse {
    private Long id;
    private String partName;
    private BigDecimal unitPrice;
    private Integer availableQuantity;
}