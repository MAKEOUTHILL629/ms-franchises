package co.com.pragma.model.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class ProductWithBranch {
    private String productId;
    private String productName;
    private Integer stock;
    private String branchId;
    private String branchName;
    private String franchiseId;
}