package ma.inpt.mlmodelregistry.dto;



import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class EvaluationDTO {

    private String id;
    private String metric;
    private Double value;
    private String datasetName;
    private String comment;
    private UserPreviewDTO author;
    private String model;
    private LocalDateTime publishDate;
}
