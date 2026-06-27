import generator.UserCredsGenerator;
import generator.UserGenerator;
import models.User;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.UserSteps;
import utils.Utils;

import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;

public class UserInfoTest {
    private final UserSteps userSteps = new UserSteps();

    private String userEmail;
    private String userName;
    private String accessToken;
    private String userPassword;

    @BeforeEach
    public void setUp() {
        Utils utils = new Utils();
        List<String> userData = utils.createUserForTests(); // Один вызов!

        accessToken = userData.get(0);
        userEmail = userData.get(1);
        userName = userData.get(2);
        userPassword = userData.get(3);
    }

    @Test
    @DisplayName("Получение данных пользователя с авторизацией")
    public void getUserInfoWithAuth() {

        userSteps.getUserInfo(accessToken)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .body("user.email", equalTo(userEmail))
                .body("user.name", equalTo(userName));
    }

    @Test
    @DisplayName("Получение данных пользователя без авторизации")
    public void getUserInfoWithoutAuth() {

        userSteps.getUserInfo()
                .statusCode(HttpStatus.SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение email пользователя с авторизацией")
    public void updateUserEmailWithAuth() {
        String updatedEmail = UserCredsGenerator.randomEmail();
        User updatedUser = new User(
                updatedEmail,
                userPassword,
                userName
        );

        userSteps.updateUserInfo(updatedUser, accessToken)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .body("user.email", equalTo(updatedEmail))
                .body("user.name", equalTo(userName));
    }

    @Test
    @DisplayName("Изменение email пользователя на email существующего пользователя с авторизацией")
    public void updateUserAlreadyExistedEmailWithAuth() {
        User secondUser = UserGenerator.randomUser();
        String secondUserEmail = secondUser.getEmail();

        userSteps.createUser(secondUser)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true));

        User updatedUser = new User(
                secondUserEmail,
                userPassword,
                userName
        );

        userSteps.updateUserInfo(updatedUser, accessToken)
                .statusCode(HttpStatus.SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User with such email already exists"));
    }

    @Test
    @DisplayName("Изменение name пользователя с авторизацией")
    public void updateUserNameWithAuth() {
        String updatedName = UserCredsGenerator.randomName();
        User updatedUser = new User(
                userEmail,
                userPassword,
                updatedName
        );

        userSteps.updateUserInfo(updatedUser, accessToken)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .body("user.email", equalTo(userEmail))
                .body("user.name", equalTo(updatedName));
    }

    @Test
    @DisplayName("Изменение email пользователя без авторизации")
    public void updateUserEmailWithoutAuth() {
        String updatedEmail = UserCredsGenerator.randomEmail();
        User updatedUser = new User(
                updatedEmail,
                userPassword,
                userName
        );

        userSteps.updateUserInfo(updatedUser)
                .statusCode(HttpStatus.SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение name пользователя без авторизации")
    public void updateUserNameWithoutAuth() {
        String updatedName = UserCredsGenerator.randomName();
        User updatedUser = new User(
                userEmail,
                userPassword,
                updatedName
        );

        userSteps.updateUserInfo(updatedUser)
                .statusCode(HttpStatus.SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @AfterEach
    public void tearDown(){
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

}
