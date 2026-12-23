package ma.inpt.mlmodelregistry.dto;


import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
public class LocationDTO {

    @Size(min = 5, max = 100)
    private String street;

    @Size(min = 2, max = 30)
    private String city;

    @Size(min = 2, max = 30)
    private String state;

    @Size(min = 2, max = 30)
    private String country;

    private String timezone;
}
