package co.com.pragma.api.product.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductWithBranchResponse {
    @JsonProperty("productId")
    private String productId;

    @JsonProperty("productName")
    private String productName;

    @JsonProperty("stock")
    private Integer stock;

    @JsonProperty("branchId")
    private String branchId;

    @JsonProperty("branchName")
    private String branchName;

    @JsonProperty("franchiseId")
    private String franchiseId;
}