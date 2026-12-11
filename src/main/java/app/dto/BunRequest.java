package app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class BunRequest {

    @NotNull(message = "Цена булочки обязательна")
    @Positive(message = "Цена булочки должна быть больше 0")
    private Integer price;

    @Size(max = 100, message = "Название булочки не должно превышать 100 символов")
    private String name;

    public BunRequest() {
    }

    public BunRequest(Integer price) {
        this.price = price;
    }

    public BunRequest(Integer price, String name) {
        this.price = price;
        this.name = name;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}