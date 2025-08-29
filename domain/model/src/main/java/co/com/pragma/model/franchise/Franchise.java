package co.com.pragma.model.franchise;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder(toBuilder = true)
public class Franchise {
    private String id;
    private String name;
    private List<String> branchIds;
}