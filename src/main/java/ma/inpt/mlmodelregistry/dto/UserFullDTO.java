package ma.inpt.mlmodelregistry.dto;


import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
public class UserFullDTO {

    private String id;
    private String title;
    private String firstName;
    private String lastName;
    private String email;
    private String organization;
    private LocalDate dateOfBirth;
    private String registerDate;
    private String phone;
    private String picture;
    private LocationDTO location;
}
