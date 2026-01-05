package com.vandelanoagissa.projectuas;

public class Transaction {
    public int id;
    public String type;
    public int amount;
    public String date;
    public boolean isSelected = false;

    public Transaction(int id, String type, int amount, String date) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.date = date;
    }
}
