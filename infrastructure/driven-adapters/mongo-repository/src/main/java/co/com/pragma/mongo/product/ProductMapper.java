package co.com.pragma.mongo.product;

import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.ProductWithBranch;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductEntity toEntity(Product product) {
        return ProductEntity.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .branchId(product.getBranchId())
                .build();
    }

    public Product toDomain(ProductEntity entity) {
        return Product.builder()
                .id(entity.getId())
                .name(entity.getName())
                .stock(entity.getStock())
                .branchId(entity.getBranchId())
                .build();
    }

    public ProductWithBranch toProductWithBranch(ProductEntity entity) {

        return ProductWithBranch.builder()
                .productId(entity.getId())
                .productName(entity.getName())
                .stock(entity.getStock())
                .branchId(entity.getBranchId())
                .build();
    }
}