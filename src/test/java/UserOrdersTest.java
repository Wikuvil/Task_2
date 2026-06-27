import org.apache.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.OrderSteps;
import steps.UserSteps;
import utils.Utils;

import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserOrdersTest {
    private final OrderSteps orderSteps = new OrderSteps();
    private final UserSteps userSteps = new UserSteps();

    private String accessToken;
    private List<String> ingredients;

    @BeforeEach
    public void setUp() {
        Utils utils = new Utils();
        List<String> userData = utils.createUserForTests();
        accessToken = userData.get(0);

        ingredients = utils.createOrderForTests(accessToken);
    }

    @Test
    @DisplayName("Получение списка заказов конкретного пользователя с авторизацией")
    public void getUserOrdersListWithAuth() {

        orderSteps.getUserOrdersList(accessToken)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .body("orders[0]._id", notNullValue())
                .body("orders[0].ingredients", equalTo(ingredients))
                .body("orders[0].status", equalTo("done"))
                .body("orders[0].name", notNullValue())
                .body("orders[0].createdAt", notNullValue())
                .body("orders[0].updatedAt", notNullValue())
                .body("orders[0].number", notNullValue())
                .body("total", notNullValue())
                .body("totalToday", notNullValue());
    }

    @Test
    @DisplayName("Получение списка заказов конкретного пользователя без авторизации")
    public void getUserOrdersListWithoutAuth() {

        orderSteps.getUserOrdersList()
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
