package generator;

import models.GetIngredientsInfoResponse;
import models.Ingredient;
import steps.OrderSteps;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrderGenerator {
    private final OrderSteps orderSteps = new OrderSteps();

    public List<String> getRandomIngredientIds(int count) {
        List<String> allIds = getAllIngredientIds();

        if (allIds.isEmpty()) {
            throw new IllegalStateException("Нет доступных ингредиентов");
        }

        if (count <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше 0");
        }

        int actualCount = Math.min(count, allIds.size());

        List<String> shuffled = new ArrayList<>(allIds);
        java.util.Collections.shuffle(shuffled);

        return shuffled.subList(0, actualCount);
    }

    public List<String> getAllIngredientIds() {
        GetIngredientsInfoResponse response = orderSteps.getIngredientsInfo()
                .extract()
                .as(GetIngredientsInfoResponse.class);

        if (response.getData() == null || response.getData().isEmpty()) {
            return List.of();
        }

        return response.getData().stream()
                .map(Ingredient::getId)
                .collect(Collectors.toList());
    }


}
