package co.com.pragma.usecase.product;

import co.com.pragma.model.franchise.gateways.FranchiseRepository;
import co.com.pragma.model.product.ProductWithBranch;
import co.com.pragma.model.product.gateways.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Get Top Stock Products By Franchise Use Case Test")
class GetTopStockProductsByFranchiseUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private GetTopStockProductsByFranchiseUseCase getTopStockProductsByFranchiseUseCase;

    private ProductWithBranch mockProductWithBranch1;
    private ProductWithBranch mockProductWithBranch2;

    @BeforeEach
    void setUp() {
        mockProductWithBranch1 = ProductWithBranch.builder()
                .productId("product-id-1")
                .productName("Product 1")
                .stock(150)
                .branchId("branch-id-1")
                .branchName("Branch 1")
                .franchiseId("franchise-id-123")
                .build();

        mockProductWithBranch2 = ProductWithBranch.builder()
                .productId("product-id-2")
                .productName("Product 2")
                .stock(100)
                .branchId("branch-id-2")
                .branchName("Branch 2")
                .franchiseId("franchise-id-123")
                .build();
    }

    @Test
    @DisplayName("Should get top stock products by franchise successfully")
    void shouldGetTopStockProductsByFranchiseSuccessfully() {
        String franchiseId = "franchise-id-123";

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(productRepository.findTopStockProductsByFranchise(franchiseId))
                .thenReturn(Flux.just(mockProductWithBranch1, mockProductWithBranch2));

        Flux<ProductWithBranch> result = getTopStockProductsByFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .assertNext(product -> {
                    assertThat(product).isNotNull();
                    assertThat(product.getProductName()).isEqualTo("Product 1");
                    assertThat(product.getStock()).isEqualTo(150);
                    assertThat(product.getFranchiseId()).isEqualTo(franchiseId);
                })
                .assertNext(product -> {
                    assertThat(product).isNotNull();
                    assertThat(product.getProductName()).isEqualTo("Product 2");
                    assertThat(product.getStock()).isEqualTo(100);
                    assertThat(product.getFranchiseId()).isEqualTo(franchiseId);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when franchise does not exist")
    void shouldFailWhenFranchiseNotExists() {
        String franchiseId = "non-existent-franchise";
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(false));

        Flux<ProductWithBranch> result = getTopStockProductsByFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise not found"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise ID is null")
    void shouldFailWhenFranchiseIdIsNull() {
        Flux<ProductWithBranch> result = getTopStockProductsByFranchiseUseCase.execute(null);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise ID is empty")
    void shouldFailWhenFranchiseIdIsEmpty() {
        Flux<ProductWithBranch> result = getTopStockProductsByFranchiseUseCase.execute("");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise ID is blank")
    void shouldFailWhenFranchiseIdIsBlank() {
        Flux<ProductWithBranch> result = getTopStockProductsByFranchiseUseCase.execute("   ");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should return empty flux when no products found")
    void shouldReturnEmptyFluxWhenNoProductsFound() {
        String franchiseId = "franchise-id-123";

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(productRepository.findTopStockProductsByFranchise(franchiseId))
                .thenReturn(Flux.empty());

        Flux<ProductWithBranch> result = getTopStockProductsByFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .verifyComplete();
    }


}
