package co.com.pragma.usecase.franchise;

import co.com.pragma.model.franchise.Franchise;
import co.com.pragma.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class GetFranchiseUseCase {
    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> execute(String franchiseId) {
        return validateFranchiseId(franchiseId)
                .then(franchiseRepository.findById(franchiseId))
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Franchise not found")));
    }

    private Mono<Void> validateFranchiseId(String franchiseId) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
        }
        return Mono.empty();
    }
}
