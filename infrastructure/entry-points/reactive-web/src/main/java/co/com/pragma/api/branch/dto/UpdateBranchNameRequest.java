package co.com.pragma.api.branch.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateBranchNameRequest {
    @NotBlank(message = "Branch name is required")
    @Size(max = 50, message = "Branch name cannot exceed 50 characters")
    @JsonProperty("name")
    private String name;
}
