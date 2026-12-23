package ma.inpt.mlmodelregistry.dto;


import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

@Data
@NoArgsConstructor
public class UserUpdateDTO {

    @Pattern(regexp = "mr|miss|dr|")
    private String title;

    private String firstName;

    private String lastName;

    private String organization;

    private LocalDate dateOfBirth;

    private String phone;

    private String picture;

    @Valid
    private LocationDTO location;
}

