package co.com.pragma.mongo.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
@CompoundIndex(def = "{'name': 1, 'branchId': 1}", unique = true)
public class ProductEntity {
    @Id
    private String id;
    private String name;
    private Integer stock;
    private String branchId;
}