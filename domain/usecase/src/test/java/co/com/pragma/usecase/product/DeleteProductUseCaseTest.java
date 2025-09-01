package co.com.pragma.usecase.product;

import co.com.pragma.model.branch.Branch;
import co.com.pragma.model.branch.gateways.BranchRepository;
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

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Delete Product Use Case Test")
class DeleteProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private DeleteProductUseCase deleteProductUseCase;

    private Product mockProduct;
    private Branch mockBranch;

    @BeforeEach
    void setUp() {
        mockProduct = Product.builder()
                .id("product-id-1")
                .name("Product 1")
                .stock(50)
                .branchId("branch-id-1")
                .build();

        mockBranch = Branch.builder()
                .id("branch-id-1")
                .name("Branch 1")
                .franchiseId("franchise-id-1")
                .productIds(new ArrayList<>())
                .build();
        mockBranch.getProductIds().add("product-id-1");
    }

    @Test
    @DisplayName("Debe eliminar el producto exitosamente")
    void shouldDeleteProductSuccessfully() {
        when(productRepository.findById("product-id-1")).thenReturn(Mono.just(mockProduct));
        when(branchRepository.findById("branch-id-1")).thenReturn(Mono.just(mockBranch));
        when(branchRepository.save(mockBranch)).thenReturn(Mono.just(mockBranch));
        when(productRepository.deleteById("product-id-1")).thenReturn(Mono.empty());

        StepVerifier.create(deleteProductUseCase.execute("product-id-1"))
                .verifyComplete();

        assertThat(mockBranch.getProductIds()).doesNotContain("product-id-1");
    }

    @Test
    @DisplayName("Debe fallar si el productId es null")
    void shouldFailWhenProductIdIsNull() {
        StepVerifier.create(deleteProductUseCase.execute(null))
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar si el productId es vacío")
    void shouldFailWhenProductIdIsEmpty() {
        StepVerifier.create(deleteProductUseCase.execute(""))
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar si el producto no existe")
    void shouldFailWhenProductNotFound() {
        when(productRepository.findById(anyString())).thenReturn(Mono.empty());

        StepVerifier.create(deleteProductUseCase.execute("not-found-id"))
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product not found"))
                .verify();
    }
}