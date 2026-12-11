package app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OrderCreateRequest {

    @NotNull(message = "Поле buyerId обязательно")
    private Integer buyerId;

    @NotNull(message = "Поле bunId обязательно")
    private Integer bunId;

    @Size(max = 255, message = "Комментарий не должен превышать 255 символов")
    private String comment;

    public OrderCreateRequest() {
    }

    public OrderCreateRequest(Integer buyerId, Integer bunId, String comment) {
        this.buyerId = buyerId;
        this.bunId = bunId;
        this.comment = comment;
    }

    public Integer getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Integer buyerId) {
        this.buyerId = buyerId;
    }

    public Integer getBunId() {
        return bunId;
    }

    public void setBunId(Integer bunId) {
        this.bunId = bunId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}