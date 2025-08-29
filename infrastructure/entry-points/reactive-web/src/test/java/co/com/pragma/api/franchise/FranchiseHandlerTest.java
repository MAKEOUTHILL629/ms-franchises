package co.com.pragma.api.franchise;

import co.com.pragma.api.franchise.dto.CreateFranchiseRequest;
import co.com.pragma.model.franchise.Franchise;
import co.com.pragma.usecase.franchise.CreateFranchiseUseCase;
import co.com.pragma.usecase.franchise.GetFranchiseUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;

import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;


@ExtendWith(MockitoExtension.class)
@DisplayName("Franchise Handler Tests")
class FranchiseHandlerTest {
    @Mock
    private CreateFranchiseUseCase createFranchiseUseCase;

    @Mock
    private GetFranchiseUseCase getFranchiseUseCase;

    @Mock
    private ServerRequest serverRequest;

    @InjectMocks
    private FranchiseHandler franchiseHandler;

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
    @DisplayName("Should create franchise and return 200 OK")
    void shouldCreateFranchiseSuccessfully() {
        CreateFranchiseRequest request = new CreateFranchiseRequest();
        request.setName("Test Franchise");

        when(serverRequest.bodyToMono(CreateFranchiseRequest.class)).thenReturn(Mono.just(request));
        when(createFranchiseUseCase.execute("Test Franchise")).thenReturn(Mono.just(mockFranchise));

        Mono<ServerResponse> result = franchiseHandler.createFranchise(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.statusCode().value()).isEqualTo(200);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return 400 Bad Request when use case fails")
    void shouldReturn400WhenUseCaseFails() {
        CreateFranchiseRequest request = new CreateFranchiseRequest();
        request.setName("Invalid Name");

        when(serverRequest.bodyToMono(CreateFranchiseRequest.class)).thenReturn(Mono.just(request));
        when(createFranchiseUseCase.execute("Invalid Name"))
                .thenReturn(Mono.error(new IllegalArgumentException("Franchise name already exists")));

        Mono<ServerResponse> result = franchiseHandler.createFranchise(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.statusCode().value()).isEqualTo(400);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should get franchise by ID successfully")
    void shouldGetFranchiseByIdSuccessfully() {
        String franchiseId = "franchise-id-123";
        when(serverRequest.pathVariable("franchiseId")).thenReturn(franchiseId);
        when(getFranchiseUseCase.execute(franchiseId)).thenReturn(Mono.just(mockFranchise));

        Mono<ServerResponse> result = franchiseHandler.getFranchise(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.statusCode().value()).isEqualTo(200);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return 500 when unexpected error occurs")
    void shouldReturn500WhenUnexpectedError() {
        CreateFranchiseRequest request = new CreateFranchiseRequest();
        request.setName("Test Franchise");

        when(serverRequest.bodyToMono(CreateFranchiseRequest.class)).thenReturn(Mono.just(request));
        when(createFranchiseUseCase.execute("Test Franchise"))
                .thenReturn(Mono.error(new RuntimeException("Database connection failed")));

        Mono<ServerResponse> result = franchiseHandler.createFranchise(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.statusCode().value()).isEqualTo(500);
                })
                .verifyComplete();
    }
}