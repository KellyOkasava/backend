package app.dto;

import jakarta.validation.constraints.Min;

public class BuyerUpdateRequest {

    private String status;

    @Min(value = 0, message = "Баланс не может быть отрицательным")
    private Integer wallet;

    public BuyerUpdateRequest() {
    }

    public BuyerUpdateRequest(String status, Integer wallet) {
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
