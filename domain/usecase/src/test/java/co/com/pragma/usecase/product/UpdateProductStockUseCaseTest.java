package co.com.pragma.usecase.product;

import co.com.pragma.model.product.Product;
import co.com.pragma.model.product.gateways.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Update Product Stock Use Case Tests")
class UpdateProductStockUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private UpdateProductStockUseCase updateProductStockUseCase;

    private Product mockProduct;
    private Product updatedMockProduct;

    @BeforeEach
    void setUp() {
        mockProduct = Product.builder()
                .id("product-id-123")
                .name("Product A")
                .stock(10)
                .branchId("branch-id-123")
                .build();

        updatedMockProduct = Product.builder()
                .id("product-id-123")
                .name("Product A")
                .stock(50)
                .branchId("branch-id-123")
                .build();
    }

    @Test
    @DisplayName("Debe actualizar el stock del producto exitosamente")
    void shouldUpdateProductStockSuccessfully() {
        String productId = "product-id-123";
        Integer newStock = 50;

        when(productRepository.findById(productId)).thenReturn(Mono.just(mockProduct));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(updatedMockProduct));

        Mono<Product> result = updateProductStockUseCase.execute(productId, newStock);

        StepVerifier.create(result)
                .assertNext(product -> {
                    assertThat(product).isNotNull();
                    assertThat(product.getId()).isEqualTo(productId);
                    assertThat(product.getStock()).isEqualTo(50);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe fallar si el producto no existe")
    void shouldFailWhenProductNotExists() {
        String productId = "non-existent-product";
        when(productRepository.findById(productId)).thenReturn(Mono.empty());

        Mono<Product> result = updateProductStockUseCase.execute(productId, 20);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product not found"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar si el productId es nulo o vacío")
    void shouldFailWhenProductIdIsNullOrEmpty() {
        Mono<Product> result1 = updateProductStockUseCase.execute(null, 10);
        Mono<Product> result2 = updateProductStockUseCase.execute("   ", 10);

        StepVerifier.create(result1)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product ID cannot be empty"))
                .verify();

        StepVerifier.create(result2)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar si el stock es nulo o negativo")
    void shouldFailWhenStockIsNullOrNegative() {
        Mono<Product> result1 = updateProductStockUseCase.execute("product-id-123", null);
        Mono<Product> result2 = updateProductStockUseCase.execute("product-id-123", -5);

        StepVerifier.create(result1)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Stock must be a non-negative number"))
                .verify();

        StepVerifier.create(result2)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Stock must be a non-negative number"))
                .verify();
    }

    @Test
    @DisplayName("Debe permitir actualizar el stock a cero")
    void shouldAllowUpdateStockToZero() {
        String productId = "product-id-123";
        Integer newStock = 0;

        Product zeroStockProduct = mockProduct.toBuilder().stock(0).build();

        when(productRepository.findById(productId)).thenReturn(Mono.just(mockProduct));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(zeroStockProduct));

        Mono<Product> result = updateProductStockUseCase.execute(productId, newStock);

        StepVerifier.create(result)
                .assertNext(product -> {
                    assertThat(product.getStock()).isEqualTo(0);
                })
                .verifyComplete();
    }
}