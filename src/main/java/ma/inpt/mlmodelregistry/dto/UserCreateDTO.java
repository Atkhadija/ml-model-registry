package ma.inpt.mlmodelregistry.dto;


import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Data
@NoArgsConstructor
public class UserCreateDTO {

    private String title;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    @Email
    private String email;

    private String organization;

    private LocalDate dateOfBirth;

    private String phone;

    private String picture;

    @Valid
    private LocationDTO location;
}
