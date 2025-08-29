package co.com.pragma.mongo.franchise;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface MongoFranchiseRepository extends ReactiveMongoRepository<FranchiseEntity, String> {
    Mono<FranchiseEntity> findByName(String name);
    Mono<Boolean> existsByName(String name);
}