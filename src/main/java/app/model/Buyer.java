package app.model;

public class Buyer {
    private int id;
    private BuyerStatus status;
    private int wallet;

    public Buyer() {
    }

    public Buyer(int id, BuyerStatus status, int wallet) {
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
}
