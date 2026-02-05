package org.engine;

import org.models.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Engine {
    private List<Store> shops;
    private Scanner scanner;

    public Engine() {
        this.shops = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Create Shop");
            System.out.println("2. Select Shop");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createShop();
                    break;
                case "2":
                    selectShop();
                    break;
                case "3":
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void createShop() {
        System.out.print("Enter shop name: ");
        String name = scanner.nextLine();
        System.out.print("Enter food markup percentage: ");
        double foodMarkup = Double.parseDouble(scanner.nextLine());
        System.out.print("Enter non-food markup percentage: ");
        double nonFoodMarkup = Double.parseDouble(scanner.nextLine());
        System.out.print("Enter days before expiration for discount: ");
        int days = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter discount percentage: ");
        double discount = Double.parseDouble(scanner.nextLine());

        Store store = new Store(name, foodMarkup, nonFoodMarkup, days, discount);
        shops.add(store);
        System.out.println("Shop created successfully.");
    }

    private void selectShop() {
        if (shops.isEmpty()) {
            System.out.println("No shops available.");
            return;
        }

        System.out.println("Available shops:");
        for (int i = 0; i < shops.size(); i++) {
            System.out.println((i + 1) + ". " + shops.get(i).getName());
        }
        System.out.print("Select shop number: ");
        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;
            if (index >= 0 && index < shops.size()) {
                shopMenu(shops.get(index));
            } else {
                System.out.println("Invalid selection.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void shopMenu(Store store) {
        while (true) {
            System.out.println("\n--- Shop Menu: " + store.getName() + " ---");
            System.out.println("1. Add Cash Register");
            System.out.println("2. Add Cashier");
            System.out.println("3. Assign Cashier to Register");
            System.out.println("4. Add Products");
            System.out.println("5. Sell Products");
            System.out.println("6. Stats");
            System.out.println("7. Back to Main Menu");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addCashRegister(store);
                    break;
                case "2":
                    addCashier(store);
                    break;
                case "3":
                    assignCashier(store);
                    break;
                case "4":
                    addProducts(store);
                    break;
                case "5":
                    sellProducts(store);
                    break;
                case "6":
                    showStats(store);
                    break;
                case "7":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void addCashRegister(Store store) {
        System.out.print("Enter cash register ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            store.addCashRegister(new CashRegister(id));
            System.out.println("Cash register added.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void addCashier(Store store) {
        try {
            System.out.print("Enter cashier ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter cashier name: ");
            String name = scanner.nextLine();
            System.out.print("Enter monthly salary: ");
            double salary = Double.parseDouble(scanner.nextLine());
            store.addCashier(new Cashier(id, name, salary));
            System.out.println("Cashier added.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void assignCashier(Store store) {
        List<Cashier> cashiers = store.getCashiers();
        List<CashRegister> registers = store.getCashRegisters();

        if (cashiers.isEmpty() || registers.isEmpty()) {
            System.out.println("Need both cashiers and registers.");
            return;
        }

        System.out.println("Cashiers:");
        for (int i = 0; i < cashiers.size(); i++) {
            System.out.println((i + 1) + ". " + cashiers.get(i).getName());
        }
        System.out.print("Select cashier: ");
        try {
            int cIndex = Integer.parseInt(scanner.nextLine()) - 1;

            System.out.println("Registers:");
            for (int i = 0; i < registers.size(); i++) {
                System.out.println((i + 1) + ". ID " + registers.get(i).getId());
            }
            System.out.print("Select register: ");
            int rIndex = Integer.parseInt(scanner.nextLine()) - 1;

            if (cIndex >= 0 && cIndex < cashiers.size() && rIndex >= 0 && rIndex < registers.size()) {
                registers.get(rIndex).setCurrentCashier(cashiers.get(cIndex));
                System.out.println("Cashier assigned.");
            } else {
                System.out.println("Invalid selection.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void addProducts(Store store) {
        try {
            System.out.print("Enter product ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter name: ");
            String name = scanner.nextLine();
            System.out.print("Enter delivery price: ");
            double price = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter category (1 for FOOD, 2 for NON_FOOD): ");
            int cat = Integer.parseInt(scanner.nextLine());
            ProductCategory category = (cat == 1) ? ProductCategory.FOOD : ProductCategory.NON_FOOD;
            System.out.print("Enter days until expiration: ");
            int days = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine());

            Product product = new Product(id, name, price, category, LocalDate.now().plusDays(days), quantity);
            store.addProductWithCost(product);
            System.out.println("Product added.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void sellProducts(Store store) {
        List<CashRegister> registers = store.getCashRegisters();
        if (registers.isEmpty()) {
            System.out.println("No cash registers available.");
            return;
        }

        System.out.println("Select Cash Register:");
        for (int i = 0; i < registers.size(); i++) {
            System.out.println((i + 1) + ". ID " + registers.get(i).getId() + 
                (registers.get(i).getCurrentCashier() != null ? " (Cashier: " + registers.get(i).getCurrentCashier().getName() + ")" : " (No Cashier)"));
        }
        
        try {
            int rIndex = Integer.parseInt(scanner.nextLine()) - 1;
            
            if (rIndex < 0 || rIndex >= registers.size()) {
                 System.out.println("Invalid register.");
                 return;
            }
            
            CashRegister register = registers.get(rIndex);
            if (register.getCurrentCashier() == null) {
                System.out.println("No cashier assigned to this register.");
                return;
            }

            List<Product> productsToBuy = new ArrayList<>();
            List<Integer> quantities = new ArrayList<>();

            while (true) {
                System.out.println("Available Products:");
                List<Product> products = store.getProducts();
                for (int i = 0; i < products.size(); i++) {
                    System.out.println((i + 1) + ". " + products.get(i).getName() + " (Qty: " + products.get(i).getQuantity() + ")");
                }
                System.out.println("0. Done selecting");
                System.out.print("Select product: ");
                int pIndex = Integer.parseInt(scanner.nextLine()) - 1;

                if (pIndex == -1) break;

                if (pIndex >= 0 && pIndex < products.size()) {
                    System.out.print("Enter quantity: ");
                    int qty = Integer.parseInt(scanner.nextLine());
                    productsToBuy.add(products.get(pIndex));
                    quantities.add(qty);
                } else {
                    System.out.println("Invalid product.");
                }
            }

            if (productsToBuy.isEmpty()) return;

            System.out.print("Enter customer money: ");
            double money = Double.parseDouble(scanner.nextLine());

            try {
                Receipt receipt = store.sellProducts(register.getCurrentCashier(), productsToBuy, quantities, money);
                System.out.println("Sale successful!");
                System.out.println(receipt);
            } catch (Exception e) {
                System.out.println("Sale failed: " + e.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void showStats(Store store) {
        System.out.println("\n--- Store Stats ---");
        System.out.println("Total Receipts: " + store.getTotalReceiptsCount());
        System.out.println("Total Turnover (Revenue): " + store.getTotalTurnover());
        System.out.println("Total Expenses (Salaries + Delivery Costs): " + store.calculateTotalExpenses());
        System.out.println("Profit: " + store.calculateProfit());
    }
}
