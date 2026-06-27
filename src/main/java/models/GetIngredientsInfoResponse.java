package models;

import lombok.Data;

import java.util.List;

@Data
public class GetIngredientsInfoResponse {
    private boolean success;
    private List<Ingredient> data;
}
