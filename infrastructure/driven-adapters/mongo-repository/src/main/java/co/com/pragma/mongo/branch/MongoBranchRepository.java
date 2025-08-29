package co.com.pragma.mongo.branch;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MongoBranchRepository extends ReactiveMongoRepository<BranchEntity, String> {
    Flux<BranchEntity> findByFranchiseId(String franchiseId);
    Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId);
}