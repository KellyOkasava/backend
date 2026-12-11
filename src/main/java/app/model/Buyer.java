package app.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "buyers")
public class Buyer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BuyerStatus status;

    @Column(nullable = false)
    private int wallet;

    @JsonIgnore
    @OneToMany(mappedBy = "buyer", fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<Order> orders = new ArrayList<>();

    public Buyer() {
    }

    public Buyer(Integer id, BuyerStatus status, int wallet) {
        this.id = id;
        this.status = status;
        this.wallet = wallet;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public BuyerStatus getStatus() {
        return status;
    }

    public void setStatus(BuyerStatus status) {
        this.status = status;
    }

    public int getWallet() {
        return wallet;
    }

    public void setWallet(int wallet) {
        this.wallet = wallet;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
