package co.com.pragma.api.branch;

import co.com.pragma.api.branch.dto.BranchResponse;
import co.com.pragma.api.branch.dto.CreateBranchRequest;
import co.com.pragma.api.branch.dto.UpdateBranchNameRequest;
import co.com.pragma.api.common.ValidationUtils;
import co.com.pragma.api.common.dto.ErrorResponse;
import co.com.pragma.model.branch.Branch;
import co.com.pragma.usecase.branch.AddBranchToFranchiseUseCase;
import co.com.pragma.usecase.branch.UpdateBranchNameUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class BranchHandler {

    private final AddBranchToFranchiseUseCase addBranchToFranchiseUseCase;
    private final UpdateBranchNameUseCase updateBranchNameUseCase;

    public Mono<ServerResponse> addBranch(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return request.bodyToMono(CreateBranchRequest.class).
                flatMap(req -> ValidationUtils.validateBranchName(req.getName())
                        .then(addBranchToFranchiseUseCase.execute(franchiseId, req.getName())))
                .map(this::toBranchResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> updateBranchName(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        return request.bodyToMono(UpdateBranchNameRequest.class)
                .flatMap(req -> ValidationUtils.validateBranchName(req.getName())
                        .then(updateBranchNameUseCase.execute(branchId, req.getName())))
                .map(this::toBranchResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }


    private BranchResponse toBranchResponse(Branch branch) {
        return BranchResponse.builder()
                .id(branch.getId())
                .name(branch.getName())
                .franchiseId(branch.getFranchiseId())
                .productIds(branch.getProductIds())
                .build();
    }

    private Mono<ServerResponse> handleError(Throwable throwable) {
        if (throwable instanceof IllegalArgumentException) {
            return ServerResponse.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(ErrorResponse.builder()
                            .message(throwable.getMessage())
                            .status(400)
                            .error("Bad Request")
                            .build());
        }
        return ServerResponse.status(500)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ErrorResponse.builder()
                        .message("Internal server error occurred")
                        .status(500)
                        .error("Internal Server Error")
                        .build());
    }
}