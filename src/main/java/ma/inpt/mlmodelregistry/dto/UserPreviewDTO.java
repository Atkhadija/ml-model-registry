package ma.inpt.mlmodelregistry.dto;



import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserPreviewDTO {

    private String id;
    private String title;
    private String firstName;
    private String lastName;
    private String picture;
}
