package generator;

import com.github.javafaker.Faker;
import models.UserCreds;

public class UserCredsGenerator {
    private static final Faker faker = new Faker();

    public static UserCreds randomUserCreds() {
        return UserCreds.builder()
                .email(faker.internet().emailAddress())
                .password(faker.internet().password())
                .build();
    }

    public static UserCreds randomUserCredsWithoutAllFields() {
        return UserCreds.builder()
                .email(null)
                .password(null)
                .build();
    }

    public static String randomEmail(){
        return faker.internet().emailAddress();
    }

    public static String randomName(){
        return faker.name().username();
    }
}
