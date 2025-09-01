package co.com.pragma.usecase.branch;

import co.com.pragma.model.branch.Branch;
import co.com.pragma.model.branch.gateways.BranchRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Update Branch Name Use Case Tests")
class UpdateBranchNameUseCaseTest {

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private UpdateBranchNameUseCase updateBranchNameUseCase;

    private Branch mockBranch;
    private Branch updatedMockBranch;

    @BeforeEach
    void setUp() {
        mockBranch = Branch.builder()
                .id("branch-id-123")
                .name("Original Branch")
                .franchiseId("franchise-id-123")
                .productIds(new ArrayList<>())
                .build();

        updatedMockBranch = Branch.builder()
                .id("branch-id-123")
                .name("Updated Branch")
                .franchiseId("franchise-id-123")
                .productIds(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Should update branch name successfully")
    void shouldUpdateBranchNameSuccessfully() {
        String branchId = "branch-id-123";
        String newName = "Updated Branch";

        when(branchRepository.findById(branchId)).thenReturn(Mono.just(mockBranch));
        when(branchRepository.existsByNameAndFranchiseId(newName, "franchise-id-123")).thenReturn(Mono.just(false));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(updatedMockBranch));

        Mono<Branch> result = updateBranchNameUseCase.execute(branchId, newName);

        StepVerifier.create(result)
                .assertNext(branch -> {
                    assertThat(branch).isNotNull();
                    assertThat(branch.getName()).isEqualTo("Updated Branch");
                    assertThat(branch.getId()).isEqualTo(branchId);
                    assertThat(branch.getFranchiseId()).isEqualTo("franchise-id-123");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when branch does not exist")
    void shouldFailWhenBranchDoesNotExist() {
        String branchId = "non-existent-branch";
        when(branchRepository.findById(branchId)).thenReturn(Mono.empty());

        Mono<Branch> result = updateBranchNameUseCase.execute(branchId, "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch not found"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when branch name already exists in franchise")
    void shouldFailWhenBranchNameExists() {
        String branchId = "branch-id-123";
        String existingName = "Existing Branch";

        when(branchRepository.findById(branchId)).thenReturn(Mono.just(mockBranch));
        when(branchRepository.existsByNameAndFranchiseId(existingName, "franchise-id-123")).thenReturn(Mono.just(true));
        when(branchRepository.save(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = updateBranchNameUseCase.execute(branchId, existingName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch name already exists in this franchise"))
                .verify();
    }

    @Test
    @DisplayName("Should allow updating to the same name")
    void shouldAllowUpdatingToSameName() {
        String branchId = "branch-id-123";
        String sameName = "Original Branch";

        when(branchRepository.findById(branchId)).thenReturn(Mono.just(mockBranch));

        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(mockBranch));
        when(branchRepository.existsByNameAndFranchiseId(any(), any())).thenReturn(Mono.just(false));
        Mono<Branch> result = updateBranchNameUseCase.execute(branchId, sameName);

        StepVerifier.create(result)
                .assertNext(branch -> {
                    assertThat(branch).isNotNull();
                    assertThat(branch.getName()).isEqualTo("Original Branch");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when branch ID is empty")
    void shouldFailWhenBranchIdIsEmpty() {
        when(branchRepository.findById(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = updateBranchNameUseCase.execute("", "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when new name is empty")
    void shouldFailWhenNewNameIsEmpty() {
        when(branchRepository.findById(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = updateBranchNameUseCase.execute("branch-id-123", " ");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch name cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when new name exceeds 50 characters")
    void shouldFailWhenNewNameIsTooLong() {
        String longName = "a".repeat(51);
        when(branchRepository.findById(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = updateBranchNameUseCase.execute("branch-id-123", longName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch name cannot exceed 50 characters"))
                .verify();
    }
}