package app.model;

import jakarta.persistence.*;

@Entity
@Table(name = "buns")
public class Bun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false, length = 100)
    private String name = "Классическая булочка";

    public Bun() {
    }

    public Bun(Integer id, int price) {
        this.id = id;
        this.price = price;
        this.name = "Классическая булочка";
    }

    public Bun(Integer id, int price, String name) {
        this.id = id;
        this.price = price;
        this.name = (name == null || name.isBlank()) ? "Классическая булочка" : name.trim();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = (name == null || name.isBlank()) ? "Классическая булочка" : name.trim();
    }
}
