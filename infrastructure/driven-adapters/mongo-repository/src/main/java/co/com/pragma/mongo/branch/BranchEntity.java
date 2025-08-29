package co.com.pragma.mongo.branch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "branches")
@CompoundIndex(def = "{'name': 1, 'franchiseId': 1}", unique = true)
public class BranchEntity {
    @Id
    private String id;
    private String name;
    private String franchiseId;
    private List<String> productIds;
}