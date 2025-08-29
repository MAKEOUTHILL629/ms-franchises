package co.com.pragma.model.product;

import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class ProductWithBranch {
    private String productId;
    private String productName;
    private Integer stock;
    private String branchId;
    private String branchName;
    private String franchiseId;
}