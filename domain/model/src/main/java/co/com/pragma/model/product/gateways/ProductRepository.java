package co.com.pragma.model.product.gateways;

import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.ProductWithBranch;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {
    Mono<Product> save(Product product);
    Mono<Product> findById(String id);
    Flux<Product> findByBranchId(String branchId);
    Flux<ProductWithBranch> findTopStockProductsByFranchise(String franchiseId);
    Mono<Boolean> existsById(String id);
    Mono<Boolean> existsByNameAndBranchId(String name, String branchId);
    Mono<Void> deleteById(String id);
}
