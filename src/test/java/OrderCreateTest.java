import generator.OrderGenerator;
import models.Order;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.OrderSteps;
import steps.UserSteps;
import utils.Utils;

import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {
    private final OrderSteps orderSteps = new OrderSteps();
    String accessToken;

    @Test
    @DisplayName("Получение данных об ингредиентах")
    public void getIngredientsInfo() {
        orderSteps.getIngredientsInfo()
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true));
    }

    public static Stream<Arguments> provideValidOrders() {
        OrderGenerator generator = new OrderGenerator();

        return Stream.of(
                Arguments.of(generator.getRandomIngredientIds(1)),
                Arguments.of(generator.getRandomIngredientIds(2)),
                Arguments.of(generator.getRandomIngredientIds(3))
        );

    }

    @ParameterizedTest
    @MethodSource("provideValidOrders")
    @DisplayName("Создание заказа с ингредиентами без авторизации")
    public void createNewOrderWithIngredientsAndWithoutAuth(List<String> ingredients) {
        Order order = new Order(ingredients);
        orderSteps.createOrder(order)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @ParameterizedTest
    @MethodSource("provideValidOrders")
    @DisplayName("Создание заказа с ингредиентами")
    public void createNewOrderWithIngredientsAndWithAuth(List<String> ingredients) {
        Utils utils = new Utils();
        List<String> userData = utils.createUserForTests();
        accessToken = userData.get(0);

        Order order = new Order(ingredients);
        orderSteps.createOrder(order, accessToken)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void createNewOrderWithoutIngredients() {
        List<String> ingredients = List.of();

        Order order = new Order(ingredients);
        orderSteps.createOrder(order)
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    public static Stream<Arguments> provideInvalidOrders() {

        return Stream.of(
                Arguments.of(List.of("0")),
                Arguments.of(List.of("61c0c5a71d1f82001bdaaa783A")),
                Arguments.of(List.of("$*@#!("))
        );

    }

    @ParameterizedTest
    @MethodSource("provideInvalidOrders")
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createNewOrderWithInvalidIngredients(List<String> ingredients) {

        Order order = new Order(ingredients);
        orderSteps.createOrder(order)
                .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
    }

    @AfterEach
    public void tearDown() {
        if (accessToken != null) {
            new UserSteps().deleteUser(accessToken);
        }
    }

}