package co.com.pragma.usecase.franchise;

import co.com.pragma.model.franchise.Franchise;
import co.com.pragma.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateFranchiseNameUseCase {
    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> execute(String franchiseId, String newName) {
        return validateInputs(franchiseId, newName)
                .then(franchiseRepository.findById(franchiseId))
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Franchise not found")))
                .flatMap(franchise -> checkDuplicateName(newName, franchiseId)
                        .then(updateFranchiseName(franchise, newName)));
    }

    private Mono<Void> validateInputs(String franchiseId, String newName) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
        }
        if (newName == null || newName.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise name cannot be empty"));
        }
        if (newName.length() > 50) {
            return Mono.error(new IllegalArgumentException("Franchise name cannot exceed 50 characters"));
        }
        return Mono.empty();
    }

    private Mono<Void> checkDuplicateName(String newName, String franchiseId) {
        return franchiseRepository.findByName(newName)
                .flatMap(existingFranchise -> {
                    if (!existingFranchise.getId().equals(franchiseId)) {
                        return Mono.<Void>error(new IllegalArgumentException("Franchise name already exists"));
                    }
                    return Mono.<Void>empty();
                })
                .then();
    }

    private Mono<Franchise> updateFranchiseName(Franchise franchise, String newName) {
        Franchise updatedFranchise = franchise.toBuilder()
                .name(newName.trim())
                .build();
        return franchiseRepository.save(updatedFranchise);
    }
}
