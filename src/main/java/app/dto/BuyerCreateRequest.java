package app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BuyerCreateRequest {

    private String status;

    @NotNull(message = "Баланс кошелька обязателен")
    @Min(value = 0, message = "Баланс кошелька не может быть отрицательным")
    private Integer wallet;

    public BuyerCreateRequest() {
    }

    public BuyerCreateRequest(String status, Integer wallet) {
        this.status = status;
        this.wallet = wallet;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getWallet() {
        return wallet;
    }

    public void setWallet(Integer wallet) {
        this.wallet = wallet;
    }
}
