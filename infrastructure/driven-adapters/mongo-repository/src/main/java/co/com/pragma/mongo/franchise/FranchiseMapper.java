package co.com.pragma.mongo.franchise;

import co.com.pragma.model.franchise.Franchise;
import org.springframework.stereotype.Component;

@Component
public class FranchiseMapper {
    public FranchiseEntity toEntity(Franchise franchise) {
        return FranchiseEntity.builder()
                .id(franchise.getId())
                .name(franchise.getName())
                .branchIds(franchise.getBranchIds())
                .build();
    }

    public Franchise toDomain(FranchiseEntity entity) {
        return Franchise.builder()
                .id(entity.getId())
                .name(entity.getName())
                .branchIds(entity.getBranchIds())
                .build();
    }
}
