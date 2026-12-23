package ma.inpt.mlmodelregistry.dto;



import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
@NoArgsConstructor
public class ModelCreateDTO {

    @NotBlank
    @Size(min = 3, max = 50)
    private String name;

    @NotBlank
    @Size(min = 6, max = 1000)
    private String description;

    @NotBlank
    @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other")
    private String framework;

    @NotBlank
    private String version;

    @NotBlank
    @Size(min = 6, max = 200)
    private String artifactUrl;

    private List<String> tags;

    @NotBlank
    private String owner;
}
