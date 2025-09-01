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

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Get Franchise Use Case Test")
class GetFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private GetFranchiseUseCase getFranchiseUseCase;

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
    @DisplayName("Should get franchise successfully when valid id is provided")
    void shouldGetFranchiseSuccessfully() {
        String franchiseId = "franchise-id-123";
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(mockFranchise));

        Mono<Franchise> result = getFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .assertNext(franchise -> {
                    assertThat(franchise).isNotNull();
                    assertThat(franchise.getId()).isEqualTo(franchiseId);
                    assertThat(franchise.getName()).isEqualTo("Test Franchise");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when franchise is not found")
    void shouldFailWhenFranchiseNotFound() {
        String franchiseId = "non-existent-id";
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

        Mono<Franchise> result = getFranchiseUseCase.execute(franchiseId);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise not found"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise id is null")
    void shouldFailWhenIdIsNull() {
        when(franchiseRepository.findById(any())).thenReturn(Mono.just(mockFranchise));
        Mono<Franchise> result = getFranchiseUseCase.execute(null);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise id is empty")
    void shouldFailWhenIdIsEmpty() {
        when(franchiseRepository.findById(any())).thenReturn(Mono.just(mockFranchise));
        Mono<Franchise> result = getFranchiseUseCase.execute("");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise id is blank")
    void shouldFailWhenIdIsBlank() {
        when(franchiseRepository.findById(any())).thenReturn(Mono.just(mockFranchise));
        Mono<Franchise> result = getFranchiseUseCase.execute("   ");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }
}