package co.com.pragma.api.branch;

import co.com.pragma.api.branch.dto.CreateBranchRequest;
import co.com.pragma.api.branch.dto.UpdateBranchNameRequest;
import co.com.pragma.model.branch.Branch;
import co.com.pragma.usecase.branch.AddBranchToFranchiseUseCase;
import co.com.pragma.usecase.branch.UpdateBranchNameUseCase;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Branch Handler Tests")
class BranchHandlerTest {

    @Mock
    private AddBranchToFranchiseUseCase addBranchToFranchiseUseCase;

    @Mock
    private UpdateBranchNameUseCase updateBranchNameUseCase;

    @Mock
    private ServerRequest serverRequest;

    @InjectMocks
    private BranchHandler branchHandler;

    private Branch mockBranch;

    @BeforeEach
    void setUp() {
        mockBranch = Branch.builder()
                .id("branch-id-123")
                .name("Test Branch")
                .franchiseId("franchise-id-456")
                .productIds(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Should add branch and return 200 OK")
    void shouldAddBranchSuccessfully() {
        String franchiseId = "franchise-id-456";
        CreateBranchRequest request = new CreateBranchRequest();
        request.setName("Test Branch");

        when(serverRequest.pathVariable("franchiseId")).thenReturn(franchiseId);
        when(serverRequest.bodyToMono(CreateBranchRequest.class)).thenReturn(Mono.just(request));
        when(addBranchToFranchiseUseCase.execute(franchiseId, "Test Branch")).thenReturn(Mono.just(mockBranch));

        Mono<ServerResponse> result = branchHandler.addBranch(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(200))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return 400 Bad Request when adding branch fails")
    void shouldReturn400WhenAddBranchFails() {
        String franchiseId = "franchise-id-456";
        CreateBranchRequest request = new CreateBranchRequest();
        request.setName("Existing Branch");

        when(serverRequest.pathVariable("franchiseId")).thenReturn(franchiseId);
        when(serverRequest.bodyToMono(CreateBranchRequest.class)).thenReturn(Mono.just(request));
        when(addBranchToFranchiseUseCase.execute(franchiseId, "Existing Branch"))
                .thenReturn(Mono.error(new IllegalArgumentException("Branch name already exists")));

        Mono<ServerResponse> result = branchHandler.addBranch(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(400))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should update branch name and return 200 OK")
    void shouldUpdateBranchNameSuccessfully() {
        String branchId = "branch-id-123";
        UpdateBranchNameRequest request = new UpdateBranchNameRequest();
        request.setName("New Branch Name");

        when(serverRequest.pathVariable("branchId")).thenReturn(branchId);
        when(serverRequest.bodyToMono(UpdateBranchNameRequest.class)).thenReturn(Mono.just(request));
        when(updateBranchNameUseCase.execute(branchId, "New Branch Name")).thenReturn(Mono.just(mockBranch));

        Mono<ServerResponse> result = branchHandler.updateBranchName(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(200))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return 400 Bad Request when updating branch name fails")
    void shouldReturn400WhenUpdateBranchNameFails() {
        String branchId = "branch-id-123";
        UpdateBranchNameRequest request = new UpdateBranchNameRequest();
        request.setName("Invalid Name");

        when(serverRequest.pathVariable("branchId")).thenReturn(branchId);
        when(serverRequest.bodyToMono(UpdateBranchNameRequest.class)).thenReturn(Mono.just(request));
        when(updateBranchNameUseCase.execute(branchId, "Invalid Name"))
                .thenReturn(Mono.error(new IllegalArgumentException("Branch not found")));

        Mono<ServerResponse> result = branchHandler.updateBranchName(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(400))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return 500 when unexpected error occurs")
    void shouldReturn500WhenUnexpectedError() {
        String franchiseId = "franchise-id-456";
        CreateBranchRequest request = new CreateBranchRequest();
        request.setName("Test Branch");

        when(serverRequest.pathVariable("franchiseId")).thenReturn(franchiseId);
        when(serverRequest.bodyToMono(CreateBranchRequest.class)).thenReturn(Mono.just(request));
        when(addBranchToFranchiseUseCase.execute(franchiseId, "Test Branch"))
                .thenReturn(Mono.error(new RuntimeException("Unexpected error")));

        Mono<ServerResponse> result = branchHandler.addBranch(serverRequest);

        StepVerifier.create(result)
                .assertNext(response -> assertThat(response.statusCode().value()).isEqualTo(500))
                .verifyComplete();
    }
}
