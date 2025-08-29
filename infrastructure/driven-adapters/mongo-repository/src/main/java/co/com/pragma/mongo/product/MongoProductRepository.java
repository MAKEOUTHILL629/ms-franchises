package co.com.pragma.mongo.product;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MongoProductRepository extends ReactiveMongoRepository<ProductEntity, String> {
    Flux<ProductEntity> findByBranchId(String branchId);

    Mono<Boolean> existsByNameAndBranchId(String name, String branchId);

}