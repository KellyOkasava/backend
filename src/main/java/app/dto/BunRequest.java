package app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BunRequest {

    @NotNull(message = "Цена булочки обязательна")
    @Positive(message = "Цена булочки должна быть больше 0")
    private Integer price;

    public BunRequest() {
    }

    public BunRequest(Integer price) {
        this.price = price;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }
}
