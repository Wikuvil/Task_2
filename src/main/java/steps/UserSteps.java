package steps;

import constants.Api;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import models.User;
import models.UserCreds;

import static constants.Api.*;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class UserSteps {

    public UserSteps(){
        RestAssured.baseURI = Api.BASE_URL;
    }

    @Step("Создание нового пользователя")
    public ValidatableResponse createUser(User user) {
        return given()
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .post(API_REGISTER)
                .then();
    }

    @Step("Авторизация пользователя")
    public ValidatableResponse loginUser(UserCreds userCreds) {
        return given()
                .contentType(JSON)
                .and()
                .body(userCreds)
                .when()
                .post(API_LOGIN)
                .then();
    }

    @Step("Удаление пользователя")
    public void deleteUser(String accessToken) {
        given()
                .header("Authorization", accessToken)
                .contentType(JSON)
                .when()
                .delete(API_USER)
                .then();
    }

    @Step("Изменение данных пользователя с токеном")
    public ValidatableResponse updateUserInfo(User user, String accessToken){
        return given()
                .header("Authorization", accessToken)
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .patch(API_USER)
                .then();
    }

    @Step("Изменение данных пользователя без токена")
    public ValidatableResponse updateUserInfo(User user){
        return given()
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .patch(API_USER)
                .then();
    }

    @Step("Получение данных пользователя с токеном")
    public ValidatableResponse getUserInfo(String accessToken){
        return given()
                .header("Authorization", accessToken)
                .contentType(JSON)
                .when()
                .get(API_USER)
                .then();
    }

    @Step("Получение данных пользователя без токена")
    public ValidatableResponse getUserInfo(){
        return given()
                .contentType(JSON)
                .when()
                .get(API_USER)
                .then();
    }
}
