package co.com.pragma.usecase.product;

import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateProductNameUseCase {
    private final ProductRepository productRepository;

    public Mono<Product> execute(String productId, String newName) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Product not found")))
                .flatMap(product -> checkNameUniqueness(newName, product)
                        .then(updateProductName(product, newName)));
    }

    private Mono<Void> checkNameUniqueness(String newName, Product product) {
        return productRepository.existsByNameAndBranchId(newName, product.getBranchId())
                .flatMap(exists -> {
                    if (exists && !product.getName().equals(newName)) {
                        return Mono.error(new IllegalArgumentException("Product name already exists in this branch"));
                    }
                    return Mono.<Void>empty();
                });
    }

    private Mono<Product> updateProductName(Product product, String newName) {
        Product updatedProduct = product.toBuilder()
                .name(newName.trim())
                .build();
        return productRepository.save(updatedProduct);
    }
}