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
import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
@DisplayName("Add Product to Branch Use Case Tests")
class AddProductToBranchUseCaseTest {
    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private AddProductToBranchUseCase addProductToBranchUseCase;

    private Branch mockBranch;
    private Product mockProduct;

    @BeforeEach
    void setUp() {
        mockBranch = Branch.builder()
                .id("branch-id-123")
                .name("Test Branch")
                .franchiseId("franchise-id-123")
                .productIds(new ArrayList<>())
                .build();

        mockProduct = Product.builder()
                .id("product-id-123")
                .name("Test Product")
                .stock(100)
                .branchId("branch-id-123")
                .build();
    }

    @Test
    @DisplayName("Should add product to branch successfully")
    void shouldAddProductToBranchSuccessfully() {
        String branchId = "branch-id-123";
        String productName = "Test Product";
        Integer stock = 100;

        when(branchRepository.existsById(branchId)).thenReturn(Mono.just(true));
        when(productRepository.existsByNameAndBranchId(productName, branchId)).thenReturn(Mono.just(false));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(mockProduct));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(mockBranch));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(mockBranch));

        Mono<Product> result = addProductToBranchUseCase.execute(branchId, productName, stock);

        StepVerifier.create(result)
                .assertNext(product -> {
                    assertThat(product).isNotNull();
                    assertThat(product.getName()).isEqualTo("Test Product");
                    assertThat(product.getStock()).isEqualTo(100);
                    assertThat(product.getBranchId()).isEqualTo(branchId);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when branch does not exist")
    void shouldFailWhenBranchNotExists() {
        String branchId = "non-existent-branch";
        when(branchRepository.existsById(branchId)).thenReturn(Mono.just(false));

        Mono<Product> result = addProductToBranchUseCase.execute(branchId, "Product", 100);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch not found"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when product name already exists in branch")
    void shouldFailWhenProductNameExists() {
        String branchId = "branch-id-123";
        String productName = "Existing Product";

        when(branchRepository.existsById(branchId)).thenReturn(Mono.just(true));
        when(productRepository.existsByNameAndBranchId(productName, branchId)).thenReturn(Mono.just(true));

        Mono<Product> result = addProductToBranchUseCase.execute(branchId, productName, 100);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product name already exists in this branch"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when stock is negative")
    void shouldFailWhenStockIsNegative() {
        Mono<Product> result = addProductToBranchUseCase.execute("branch-id", "Product", -1);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Stock must be a non-negative number"))
                .verify();
    }
}