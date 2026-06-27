import generator.UserCredsGenerator;
import models.UserCreds;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.UserSteps;
import utils.Utils;

import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.CoreMatchers.equalTo;

public class UserLoginTest {
    private final UserSteps userSteps = new UserSteps();

    private UserCreds userCreds;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        Utils utils = new Utils();
        List<String> userData = utils.createUserForTests(); // Один вызов!

        accessToken = userData.get(0);
        String userEmail = userData.get(1);
        String userPassword = userData.get(3);

        userCreds = UserCreds.builder()
                .email(userEmail)
                .password(userPassword)
                .build();

    }

    @Test
    @DisplayName("Авторизация пользователя с корректными данными")
    public void loginUser() {

        userSteps.loginUser(userCreds)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true));
    }

    @ParameterizedTest
    @MethodSource("loginUserWithInvalidFields")
    @DisplayName("Авторизация пользователя с некорректными данными")
    public void loginUserInvalidCreds(UserCreds userCreds) {

        userSteps.loginUser(userCreds)
                .statusCode(HttpStatus.SC_UNAUTHORIZED)
                .body("message", equalTo("email or password are incorrect"));
    }

    private static Stream<Arguments> loginUserWithInvalidFields () {

        return Stream.of(
                Arguments.of(UserCredsGenerator.randomUserCreds()),
                Arguments.of(UserCredsGenerator.randomUserCredsWithoutAllFields())
        );
    }

    @AfterEach
    public void tearDown(){
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }
}
