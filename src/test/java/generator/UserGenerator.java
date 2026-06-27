package generator;

import com.github.javafaker.Faker;
import models.User;

public class UserGenerator {
    private static final Faker faker = new Faker();

    public static User randomUser() {
        return User.builder()
                .email(faker.internet().emailAddress())
                .password(faker.internet().password())
                .name(faker.name().username())
                .build();
    }

    public static User randomUserWithoutEmail() {
        return User.builder()
                .email(null)
                .password(faker.internet().password())
                .name(faker.name().username())
                .build();
    }

    public static User randomUserWithoutPassword() {
        return User.builder()
                .email(faker.internet().emailAddress())
                .password(null)
                .name(faker.name().username())
                .build();
    }

    public static User randomUserWithoutName() {
        return User.builder()
                .email(faker.internet().emailAddress())
                .password(faker.internet().password())
                .name(null)
                .build();
    }

    public static User randomUserWithoutAllFields() {
        return User.builder()
                .email(null)
                .password(null)
                .name(null)
                .build();
    }
}