package co.com.pragma.mongo.product;

import co.com.pragma.model.product.ProductWithBranch;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MongoProductRepository extends ReactiveMongoRepository<ProductEntity, String> {
    Flux<ProductEntity> findByBranchId(String branchId);

    Mono<Boolean> existsByNameAndBranchId(String name, String branchId);

    @Aggregation(pipeline = {
            "{ '$lookup': { 'from': 'branches', 'let': { 'branchIdString': '$branchId' }, 'pipeline': [ { '$match': { '$expr': { '$eq': [ { '$toString': '$_id' }, '$$branchIdString' ] } } } ], 'as': 'branch' } }",
            "{ '$unwind': '$branch' }",
            "{ '$match': { 'branch.franchiseId': ?0 } }",
            "{ '$sort': { 'branchId': 1, 'stock': -1 } }",
            "{ '$group': { '_id': '$branchId', 'topProduct': { '$first': '$$ROOT' } } }",
            "{ '$replaceRoot': { 'newRoot': '$topProduct' } }",
            "{ '$project': { '_id': 0, 'productId': '$_id', 'productName': '$name', 'stock': '$stock', 'branchId': '$branchId', 'branchName': '$branch.name', 'franchiseId': '$branch.franchiseId' } }"
    })
    Flux<ProductWithBranch> findTopStockProductsByFranchiseId(String franchiseId);

}