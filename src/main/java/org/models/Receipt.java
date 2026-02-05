package org.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Receipt implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private Cashier cashier;
    private LocalDateTime issueDate;
    private List<ReceiptItem> items;
    private double totalAmount;

    public Receipt(int id, Cashier cashier, LocalDateTime issueDate, List<ReceiptItem> items, double totalAmount) {
        this.id = id;
        this.cashier = cashier;
        this.issueDate = issueDate;
        this.items = items;
        this.totalAmount = totalAmount;
    }

    public int getId() {
        return id;
    }

    public Cashier getCashier() {
        return cashier;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public List<ReceiptItem> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Receipt ID: ").append(id).append("\n");
        sb.append("Cashier: ").append(cashier.getName()).append("\n");
        sb.append("Date: ").append(issueDate).append("\n");
        sb.append("Items:\n");
        for (ReceiptItem item : items) {
            sb.append(item).append("\n");
        }
        sb.append("Total Amount: ").append(totalAmount).append("\n");
        return sb.toString();
    }
}
