package co.com.pragma.api.product;

import co.com.pragma.api.common.dto.ErrorResponse;
import co.com.pragma.api.product.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.accept;

@Configuration
public class ProductRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/branches/{branchId}/products",
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "addProduct",
                            summary = "Add product to branch",
                            description = "Creates a new product and adds it to the specified branch",
                            tags = {"Products"},
                            parameters = {
                                    @Parameter(
                                            name = "branchId",
                                            in = ParameterIn.PATH,
                                            required = true,
                                            description = "Unique identifier of the branch",
                                            schema = @Schema(type = "string")
                                    )
                            },
                            requestBody = @RequestBody(
                                    description = "Product creation data",
                                    required = true,
                                    content = @Content(
                                            mediaType = "application/json",
                                            schema = @Schema(implementation = CreateProductRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Product created successfully",
                                            content = @Content(
                                                    mediaType = "application/json",
                                                    schema = @Schema(implementation = ProductResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid request data",
                                            content = @Content(
                                                    mediaType = "application/json",
                                                    schema = @Schema(implementation = ErrorResponse.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/products/{productId}/stock",
                    method = RequestMethod.PUT,
                    operation = @Operation(
                            operationId = "updateStock",
                            summary = "Update product stock",
                            description = "Updates the stock quantity of an existing product",
                            tags = {"Products"},
                            parameters = {
                                    @Parameter(
                                            name = "productId",
                                            in = ParameterIn.PATH,
                                            required = true,
                                            description = "Unique identifier of the product",
                                            schema = @Schema(type = "string")
                                    )
                            },
                            requestBody = @RequestBody(
                                    description = "New stock quantity",
                                    required = true,
                                    content = @Content(
                                            mediaType = "application/json",
                                            schema = @Schema(implementation = UpdateStockRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Stock updated successfully",
                                            content = @Content(
                                                    mediaType = "application/json",
                                                    schema = @Schema(implementation = ProductResponse.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/products/{productId}/name",
                    method = RequestMethod.PUT,
                    operation = @Operation(
                            operationId = "updateProductName",
                            summary = "Update product name",
                            description = "Updates the name of an existing product",
                            tags = {"Products"},
                            parameters = {
                                    @Parameter(
                                            name = "productId",
                                            in = ParameterIn.PATH,
                                            required = true,
                                            description = "Unique identifier of the product",
                                            schema = @Schema(type = "string")
                                    )
                            },
                            requestBody = @RequestBody(
                                    description = "New product name",
                                    required = true,
                                    content = @Content(
                                            mediaType = "application/json",
                                            schema = @Schema(implementation = UpdateProductNameRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Product name updated successfully",
                                            content = @Content(
                                                    mediaType = "application/json",
                                                    schema = @Schema(implementation = ProductResponse.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/products/{productId}",
                    method = RequestMethod.DELETE,
                    operation = @Operation(
                            operationId = "deleteProduct",
                            summary = "Delete product",
                            description = "Removes a product from its branch",
                            tags = {"Products"},
                            parameters = {
                                    @Parameter(
                                            name = "productId",
                                            in = ParameterIn.PATH,
                                            required = true,
                                            description = "Unique identifier of the product",
                                            schema = @Schema(type = "string")
                                    )
                            },
                            responses = {
                                    @ApiResponse(
                                            responseCode = "204",
                                            description = "Product deleted successfully"
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "Product not found",
                                            content = @Content(
                                                    mediaType = "application/json",
                                                    schema = @Schema(implementation = ErrorResponse.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/franchises/{franchiseId}/top-stock-products",
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "getTopStockByFranchise",
                            summary = "Get top stock products by franchise",
                            description = "Returns the product with the highest stock for each branch in the franchise",
                            tags = {"Products"},
                            parameters = {
                                    @Parameter(
                                            name = "franchiseId",
                                            in = ParameterIn.PATH,
                                            required = true,
                                            description = "Unique identifier of the franchise",
                                            schema = @Schema(type = "string")
                                    )
                            },
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Top stock products retrieved successfully",
                                            content = @Content(
                                                    mediaType = "application/json",
                                                    array = @ArraySchema(schema = @Schema(implementation = ProductWithBranchResponse.class))
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "Franchise not found",
                                            content = @Content(
                                                    mediaType = "application/json",
                                                    schema = @Schema(implementation = ErrorResponse.class)
                                            )
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> productRoutes(ProductHandler handler) {
        return RouterFunctions.route()
                .POST("/api/v1/branches/{branchId}/products",
                        accept(MediaType.APPLICATION_JSON),
                        handler::addProduct)
                .PUT("/api/v1/products/{productId}/stock",
                        accept(MediaType.APPLICATION_JSON),
                        handler::updateStock)
                .PUT("/api/v1/products/{productId}/name",
                        accept(MediaType.APPLICATION_JSON),
                        handler::updateProductName)
                .DELETE("/api/v1/products/{productId}",
                        accept(MediaType.APPLICATION_JSON),
                        handler::deleteProduct)
                .GET("/api/v1/franchises/{franchiseId}/top-stock-products",
                        accept(MediaType.APPLICATION_JSON),
                        handler::getTopStockByFranchise)
                .build();
    }
}