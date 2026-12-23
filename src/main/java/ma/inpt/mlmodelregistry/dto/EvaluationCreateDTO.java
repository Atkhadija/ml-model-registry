package ma.inpt.mlmodelregistry.dto;


import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
public class EvaluationCreateDTO {

    @NotBlank
    @Pattern(regexp = "accuracy|f1|auc|rmse|mae")
    private String metric;

    @NotNull
    @DecimalMin("0.0")
    private Double value;

    @NotBlank
    @Size(min = 2, max = 100)
    private String datasetName;

    @Size(min = 2, max = 500)
    private String comment;

    @NotBlank
    private String author;

    @NotBlank
    private String model;
}
