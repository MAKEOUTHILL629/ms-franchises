package co.com.pragma.api.franchise.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateFranchiseNameRequest {
    @NotBlank(message = "Franchise name is required")
    @Size(max = 50, message = "Franchise name cannot exceed 50 characters")
    @JsonProperty("name")
    private String name;
}