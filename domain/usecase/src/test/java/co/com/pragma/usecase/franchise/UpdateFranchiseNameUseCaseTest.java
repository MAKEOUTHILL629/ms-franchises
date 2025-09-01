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
@DisplayName("Update Franchise Name Use Case Test")
class UpdateFranchiseNameUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    private Franchise existingFranchise;
    private Franchise updatedFranchise;

    @BeforeEach
    void setUp() {
        existingFranchise = Franchise.builder()
                .id("franchise-id-123")
                .name("Old Name")
                .branchIds(new ArrayList<>())
                .build();

        updatedFranchise = existingFranchise.toBuilder()
                .name("New Name")
                .build();
    }

    @Test
    @DisplayName("Should update franchise name successfully")
    void shouldUpdateFranchiseNameSuccessfully() {
        String franchiseId = "franchise-id-123";
        String newName = "New Name";

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
        when(franchiseRepository.findByName(newName)).thenReturn(Mono.empty());
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(updatedFranchise));

        Mono<Franchise> result = updateFranchiseNameUseCase.execute(franchiseId, newName);

        StepVerifier.create(result)
                .assertNext(franchise -> {
                    assertThat(franchise).isNotNull();
                    assertThat(franchise.getId()).isEqualTo(franchiseId);
                    assertThat(franchise.getName()).isEqualTo(newName);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail when franchise ID is null")
    void shouldFailWhenFranchiseIdIsNull() {
        when(franchiseRepository.findById(any())).thenReturn(Mono.just(updatedFranchise));
        Mono<Franchise> result = updateFranchiseNameUseCase.execute(null, "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise ID cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when new name is empty")
    void shouldFailWhenNewNameIsEmpty() {
        when(franchiseRepository.findById(any())).thenReturn(Mono.just(updatedFranchise));
        Mono<Franchise> result = updateFranchiseNameUseCase.execute("franchise-id-123", "  ");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise name cannot be empty"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when new name exceeds 50 characters")
    void shouldFailWhenNewNameIsTooLong() {
        String longName = "a".repeat(51);
        when(franchiseRepository.findById(any())).thenReturn(Mono.just(updatedFranchise));
        Mono<Franchise> result = updateFranchiseNameUseCase.execute("franchise-id-123", longName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise name cannot exceed 50 characters"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when franchise is not found")
    void shouldFailWhenFranchiseNotFound() {
        String franchiseId = "non-existent-id";
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

        Mono<Franchise> result = updateFranchiseNameUseCase.execute(franchiseId, "New Name");

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise not found"))
                .verify();
    }

    @Test
    @DisplayName("Should fail when new name already exists in another franchise")
    void shouldFailWhenNameAlreadyExists() {
        String franchiseId = "franchise-id-123";
        String newName = "Existing Name";
        Franchise otherFranchise = Franchise.builder().id("other-id").name(newName).build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
        when(franchiseRepository.findByName(newName)).thenReturn(Mono.just(otherFranchise));
        when(franchiseRepository.save(any())).thenReturn(Mono.just(otherFranchise));

        Mono<Franchise> result = updateFranchiseNameUseCase.execute(franchiseId, newName);

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof IllegalArgumentException &&
                                throwable.getMessage().equals("Franchise name already exists"))
                .verify();
    }

    @Test
    @DisplayName("Should trim new name before saving")
    void shouldTrimNewName() {
        String franchiseId = "franchise-id-123";
        String newNameWithSpaces = "  New Name  ";
        String trimmedNewName = "New Name";

        Franchise trimmedUpdatedFranchise = existingFranchise.toBuilder().name(trimmedNewName).build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
        when(franchiseRepository.findByName(newNameWithSpaces)).thenReturn(Mono.empty());
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(trimmedUpdatedFranchise));

        Mono<Franchise> result = updateFranchiseNameUseCase.execute(franchiseId, newNameWithSpaces);

        StepVerifier.create(result)
                .assertNext(franchise -> {
                    assertThat(franchise.getName()).isEqualTo(trimmedNewName);
                })
                .verifyComplete();
    }
}