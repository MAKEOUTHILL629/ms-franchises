package co.com.pragma.usecase.branch;

import co.com.pragma.model.branch.Branch;
import co.com.pragma.model.branch.gateways.BranchRepository;
import co.com.pragma.model.franchise.Franchise;
import co.com.pragma.model.franchise.gateways.FranchiseRepository;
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
@DisplayName("Add Branch to Franchise Use Case Tests")
class AddBranchToFranchiseUseCaseTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private AddBranchToFranchiseUseCase addBranchToFranchiseUseCase;

    private Franchise mockFranchise;
    private Branch mockBranch;

    @BeforeEach
    void setUp() {
        mockFranchise = Franchise.builder()
                .id("franchise-id-123")
                .name("Test Franchise")
                .branchIds(new ArrayList<>())
                .build();

        mockBranch = Branch.builder()
                .id("branch-id-123")
                .name("Test Branch")
                .franchiseId("franchise-id-123")
                .productIds(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Should add branch to franchise successfully")
    void shouldAddBranchToFranchiseSuccessfully() {
        String franchiseId = "franchise-id-123";
        String branchName = "New Branch";

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.existsByNameAndFranchiseId(branchName, franchiseId)).thenReturn(Mono.just(false));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(mockBranch));
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(mockFranchise));
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(mockFranchise));

        Mono<Branch> result = addBranchToFranchiseUseCase.execute(franchiseId, branchName);

        StepVerifier.create(result)
                .assertNext(branch -> {
                    assertThat(branch).isNotNull();
                    assertThat(branch.getName()).isEqualTo("Test Branch");
                    assertThat(branch.getFranchiseId()).isEqualTo(franchiseId);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when franchise does not exist")
    void shouldFailWhenFranchiseDoesNotExist() {
        String franchiseId = "non-existent-franchise";
        String branchName = "Some Branch";

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(false));
        when(branchRepository.save(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = addBranchToFranchiseUseCase.execute(franchiseId, branchName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise not found"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when branch name already exists in franchise")
    void shouldFailWhenBranchNameExists() {
        String franchiseId = "franchise-id-123";
        String branchName = "Existing Branch";

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.existsByNameAndFranchiseId(branchName, franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.save(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = addBranchToFranchiseUseCase.execute(franchiseId, branchName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch name already exists in this franchise"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise ID is empty")
    void shouldFailWhenFranchiseIdIsEmpty() {
        when(franchiseRepository.existsById(any())).thenReturn(Mono.just(true));
        when(branchRepository.save(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = addBranchToFranchiseUseCase.execute("", "Branch Name");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when branch name is empty")
    void shouldFailWhenBranchNameIsEmpty() {
        when(franchiseRepository.existsById(any())).thenReturn(Mono.just(true));
        when(branchRepository.save(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = addBranchToFranchiseUseCase.execute("franchise-id-123", " ");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch name cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when branch name exceeds 50 characters")
    void shouldFailWhenBranchNameIsTooLong() {
        String longName = "a".repeat(51);
        when(franchiseRepository.existsById(any())).thenReturn(Mono.just(true));
        when(branchRepository.save(any())).thenReturn(Mono.just(mockBranch));
        Mono<Branch> result = addBranchToFranchiseUseCase.execute("franchise-id-123", longName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Branch name cannot exceed 50 characters"))
                .verify();
    }
}