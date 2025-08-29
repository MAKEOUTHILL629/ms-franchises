package co.com.pragma.api.franchise;

import co.com.pragma.api.common.ValidationUtils;
import co.com.pragma.api.common.dto.ErrorResponse;
import co.com.pragma.api.franchise.dto.CreateFranchiseRequest;
import co.com.pragma.api.franchise.dto.FranchiseResponse;
import co.com.pragma.api.franchise.dto.UpdateFranchiseNameRequest;
import co.com.pragma.model.franchise.Franchise;
import co.com.pragma.usecase.franchise.CreateFranchiseUseCase;
import co.com.pragma.usecase.franchise.GetFranchiseUseCase;
import co.com.pragma.usecase.franchise.UpdateFranchiseNameUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class FranchiseHandler {

    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final GetFranchiseUseCase getFranchiseUseCase;
    private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    public Mono<ServerResponse> createFranchise(ServerRequest request) {
        return request.bodyToMono(CreateFranchiseRequest.class)
                .flatMap(req -> ValidationUtils.validateFranchiseName(req.getName())
                        .then(createFranchiseUseCase.execute(req.getName())))
                .map(this::toFranchiseResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> getFranchise(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return getFranchiseUseCase.execute(franchiseId)
                .map(this::toFranchiseResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> updateFranchiseName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return request.bodyToMono(UpdateFranchiseNameRequest.class)
                .flatMap(req -> ValidationUtils.validateFranchiseName(req.getName())
                        .then(updateFranchiseNameUseCase.execute(franchiseId, req.getName())))
                .map(this::toFranchiseResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
    }

    private FranchiseResponse toFranchiseResponse(Franchise franchise) {
        return FranchiseResponse.builder()
                .id(franchise.getId())
                .name(franchise.getName())
                .branchIds(franchise.getBranchIds())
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