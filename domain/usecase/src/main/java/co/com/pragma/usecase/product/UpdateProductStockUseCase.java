package co.com.pragma.usecase.product;

import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateProductStockUseCase {
    private final ProductRepository productRepository;

    public Mono<Product> execute(String productId, Integer newStock) {
        return validateInputs(productId, newStock)
                .then(productRepository.findById(productId))
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Product not found")))
                .flatMap(product -> updateStock(product, newStock));
    }

    private Mono<Void> validateInputs(String productId, Integer newStock) {
        if (productId == null || productId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product ID cannot be empty"));
        }
        if (newStock == null || newStock < 0) {
            return Mono.error(new IllegalArgumentException("Stock must be a non-negative number"));
        }
        return Mono.empty();
    }

    private Mono<Product> updateStock(Product product, Integer newStock) {
        Product updatedProduct = product.toBuilder()
                .stock(newStock)
                .build();
        return productRepository.save(updatedProduct);
    }
}