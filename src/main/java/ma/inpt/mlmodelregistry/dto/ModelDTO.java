package ma.inpt.mlmodelregistry.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
public class ModelDTO {

    private String id;
    private String name;
    private String description;
    private String framework;
    private String version;
    private String artifactUrl;
    private int downloads;
    private List<String> tags;
    private LocalDateTime publishDate;
    private UserPreviewDTO owner;
}
