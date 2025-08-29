package co.com.pragma.usecase.franchise;

import co.com.pragma.model.franchise.Franchise;
import co.com.pragma.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

@RequiredArgsConstructor
public class CreateFranchiseUseCase {
    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> execute(String name) {
        return validateFranchiseName(name)
                .flatMap(franchiseRepository::existsByName)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new IllegalArgumentException("Franchise name already exists"));
                    }
                    return createAndSaveFranchise(name);
                });
    }

    private Mono<String> validateFranchiseName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise name cannot be empty"));
        }
        if (name.length() > 50) {
            return Mono.error(new IllegalArgumentException("Franchise name cannot exceed 50 characters"));
        }
        return Mono.just(name.trim());
    }

    private Mono<Franchise> createAndSaveFranchise(String name) {
        Franchise franchise = Franchise.builder()
                .name(name)
                .branchIds(new ArrayList<>())
                .build();
        return franchiseRepository.save(franchise);
    }
}
