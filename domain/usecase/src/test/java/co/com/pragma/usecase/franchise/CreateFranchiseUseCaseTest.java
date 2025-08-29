package co.com.pragma.usecase.franchise;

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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;


@ExtendWith(MockitoExtension.class)
@DisplayName("Create Franchise Use Case Tests")
class CreateFranchiseUseCaseTest {
    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private CreateFranchiseUseCase createFranchiseUseCase;

    private Franchise mockFranchise;

    @BeforeEach
    void setUp() {
        mockFranchise = Franchise.builder()
                .id("franchise-id-123")
                .name("Test Franchise")
                .branchIds(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Should create franchise successfully when valid name is provided")
    void shouldCreateFranchiseSuccessfully() {
        String franchiseName = "Test Franchise";
        when(franchiseRepository.existsByName(franchiseName)).thenReturn(Mono.just(false));
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(mockFranchise));

        Mono<Franchise> result = createFranchiseUseCase.execute(franchiseName);

        StepVerifier.create(result)
                .assertNext(franchise -> {
                    assertThat(franchise).isNotNull();
                    assertThat(franchise.getName()).isEqualTo("Test Franchise");
                    assertThat(franchise.getId()).isEqualTo("franchise-id-123");
                    assertThat(franchise.getBranchIds()).isEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when franchise name is null")
    void shouldFailWhenNameIsNull() {
        Mono<Franchise> result = createFranchiseUseCase.execute(null);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise name cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise name is empty")
    void shouldFailWhenNameIsEmpty() {
        Mono<Franchise> result = createFranchiseUseCase.execute("");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise name cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise name exceeds 50 characters")
    void shouldFailWhenNameTooLong() {
        String longName = "a".repeat(51);

        Mono<Franchise> result = createFranchiseUseCase.execute(longName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise name cannot exceed 50 characters"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise name already exists")
    void shouldFailWhenNameAlreadyExists() {
        String franchiseName = "Existing Franchise";
        when(franchiseRepository.existsByName(franchiseName)).thenReturn(Mono.just(true));

        Mono<Franchise> result = createFranchiseUseCase.execute(franchiseName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise name already exists"))
                .verify();
    }

    @Test
    @DisplayName("Should trim franchise name before saving")
    void shouldTrimFranchiseName() {
        String franchiseNameWithSpaces = "  Test Franchise  ";
        when(franchiseRepository.existsByName("Test Franchise")).thenReturn(Mono.just(false));
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(mockFranchise));

        Mono<Franchise> result = createFranchiseUseCase.execute(franchiseNameWithSpaces);

        StepVerifier.create(result)
                .assertNext(franchise -> {
                    assertThat(franchise.getName()).isEqualTo("Test Franchise");
                })
                .verifyComplete();
    }
}