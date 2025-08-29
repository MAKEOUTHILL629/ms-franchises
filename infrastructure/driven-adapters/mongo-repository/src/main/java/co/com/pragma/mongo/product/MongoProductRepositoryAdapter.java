package co.com.pragma.mongo.product;

import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.ProductWithBranch;
import co.com.pragma.model.product.gateways.ProductRepository;
import co.com.pragma.mongo.branch.BranchEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;



@Repository
@RequiredArgsConstructor
public class MongoProductRepositoryAdapter implements ProductRepository {

    private final MongoProductRepository repository;
    private final ProductMapper mapper;
    private final ReactiveMongoTemplate reactiveMongoTemplate;

    @Override
    public Mono<Product> save(Product product) {
        return repository.save(mapper.toEntity(product))
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Product> findById(String id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Product> findByBranchId(String branchId) {
        return repository.findByBranchId(branchId)
                .map(mapper::toDomain);
    }


    @Override
    public Flux<ProductWithBranch> findTopStockProductsByFranchise(String franchiseId) {
        return reactiveMongoTemplate.findAll(BranchEntity.class)
                .filter(branch -> franchiseId.equals(branch.getFranchiseId()))
                .flatMap(branch ->
                        repository.findByBranchId(branch.getId())
                                .collectList()
                                .filter(products -> !products.isEmpty())
                                .map(products -> products.stream()
                                        .max((p1, p2) -> Integer.compare(p1.getStock(), p2.getStock()))
                                        .orElse(null))
                                .filter(Objects::nonNull)
                                .map(product -> ProductWithBranch.builder()
                                        .productId(product.getId())
                                        .productName(product.getName())
                                        .stock(product.getStock())
                                        .branchId(product.getBranchId())
                                        .branchName(branch.getName())
                                        .franchiseId(branch.getFranchiseId())
                                        .build())
                );
    }

    @Override
    public Mono<Boolean> existsById(String id) {
        return repository.existsById(id);
    }

    @Override
    public Mono<Boolean> existsByNameAndBranchId(String name, String branchId) {
        return repository.existsByNameAndBranchId(name, branchId);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return repository.deleteById(id);
    }
}