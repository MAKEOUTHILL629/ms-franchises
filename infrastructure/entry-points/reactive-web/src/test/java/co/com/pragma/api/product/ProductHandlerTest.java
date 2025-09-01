package co.com.pragma.api.product;

import co.com.pragma.api.product.dto.CreateProductRequest;
import co.com.pragma.api.product.dto.UpdateProductNameRequest;
import co.com.pragma.api.product.dto.UpdateStockRequest;
import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.ProductWithBranch;
import co.com.pragma.usecase.product.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Handler Tests")
class ProductHandlerTest {

    @Mock
    private AddProductToBranchUseCase addProductToBranchUseCase;
    @Mock
    private UpdateProductStockUseCase updateProductStockUseCase;
    @Mock
    private UpdateProductNameUseCase updateProductNameUseCase;
    @Mock
    private DeleteProductUseCase deleteProductUseCase;
    @Mock
    private GetTopStockProductsByFranchiseUseCase getTopStockProductsByFranchiseUseCase;

    @Mock
    private ServerRequest serverRequest;

    @InjectMocks
    private ProductHandler productHandler;

    private Product mockProduct;
    private ProductWithBranch mockProductWithBranch;

    @BeforeEach
    void setUp() {
        mockProduct = Product.builder()
                .id("product-id-123")
                .name("Test Product")
                .stock(100)
                .branchId("branch-id-456")
                .build();

        mockProductWithBranch = ProductWithBranch.builder()
                .productId("product-id-123")
                .productName("Test Product")
                .stock(100)
                .branchId("branch-id-456")
                .branchName("Test Branch")
                .franchiseId("franchise-id-789")
                .build();
    }

    @Test
    @DisplayName("Should add product and return 200 OK")
    void shouldAddProductSuccessfully() {
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Test Product");
        request.setStock(100);

        when(serverRequest.pathVariable("branchId")).thenReturn("branch-id-456");
        when(serverRequest.bodyToMono(CreateProductRequest.class)).thenReturn(Mono.just(request));
        when(addProductToBranchUseCase.execute("branch-id-456", "Test Product", 100)).thenReturn(Mono.just(mockProduct));

        Mono<ServerResponse> result = productHandler.addProduct(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(200))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return 400 when adding product fails with IllegalArgumentException")
    void shouldReturn400WhenAddProductFails() {
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Existing Product");
        request.setStock(50);

        when(serverRequest.pathVariable("branchId")).thenReturn("branch-id-456");
        when(serverRequest.bodyToMono(CreateProductRequest.class)).thenReturn(Mono.just(request));
        when(addProductToBranchUseCase.execute(anyString(), anyString(), any()))
                .thenReturn(Mono.error(new IllegalArgumentException("Product name already exists")));

        Mono<ServerResponse> result = productHandler.addProduct(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(400))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should update product stock and return 200 OK")
    void shouldUpdateStockSuccessfully() {
        UpdateStockRequest request = new UpdateStockRequest();
        request.setStock(150);

        when(serverRequest.pathVariable("productId")).thenReturn("product-id-123");
        when(serverRequest.bodyToMono(UpdateStockRequest.class)).thenReturn(Mono.just(request));
        when(updateProductStockUseCase.execute("product-id-123", 150)).thenReturn(Mono.just(mockProduct));

        Mono<ServerResponse> result = productHandler.updateStock(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(200))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should update product name and return 200 OK")
    void shouldUpdateProductNameSuccessfully() {
        UpdateProductNameRequest request = new UpdateProductNameRequest();
        request.setName("New Product Name");

        when(serverRequest.pathVariable("productId")).thenReturn("product-id-123");
        when(serverRequest.bodyToMono(UpdateProductNameRequest.class)).thenReturn(Mono.just(request));
        when(updateProductNameUseCase.execute("product-id-123", "New Product Name")).thenReturn(Mono.just(mockProduct));

        Mono<ServerResponse> result = productHandler.updateProductName(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(200))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should delete product and return 204 No Content")
    void shouldDeleteProductSuccessfully() {
        when(serverRequest.pathVariable("productId")).thenReturn("product-id-123");
        when(deleteProductUseCase.execute("product-id-123")).thenReturn(Mono.empty());

        Mono<ServerResponse> result = productHandler.deleteProduct(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(204))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should get top stock products and return 200 OK")
    void shouldGetTopStockByFranchiseSuccessfully() {
        when(serverRequest.pathVariable("franchiseId")).thenReturn("franchise-id-789");
        when(getTopStockProductsByFranchiseUseCase.execute("franchise-id-789")).thenReturn(Flux.just(mockProductWithBranch));

        Mono<ServerResponse> result = productHandler.getTopStockByFranchise(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(200))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return 500 when an unexpected error occurs")
    void shouldReturn500WhenUnexpectedError() {
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Test Product");
        request.setStock(100);

        when(serverRequest.pathVariable("branchId")).thenReturn("branch-id-456");
        when(serverRequest.bodyToMono(CreateProductRequest.class)).thenReturn(Mono.just(request));
        when(addProductToBranchUseCase.execute(anyString(), anyString(), any()))
                .thenReturn(Mono.error(new RuntimeException("Database connection failed")));

        Mono<ServerResponse> result = productHandler.addProduct(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(500))
                .verifyComplete();
    }
}