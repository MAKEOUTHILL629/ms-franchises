package co.com.pragma.config;

import co.com.pragma.model.branch.gateways.BranchRepository;
import co.com.pragma.model.franchise.gateways.FranchiseRepository;
import co.com.pragma.model.product.gateways.ProductRepository;
import co.com.pragma.usecase.branch.AddBranchToFranchiseUseCase;
import co.com.pragma.usecase.branch.UpdateBranchNameUseCase;
import co.com.pragma.usecase.franchise.CreateFranchiseUseCase;
import co.com.pragma.usecase.franchise.GetFranchiseUseCase;
import co.com.pragma.usecase.franchise.UpdateFranchiseNameUseCase;
import co.com.pragma.usecase.product.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(basePackages = "co.com.pragma.usecase",
        includeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$")
        },
        useDefaultFilters = false)
public class UseCasesConfig {
    @Bean
    public CreateFranchiseUseCase createFranchiseUseCase(FranchiseRepository franchiseRepository) {
        return new CreateFranchiseUseCase(franchiseRepository);
    }

    @Bean
    public GetFranchiseUseCase getFranchiseUseCase(FranchiseRepository franchiseRepository) {
        return new GetFranchiseUseCase(franchiseRepository);
    }

    @Bean
    public UpdateFranchiseNameUseCase updateFranchiseNameUseCase(FranchiseRepository franchiseRepository) {
        return new UpdateFranchiseNameUseCase(franchiseRepository);
    }

    @Bean
    public AddBranchToFranchiseUseCase addBranchToFranchiseUseCase(
            BranchRepository branchRepository,
            FranchiseRepository franchiseRepository) {
        return new AddBranchToFranchiseUseCase(branchRepository, franchiseRepository);
    }

    @Bean
    public UpdateBranchNameUseCase updateBranchNameUseCase(BranchRepository branchRepository) {
        return new UpdateBranchNameUseCase(branchRepository);
    }

    @Bean
    public AddProductToBranchUseCase addProductToBranchUseCase(
            ProductRepository productRepository,
            BranchRepository branchRepository) {
        return new AddProductToBranchUseCase(productRepository, branchRepository);
    }

    @Bean
    public GetTopStockProductsByFranchiseUseCase getTopStockProductsByFranchiseUseCase(
            ProductRepository productRepository,
            FranchiseRepository franchiseRepository) {
        return new GetTopStockProductsByFranchiseUseCase(productRepository, franchiseRepository);
    }

    @Bean
    public UpdateProductNameUseCase updateProductNameUseCase(ProductRepository productRepository) {
        return new UpdateProductNameUseCase(productRepository);
    }

    @Bean
    public UpdateProductStockUseCase updateProductStockUseCase(ProductRepository productRepository) {
        return new UpdateProductStockUseCase(productRepository);
    }

    @Bean
    public DeleteProductUseCase deleteProductUseCase(
            ProductRepository productRepository,
            BranchRepository branchRepository) {
        return new DeleteProductUseCase(productRepository, branchRepository);
    }

}
