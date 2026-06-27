package models;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
public class User {
    private String email;
    private String password;
    private String name;

}
