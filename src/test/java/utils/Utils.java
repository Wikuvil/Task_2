package utils;

import generator.OrderGenerator;
import models.Order;
import models.User;
import models.UserCreds;
import org.apache.http.HttpStatus;
import steps.OrderSteps;
import steps.UserSteps;
import generator.UserGenerator;

import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;

public class Utils {

    public List<String> createUserForTests() {
        UserSteps userSteps = new UserSteps();

        User user = UserGenerator.randomUser();
        String userEmail = user.getEmail();
        String userPassword = user.getPassword();
        String userName = user.getName();

        UserCreds userCreds = UserCreds.builder()
                .email(userEmail)
                .password(userPassword)
                .build();

        userSteps.createUser(user)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true));

        String accessToken = userSteps.loginUser(userCreds)
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .jsonPath()
                .getString("accessToken");

        return List.of(accessToken, userEmail, userName, userPassword);
    }

    public List<String> createOrderForTests(String accessToken) {
        OrderSteps orderSteps = new OrderSteps();

        OrderGenerator generator = new OrderGenerator();
        List<String> ingredients = generator.getRandomIngredientIds(2);
        Order order = new Order(ingredients);

        orderSteps.createOrder(order, accessToken)
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true));

        return ingredients;
    }
}
