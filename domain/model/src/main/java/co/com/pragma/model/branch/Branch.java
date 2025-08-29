package co.com.pragma.model.branch;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder(toBuilder = true)
public class Branch {
    private String id;
    private String name;
    private String franchiseId;
    private List<String> productIds;
}