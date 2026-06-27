package models;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
public class UserCreds {
    private String email;
    private String password;
}
