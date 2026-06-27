import generator.UserGenerator;
import models.User;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.UserSteps;

import java.util.stream.Stream;

import static org.hamcrest.CoreMatchers.equalTo;

public class UserCreateTest {
    private final UserSteps userSteps = new UserSteps();
    private String accessToken;

    @Test
    @DisplayName("Создание одного уникального пользователя")
    public void createNewUser() {
        User user = UserGenerator.randomUser();

        accessToken = userSteps.createUser(user)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .extract()
                .jsonPath()
                .getString("accessToken");
    }

    @Test
    @DisplayName("Создание двух пользователей с одинаковыми данными")
    public void createTwoSameUsers() {
        User user = UserGenerator.randomUser();

        accessToken = userSteps.createUser(user)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .extract()
                .jsonPath()
                .getString("accessToken");

        userSteps.createUser(user)
                .statusCode(HttpStatus.SC_FORBIDDEN)
                .body("message", equalTo("User already exists"));
    }

    @ParameterizedTest
    @MethodSource("createNewUserWithoutRequiredFields")
    @DisplayName("Создание одного уникального пользователя без обязательных полей")
    public void createNewUserWithoutEmail(User user) {

        userSteps.createUser(user)
                .statusCode(HttpStatus.SC_FORBIDDEN)
                .body("message", equalTo("Email, password and name are required fields"));
    }
    private static Stream<Arguments> createNewUserWithoutRequiredFields () {

        return Stream.of(
                Arguments.of(UserGenerator.randomUserWithoutEmail()),
                Arguments.of(UserGenerator.randomUserWithoutPassword()),
                Arguments.of(UserGenerator.randomUserWithoutName()),
                Arguments.of(UserGenerator.randomUserWithoutAllFields())
        );
    }

    @AfterEach
    public void tearDown(){
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }
}
