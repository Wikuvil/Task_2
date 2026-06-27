package steps;

import constants.Api;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import models.Order;

import static constants.Api.*;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class OrderSteps {

    public OrderSteps(){
        RestAssured.baseURI = Api.BASE_URL;
    }

    @Step("Получение данных об ингредиентах")
    public ValidatableResponse getIngredientsInfo() {
        return given()
                .contentType(JSON)
                .when()
                .get(API_INGREDIENTS)
                .then();
    }

    @Step("Получение списка заказов конкретного пользователя с токеном")
    public ValidatableResponse getUserOrdersList(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .contentType(JSON)
                .when()
                .get(API_ORDERS)
                .then();
    }

    @Step("Получение списка заказов конкретного пользователя без токена")
    public ValidatableResponse getUserOrdersList() {
        return given()
                .contentType(JSON)
                .when()
                .get(API_ORDERS)
                .then();
    }

    @Step("Создание заказа с токеном")
    public ValidatableResponse createOrder(Order order, String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .contentType(JSON)
                .body(order)
                .when()
                .post(API_ORDERS)
                .then();
    }

    @Step("Создание заказа без токена")
    public ValidatableResponse createOrder(Order order) {
        return given()
                .contentType(JSON)
                .body(order)
                .when()
                .post(API_ORDERS)
                .then();
    }
}
