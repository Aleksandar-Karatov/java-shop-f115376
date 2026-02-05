package org.models;

public class CashRegister {
    private int id;
    private Cashier currentCashier;

    public CashRegister(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public Cashier getCurrentCashier() {
        return currentCashier;
    }

    public void setCurrentCashier(Cashier currentCashier) {
        this.currentCashier = currentCashier;
    }
}
