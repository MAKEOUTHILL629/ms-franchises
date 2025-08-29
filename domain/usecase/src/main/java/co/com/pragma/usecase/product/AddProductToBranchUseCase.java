package co.com.pragma.usecase.product;

import co.com.pragma.model.branch.gateways.BranchRepository;
import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class AddProductToBranchUseCase {
    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Product> execute(String branchId, String productName, Integer stock) {
        return validateInputs(branchId, productName, stock)
                .flatMap(validInputs ->
                        branchRepository.existsById(validInputs.getBranchId())
                                .flatMap(branchExists -> {
                                    if (!branchExists) {
                                        return Mono.<Product>error(new IllegalArgumentException("Branch not found"));
                                    }
                                    return checkDuplicateProductName(validInputs.getProductName(), validInputs.getBranchId())
                                            .then(Mono.defer(() -> createAndSaveProduct(
                                                    validInputs.getBranchId(),
                                                    validInputs.getProductName(),
                                                    validInputs.getStock())))
                                            .flatMap(this::updateBranchProductList);
                                })
                );
    }

    private Mono<ValidatedInputs> validateInputs(String branchId, String productName, Integer stock) {
        if (branchId == null || branchId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch ID cannot be empty"));
        }
        if (productName == null || productName.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product name cannot be empty"));
        }
        if (productName.length() > 50) {
            return Mono.error(new IllegalArgumentException("Product name cannot exceed 50 characters"));
        }
        if (stock == null || stock < 0) {
            return Mono.error(new IllegalArgumentException("Stock must be a non-negative number"));
        }

        return Mono.just(ValidatedInputs.builder()
                .branchId(branchId.trim())
                .productName(productName.trim())
                .stock(stock)
                .build());
    }

    private Mono<Void> checkDuplicateProductName(String productName, String branchId) {
        return productRepository.existsByNameAndBranchId(productName, branchId)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new IllegalArgumentException("Product name already exists in this branch"));
                    }
                    return Mono.<Void>empty();
                });
    }

    private Mono<Product> createAndSaveProduct(String branchId, String productName, Integer stock) {
        Product product = Product.builder()
                .name(productName.trim())
                .stock(stock)
                .branchId(branchId)
                .build();
        return productRepository.save(product);
    }

    private Mono<Product> updateBranchProductList(Product savedProduct) {
        return branchRepository.findById(savedProduct.getBranchId())
                .flatMap(branch -> {
                    branch.getProductIds().add(savedProduct.getId());
                    return branchRepository.save(branch);
                })
                .then(Mono.just(savedProduct));
    }

    @lombok.Builder
    @lombok.Data
    private static class ValidatedInputs {
        private String branchId;
        private String productName;
        private Integer stock;
    }
}