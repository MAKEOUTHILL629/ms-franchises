package co.com.pragma.api.branch.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BranchResponse {
    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("franchiseId")
    private String franchiseId;

    @JsonProperty("productIds")
    private List<String> productIds;
}