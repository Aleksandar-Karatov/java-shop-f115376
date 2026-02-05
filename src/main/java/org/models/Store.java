package org.models;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Store {
    private String name;
    private double foodMarkupPercentage;
    private double nonFoodMarkupPercentage;
    private int daysBeforeExpirationForDiscount;
    private double discountPercentage;

    private List<Product> products;
    private List<Cashier> cashiers;
    private List<Receipt> receipts;
    private List<CashRegister> cashRegisters;
    private AtomicInteger receiptCounter;
    private double totalDeliveryCost = 0;

    public Store(String name, double foodMarkupPercentage, double nonFoodMarkupPercentage, int daysBeforeExpirationForDiscount, double discountPercentage) {
        this.name = name;
        this.foodMarkupPercentage = foodMarkupPercentage;
        this.nonFoodMarkupPercentage = nonFoodMarkupPercentage;
        this.daysBeforeExpirationForDiscount = daysBeforeExpirationForDiscount;
        this.discountPercentage = discountPercentage;
        this.products = new ArrayList<>();
        this.cashiers = new ArrayList<>();
        this.receipts = new ArrayList<>();
        this.cashRegisters = new ArrayList<>();
        this.receiptCounter = new AtomicInteger(1);
    }

    public String getName() {
        return name;
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void addProductWithCost(Product product) {
        products.add(product);
        totalDeliveryCost += product.getDeliveryPrice() * product.getQuantity();
    }

    public void addCashier(Cashier cashier) {
        cashiers.add(cashier);
    }

    public void addCashRegister(CashRegister cashRegister) {
        cashRegisters.add(cashRegister);
    }

    public List<Product> getProducts() {
        return products;
    }

    public List<Cashier> getCashiers() {
        return cashiers;
    }

    public List<CashRegister> getCashRegisters() {
        return cashRegisters;
    }

    public double calculateSellingPrice(Product product) {
        double markup = product.getCategory() == ProductCategory.FOOD ? foodMarkupPercentage : nonFoodMarkupPercentage;
        double price = product.getDeliveryPrice() * (1 + markup / 100);

        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDate.now(), product.getExpirationDate());
        if (daysUntilExpiration < daysBeforeExpirationForDiscount) {
            price = price * (1 - discountPercentage / 100);
        }
        return price;
    }

    public Receipt sellProducts(Cashier cashier, List<Product> productsToBuy, List<Integer> quantities, double customerMoney) throws InsufficientQuantityException, InsufficientFundsException, IOException {
        List<ReceiptItem> receiptItems = new ArrayList<>();
        double totalAmount = 0;

        for (int i = 0; i < productsToBuy.size(); i++) {
            Product product = productsToBuy.get(i);
            int quantity = quantities.get(i);

            if (product.getExpirationDate().isBefore(LocalDate.now())) {
                System.out.println("Product " + product.getName() + " has expired and cannot be sold.");
                continue;
            }

            if (product.getQuantity() < quantity) {
                throw new InsufficientQuantityException("Insufficient quantity for product: " + product.getName() + ". Available: " + product.getQuantity() + ", Requested: " + quantity);
            }
            
            double price = calculateSellingPrice(product);
            totalAmount += price * quantity;
        }

        if (customerMoney < totalAmount) {
            throw new InsufficientFundsException("Insufficient funds. Total: " + totalAmount + ", Provided: " + customerMoney);
        }

        for (int i = 0; i < productsToBuy.size(); i++) {
            Product product = productsToBuy.get(i);
            int quantity = quantities.get(i);
            
             if (product.getExpirationDate().isBefore(LocalDate.now())) {
                continue;
            }

            product.setQuantity(product.getQuantity() - quantity);
            double price = calculateSellingPrice(product);
            receiptItems.add(new ReceiptItem(product.getName(), price, quantity));
        }

        Receipt receipt = new Receipt(receiptCounter.getAndIncrement(), cashier, LocalDateTime.now(), receiptItems, totalAmount);
        receipts.add(receipt);
        saveReceiptToFile(receipt);
        return receipt;
    }

    private void saveReceiptToFile(Receipt receipt) throws IOException {
        String filename = "receipt_" + receipt.getId() + ".txt";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(receipt);
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter("receipt_text_" + receipt.getId() + ".txt"))) {
            writer.println(receipt.toString());
        }
    }

    public Receipt readReceiptFromFile(int receiptId) throws IOException, ClassNotFoundException {
        String filename = "receipt_" + receiptId + ".txt";
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Receipt) ois.readObject();
        }
    }

    public int getTotalReceiptsCount() {
        return receipts.size();
    }

    public double getTotalTurnover() {
        return receipts.stream().mapToDouble(Receipt::getTotalAmount).sum();
    }

    public double calculateTotalExpenses() {
        double salaries = cashiers.stream().mapToDouble(Cashier::getMonthlySalary).sum();
        return salaries + totalDeliveryCost;
    }

    public double calculateProfit() {
        return getTotalTurnover() - calculateTotalExpenses();
    }
}
