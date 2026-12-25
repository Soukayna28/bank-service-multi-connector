package ma.formations.multiconnector.dtos.customer;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCustomerRequest {
    private String username;
    private String firstname;
    private String lastname;
}
