package bank_application.dto;

import bank_application.entity.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private Long userId;

    private String username;

    private Role role;

    private String token;

    private String message;
}