package app.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Buyer buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bun_id")
    private Bun bun;

    @Column(name = "bun_price_snapshot", nullable = false)
    private int bunPriceSnapshot;

    @Column(name = "total_paid", nullable = false)
    private int totalPaid;

    @Column(nullable = false, length = 255)
    private String comment = "Покупка на витрине";

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public Order() {
    }

    public Order(Integer id, Buyer buyer, Bun bun, int bunPriceSnapshot, int totalPaid, String comment) {
        this.id = id;
        this.buyer = buyer;
        this.bun = bun;
        this.bunPriceSnapshot = bunPriceSnapshot;
        this.totalPaid = totalPaid;
        this.comment = (comment == null || comment.isBlank()) ? "Покупка на витрине" : comment.trim();
        this.createdAt = OffsetDateTime.now();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Buyer getBuyer() {
        return buyer;
    }

    public void setBuyer(Buyer buyer) {
        this.buyer = buyer;
    }

    public Bun getBun() {
        return bun;
    }

    public void setBun(Bun bun) {
        this.bun = bun;
    }

    public int getBunPriceSnapshot() {
        return bunPriceSnapshot;
    }

    public void setBunPriceSnapshot(int bunPriceSnapshot) {
        this.bunPriceSnapshot = bunPriceSnapshot;
    }

    public int getTotalPaid() {
        return totalPaid;
    }

    public void setTotalPaid(int totalPaid) {
        this.totalPaid = totalPaid;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = (comment == null || comment.isBlank()) ? "Покупка на витрине" : comment.trim();
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}