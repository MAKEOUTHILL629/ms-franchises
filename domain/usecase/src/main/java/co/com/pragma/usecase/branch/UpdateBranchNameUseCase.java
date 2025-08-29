package co.com.pragma.usecase.branch;

import co.com.pragma.model.branch.Branch;
import co.com.pragma.model.branch.gateways.BranchRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateBranchNameUseCase {
    private final BranchRepository branchRepository;

    public Mono<Branch> execute(String branchId, String newName) {
        return validateInputs(branchId, newName)
                .then(branchRepository.findById(branchId))
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Branch not found")))
                .flatMap(branch -> checkDuplicateName(newName, branch)
                        .then(updateBranchName(branch, newName)));
    }

    private Mono<Void> validateInputs(String branchId, String newName) {
        if (branchId == null || branchId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch ID cannot be empty"));
        }
        if (newName == null || newName.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch name cannot be empty"));
        }
        if (newName.length() > 50) {
            return Mono.error(new IllegalArgumentException("Branch name cannot exceed 50 characters"));
        }
        return Mono.empty();
    }

    private Mono<Void> checkDuplicateName(String newName, Branch branch) {
        return branchRepository.existsByNameAndFranchiseId(newName, branch.getFranchiseId())
                .flatMap(exists -> {
                    if (exists && !branch.getName().equals(newName)) {
                        return Mono.error(new IllegalArgumentException("Branch name already exists in this franchise"));
                    }
                    return Mono.<Void>empty();
                });
    }

    private Mono<Branch> updateBranchName(Branch branch, String newName) {
        Branch updatedBranch = branch.toBuilder()
                .name(newName.trim())
                .build();
        return branchRepository.save(updatedBranch);
    }
}