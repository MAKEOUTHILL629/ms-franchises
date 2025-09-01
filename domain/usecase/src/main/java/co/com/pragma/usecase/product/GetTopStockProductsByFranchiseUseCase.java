package co.com.pragma.usecase.product;

import co.com.pragma.model.franchise.gateways.FranchiseRepository;
import co.com.pragma.model.product.ProductWithBranch;
import co.com.pragma.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class GetTopStockProductsByFranchiseUseCase {
    private final ProductRepository productRepository;
    private final FranchiseRepository franchiseRepository;

    public Flux<ProductWithBranch> execute(String franchiseId) {
        return validateFranchiseId(franchiseId)
                .flatMap(franchiseRepository::existsById)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new IllegalArgumentException("Franchise not found"));
                    }
                    return Mono.just(exists);
                })
                .thenMany(productRepository.findTopStockProductsByFranchise(franchiseId));
    }

    private Mono<String> validateFranchiseId(String franchiseId) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
        }
        return Mono.just(franchiseId);
    }
}