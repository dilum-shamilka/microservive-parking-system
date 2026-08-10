package lk.ijse.userservice.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private String userId;
    private String name;
    private String email;
    private String password;
    private String role;
    private String contactNo;
}

