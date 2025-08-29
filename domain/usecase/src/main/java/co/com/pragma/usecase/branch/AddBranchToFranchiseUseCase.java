package co.com.pragma.usecase.branch;

import co.com.pragma.model.branch.Branch;
import co.com.pragma.model.branch.gateways.BranchRepository;
import co.com.pragma.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

@RequiredArgsConstructor
public class AddBranchToFranchiseUseCase {
    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;

    public Mono<Branch> execute(String franchiseId, String branchName) {
        return validateInputs(franchiseId, branchName)
                .then(franchiseRepository.existsById(franchiseId))
                .flatMap(franchiseExists -> {
                    if (!franchiseExists) {
                        return Mono.error(new IllegalArgumentException("Franchise not found"));
                    }
                    return checkBranchDuplicateName(branchName, franchiseId);
                })
                .then(createAndSaveBranch(franchiseId, branchName))
                .flatMap(this::updateFranchiseBranchList);
    }

    private Mono<Void> validateInputs(String franchiseId, String branchName) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
        }
        if (branchName == null || branchName.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch name cannot be empty"));
        }
        if (branchName.length() > 50) {
            return Mono.error(new IllegalArgumentException("Branch name cannot exceed 50 characters"));
        }
        return Mono.empty();
    }

    private Mono<Void> checkBranchDuplicateName(String branchName, String franchiseId) {
        return branchRepository.existsByNameAndFranchiseId(branchName, franchiseId)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new IllegalArgumentException("Branch name already exists in this franchise"));
                    }
                    return Mono.<Void>empty();
                });
    }

    private Mono<Branch> createAndSaveBranch(String franchiseId, String branchName) {
        Branch branch = Branch.builder()
                .name(branchName.trim())
                .franchiseId(franchiseId)
                .productIds(new ArrayList<>())
                .build();
        return branchRepository.save(branch);
    }

    private Mono<Branch> updateFranchiseBranchList(Branch savedBranch) {
        return franchiseRepository.findById(savedBranch.getFranchiseId())
                .flatMap(franchise -> {
                    franchise.getBranchIds().add(savedBranch.getId());
                    return franchiseRepository.save(franchise);
                })
                .then(Mono.just(savedBranch));
    }
}