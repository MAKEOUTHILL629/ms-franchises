package co.com.pragma.usecase.product;

import co.com.pragma.model.branch.gateways.BranchRepository;
import co.com.pragma.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class DeleteProductUseCase {
    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Void> execute(String productId) {
        return validateProductId(productId)
                .flatMap(productRepository::findById)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Product not found")))
                .flatMap(product -> removeProductFromBranch(product.getBranchId(), productId)
                        .then(productRepository.deleteById(productId)));
    }

    private Mono<String> validateProductId(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product ID cannot be empty"));
        }
        return Mono.just(productId);
    }

    private Mono<Void> removeProductFromBranch(String branchId, String productId) {
        return branchRepository.findById(branchId)
                .flatMap(branch -> {
                    branch.getProductIds().remove(productId);
                    return branchRepository.save(branch);
                })
                .then();
    }
}