package co.com.pragma.mongo.branch;

import co.com.pragma.model.branch.Branch;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {

    public BranchEntity toEntity(Branch branch) {
        return BranchEntity.builder()
                .id(branch.getId())
                .name(branch.getName())
                .franchiseId(branch.getFranchiseId())
                .productIds(branch.getProductIds())
                .build();
    }

    public Branch toDomain(BranchEntity entity) {
        return Branch.builder()
                .id(entity.getId())
                .name(entity.getName())
                .franchiseId(entity.getFranchiseId())
                .productIds(entity.getProductIds())
                .build();
    }
}