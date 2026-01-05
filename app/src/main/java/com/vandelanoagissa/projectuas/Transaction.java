package com.vandelanoagissa.projectuas;

public class Transaction {
    public int id;
    public String type;
    public int amount;
    public boolean isSelected = false;

    public Transaction(int id, String type, int amount) {
        this.id = id;
        this.type = type;
        this.amount = amount;
    }
}
