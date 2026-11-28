package app.model;

public class Buyer {
    private int id;
    private String status;
    private int wallet;

    public Buyer() {
    }

    public Buyer(int id, String status, int wallet) {
        this.id = id;
        this.status = status;
        this.wallet = wallet;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getWallet() {
        return wallet;
    }

    public void setWallet(int wallet) {
        this.wallet = wallet;
    }
}
