package co.com.pragma.model.branch.gateways;

import co.com.pragma.model.branch.Branch;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchRepository {
    Mono<Branch> save(Branch branch);
    Mono<Branch> findById(String id);
    Flux<Branch> findByFranchiseId(String franchiseId);
    Mono<Boolean> existsById(String id);
    Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId);
    Mono<Void> deleteById(String id);
}
