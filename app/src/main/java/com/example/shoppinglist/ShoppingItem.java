package com.example.shoppinglist;

public class ShoppingItem {
    private String name;
    private int qty;
    private boolean done;

    public ShoppingItem() {}

    public ShoppingItem(String name, int qty, boolean done) {
        this.name = name;
        this.qty = qty;
        this.done = done;
    }

    public String getName() { return name; }
    public int getQty() { return qty; }
    public boolean isDone() { return done; }

    public void setName(String name) { this.name = name; }
    public void setQty(int qty) { this.qty = qty; }
    public void setDone(boolean done) { this.done = done; }
}
