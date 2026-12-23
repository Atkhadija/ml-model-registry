package ma.inpt.mlmodelregistry.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
@NoArgsConstructor
public class ModelUpdateDTO {

    @Size(min = 3, max = 50)
    private String name;

    @Size(min = 6, max = 1000)
    private String description;

    @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other")
    private String framework;

    private String version;

    @Size(min = 6, max = 200)
    private String artifactUrl;

    private List<String> tags;
}
