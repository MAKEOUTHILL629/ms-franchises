package co.com.pragma.api.product.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStockRequest {
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock must be non-negative")
    @JsonProperty("stock")
    private Integer stock;
}