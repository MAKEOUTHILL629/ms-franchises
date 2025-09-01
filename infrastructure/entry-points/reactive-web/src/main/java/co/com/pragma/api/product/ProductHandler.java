package co.com.pragma.api.product;

import co.com.pragma.api.common.ValidationUtils;
import co.com.pragma.api.common.dto.ErrorResponse;
import co.com.pragma.api.product.dto.*;
import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.ProductWithBranch;
import co.com.pragma.usecase.product.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductHandler {

    private final AddProductToBranchUseCase addProductToBranchUseCase;
    private final UpdateProductStockUseCase updateProductStockUseCase;
    private final UpdateProductNameUseCase updateProductNameUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final GetTopStockProductsByFranchiseUseCase getTopStockProductsByFranchiseUseCase;

    public Mono<ServerResponse> addProduct(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        return request.bodyToMono(CreateProductRequest.class)
                .flatMap(req ->
                        ValidationUtils.validateProductName(req.getName())
                                .then(ValidationUtils.validateStock(req.getStock()))
                                .then(addProductToBranchUseCase.execute(branchId, req.getName(), req.getStock())))
                .map(this::toProductResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> updateStock(ServerRequest request) {
        String productId = request.pathVariable("productId");
        return request.bodyToMono(UpdateStockRequest.class)
                .flatMap(req -> ValidationUtils.validateStock(req.getStock())
                        .then(updateProductStockUseCase.execute(productId, req.getStock())))
                .map(this::toProductResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> updateProductName(ServerRequest request) {
        String productId = request.pathVariable("productId");
        return request.bodyToMono(UpdateProductNameRequest.class)
                .flatMap(req -> ValidationUtils.validateProductName(req.getName())
                        .then(updateProductNameUseCase.execute(productId, req.getName())))
                .map(this::toProductResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> deleteProduct(ServerRequest request) {
        String productId = request.pathVariable("productId");
        return deleteProductUseCase.execute(productId)
                .then(ServerResponse.noContent().build())
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> getTopStockByFranchise(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return getTopStockProductsByFranchiseUseCase.execute(franchiseId)
                .map(this::toProductWithBranchResponse)
                .collectList()
                .flatMap(responses -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(responses))
                .onErrorResume(this::handleError);
    }

    private ProductResponse toProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .branchId(product.getBranchId())
                .build();
    }

    private ProductWithBranchResponse toProductWithBranchResponse(
            ProductWithBranch productWithBranch) {
        return ProductWithBranchResponse.builder()
                .productId(productWithBranch.getProductId())
                .productName(productWithBranch.getProductName())
                .stock(productWithBranch.getStock())
                .branchId(productWithBranch.getBranchId())
                .branchName(productWithBranch.getBranchName())
                .franchiseId(productWithBranch.getFranchiseId())
                .build();
    }

    private Mono<ServerResponse> handleError(Throwable throwable) {
        if (throwable instanceof IllegalArgumentException) {
            return ServerResponse.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(ErrorResponse.builder()
                            .message(throwable.getMessage())
                            .status(400)
                            .error("Bad Request")
                            .build());
        }
        return ServerResponse.status(500)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ErrorResponse.builder()
                        .message("Internal server error occurred")
                        .status(500)
                        .error("Internal Server Error")
                        .build());
    }
}