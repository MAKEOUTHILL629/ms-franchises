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
@DisplayName("Update Product Name Use Case Tests")
class UpdateProductNameUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private UpdateProductNameUseCase updateProductNameUseCase;

    private Product mockProduct;
    private Product updatedMockProduct;

    @BeforeEach
    void setUp() {
        mockProduct = Product.builder()
                .id("product-id-123")
                .name("Original Product")
                .stock(100)
                .branchId("branch-id-123")
                .build();

        updatedMockProduct = Product.builder()
                .id("product-id-123")
                .name("Updated Product")
                .stock(100)
                .branchId("branch-id-123")
                .build();
    }

    @Test
    @DisplayName("Should update product name successfully")
    void shouldUpdateProductNameSuccessfully() {
        String productId = "product-id-123";
        String newName = "Updated Product";

        when(productRepository.findById(productId)).thenReturn(Mono.just(mockProduct));
        when(productRepository.existsByNameAndBranchId(newName, "branch-id-123")).thenReturn(Mono.just(false));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(updatedMockProduct));

        Mono<Product> result = updateProductNameUseCase.execute(productId, newName);

        StepVerifier.create(result)
                .assertNext(product -> {
                    assertThat(product).isNotNull();
                    assertThat(product.getName()).isEqualTo("Updated Product");
                    assertThat(product.getId()).isEqualTo(productId);
                    assertThat(product.getBranchId()).isEqualTo("branch-id-123");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when product does not exist")
    void shouldFailWhenProductNotExists() {
        String productId = "non-existent-product";
        when(productRepository.findById(productId)).thenReturn(Mono.empty());

        Mono<Product> result = updateProductNameUseCase.execute(productId, "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product not found"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when product name already exists in branch")
    void shouldFailWhenProductNameExists() {
        String productId = "product-id-123";
        String existingName = "Existing Product";

        when(productRepository.findById(productId)).thenReturn(Mono.just(mockProduct));
        when(productRepository.existsByNameAndBranchId(existingName, "branch-id-123")).thenReturn(Mono.just(true));
        when(productRepository.save(any())).thenReturn(Mono.just(mockProduct));

        Mono<Product> result = updateProductNameUseCase.execute(productId, existingName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Product name already exists in this branch"))
                .verify();
    }

    @Test
    @DisplayName("Should allow updating to same name")
    void shouldAllowUpdatingToSameName() {
        String productId = "product-id-123";
        String sameName = "Original Product";

        when(productRepository.findById(productId)).thenReturn(Mono.just(mockProduct));
        when(productRepository.existsByNameAndBranchId(sameName, "branch-id-123")).thenReturn(Mono.just(true));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(mockProduct));

        Mono<Product> result = updateProductNameUseCase.execute(productId, sameName);

        StepVerifier.create(result)
                .assertNext(product -> {
                    assertThat(product).isNotNull();
                    assertThat(product.getName()).isEqualTo("Original Product");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should trim product name before saving")
    void shouldTrimProductNameBeforeSaving() {
        String productId = "product-id-123";
        String nameWithSpaces = "  Trimmed Product  ";

        Product trimmedProduct = Product.builder()
                .id("product-id-123")
                .name("Trimmed Product")
                .stock(100)
                .branchId("branch-id-123")
                .build();

        when(productRepository.findById(productId)).thenReturn(Mono.just(mockProduct));
        when(productRepository.existsByNameAndBranchId("  Trimmed Product  ", "branch-id-123")).thenReturn(Mono.just(false));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(trimmedProduct));

        Mono<Product> result = updateProductNameUseCase.execute(productId, nameWithSpaces);

        StepVerifier.create(result)
                .assertNext(product -> {
                    assertThat(product.getName()).isEqualTo("Trimmed Product");
                })
                .verifyComplete();
    }
}