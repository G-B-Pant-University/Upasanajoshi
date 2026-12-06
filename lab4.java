import java.util.Scanner;
class Product{
    int id;
    String productName;
    double price;
    int stock;
    Product(int id, String productName, double price, int stock){
        this.id=id;
        this.productName=productName;
        this.price=price;
        this.stock=stock;
    }

    void display(){
        System.out.printf("%-10d %-15s Rs. %-10.2f %-10d%n",id, productName, price, stock);
    }
}

abstract class Customer{
    int customerID;
    String customerName;
    Customer(int id, String name){
        customerID=id;
        customerName=name;
    }
    
    String getCategory(){
        return "Customer";
    }
    abstract double discountRate();
}

class RegularCustomer extends Customer{
    RegularCustomer(int id,String name){
        super(id, name);
    }
    @Override 
    double discountRate(){
        return 0.05;
    }
    @Override 
    String getCategory(){
        return "Regular";
    }
}
class PremiumCustomer extends Customer{
    PremiumCustomer(int id,String name){
        super(id, name);
    }
    @Override 
    double discountRate(){
        return 0.15;
    }
    @Override 
    String getCategory(){
        return "Regular";
    }
}

class Cart{
    Product[] products=new Product[3];
    int[] quantities=new int[3];
    int count=0;

    void addProduct(Product p, int quantity){
        if(quantity<=0){
            System.out.println("invalid quantity");
            return;
        }
        if(quantity>p.stock){
            System.out.println("Insufficient stock");
            return;
        }
        for (int i = 0; i < count; i++) {

            if (products[i].id == p.id) {

                if (quantities[i] + quantity > p.stock) {
                    System.out.println("Insufficient stock!");
                    return;
                }

                quantities[i] += quantity;
                System.out.println("Quantity updated!");
                return;
            }
        }

        if (count >= 3) {
            System.out.println("Cart is full!");
            return;
        }

        products[count] = p;
        quantities[count] = quantity;
        count++;

        System.out.println("Product added successfully!");
        
    }
    void removeProduct(int productId){
                for (int i = 0; i < count; i++) {
                    if (products[i].id == productId){
                        for (int j = i; j < count - 1; j++) {
                            products[j] = products[j + 1];
                            quantities[j] = quantities[j + 1];
                }   
                count--;
                products[count] = null;
                quantities[count] = 0;

                System.out.println("Product removed successfully!");
                return;
            }
        }

        System.out.println("Product not found!");
    }

    double subtotal(){
    double total = 0;

    for (int i = 0; i < count; i++) {
        total += products[i].price * quantities[i];
    }

    return total;
    }

    void displayCart(){
                if (count == 0) {
            System.out.println("Cart is empty!");
            return;
        }

        System.out.println("========== CURRENT BILL ==========");
        System.out.printf("%-15s %-10s %-12s %-12s%n","Product", "Quantity", "Price", "Total");

        for (int i = 0; i < count; i++) {
            double total = products[i].price * quantities[i];
            System.out.printf("%-15s %-10d %-12.2f %-12.2f%n",products[i].productName,quantities[i],products[i].price,total);
        }

        System.out.println("Subtotal: Rs."+ subtotal());
    }
}


class Discount {

    double apply(double amount, double rate) {
        return amount * rate;
    }

    double apply(double amount, double rate, double couponRate) {
        double customerDiscount = amount * rate;
        double remaining = amount - customerDiscount;
        return remaining * couponRate;
    }
}


interface Receipt {
    void generateReceipt();
}


abstract class Payment implements Receipt {
    double amount;
    String status;

    Payment(double amount) {
        this.amount = amount;
        this.status = "Not processed";
    }

    abstract double calculateFee();

    abstract String paymentName();

    void processPayment() {
        status = "Successful";
    }

    @Override
    public void generateReceipt() {

        System.out.println("\n========== PAYMENT RECEIPT ==========");
        System.out.println("Payment Method: " + paymentName());
        System.out.printf("Amount: Rs. %.2f%n", amount);
        System.out.printf("Payment Fee: Rs. %.2f%n", calculateFee());
        System.out.println("Status: " + status);
    }
}

class UPIPayment extends Payment {

    UPIPayment(double amount) {
        super(amount);
    }

    @Override
    double calculateFee() {
        return 0;
    }

    @Override
    String paymentName() {
        return "UPI";
    }
}

class CardPayment extends Payment {

    CardPayment(double amount) {
        super(amount);
    }

    @Override
    double calculateFee() {
        return amount * 0.02;
    }

    @Override
    String paymentName() {
        return "Credit Card";
    }
}

class CashPayment extends Payment {

    CashPayment(double amount) {
        super(amount);
    }

    @Override
    double calculateFee() {
        return 50;
    }

    @Override
    String paymentName() {
        return "Cash on Delivery";
    }

    @Override
    void processPayment() {
        status = "Collection Pending";
    }
}


class Bill {

    int billId;
    Customer customer;
    Cart cart;

    boolean couponApplied = false;
    boolean finalized = false;

    Discount discount = new Discount();

    Bill(int billId, Customer customer) {

        this.billId = billId;
        this.customer = customer;
        this.cart = new Cart();
    }

    void applyCoupon() {

        if (couponApplied) {
            System.out.println("Coupon already applied!");
            return;
        }

        if (cart.count == 0) {
            System.out.println("Cart is empty!");
            return;
        }

        couponApplied = true;
        System.out.println("Promotional coupon applied!");
    }

    double customerDiscount() {
        return discount.apply( cart.subtotal(), customer.discountRate());
    }

    double couponDiscount() {

        if (!couponApplied) {
            return 0;
        }

        return discount.apply(cart.subtotal(), customer.discountRate(), 0.05);
    }

    double discountedAmount() {
        return cart.subtotal() - customerDiscount() - couponDiscount();
    }

    void previewBill() {

        if (cart.count == 0) {
            System.out.println("Cart is empty!");
            return;
        }

        cart.displayCart();

        System.out.println("\nCustomer: " + customer.customerName);
        System.out.println("Category: " + customer.getCategory());
        System.out.printf("Customer Discount: Rs. %.2f%n",customerDiscount());
        System.out.printf("Coupon Discount: Rs. %.2f%n",couponDiscount());
        System.out.printf("Discounted Amount: Rs. %.2f%n",discountedAmount());
    }

    boolean finalizeBill(Payment payment) {

        if (finalized) {
            System.out.println("Bill already finalized!");
            return false;
        }

        if (cart.count == 0) {
            System.out.println("Cannot checkout an empty bill!");
            return false;
        }

        for (int i = 0; i < cart.count; i++) {

            if (cart.quantities[i] <= 0 ||cart.quantities[i] > cart.products[i].stock) {
                System.out.println("Stock validation failed for "+ cart.products[i].productName);
                return false;
            }
        }

        payment.processPayment();

        for (int i = 0; i < cart.count; i++) {
            cart.products[i].stock -= cart.quantities[i];
        }

        finalized = true;

        System.out.println("\n========== FINAL INVOICE ==========");

        System.out.println("Bill ID: " + billId);
        System.out.println("Customer: " + customer.customerName+ " (" + customer.getCategory() + ")");
        System.out.println();

        for (int i = 0; i < cart.count; i++) {

            double total = cart.products[i].price * cart.quantities[i];
            System.out.printf("%s %d x %.2f = %.2f%n",cart.products[i].productName,cart.quantities[i],cart.products[i].price,total);
        }

        System.out.println("-----------------------------------");
        System.out.printf("Subtotal: Rs. %.2f%n", cart.subtotal());
        System.out.printf("Customer discount: Rs. %.2f%n", customerDiscount());
        System.out.printf("Coupon discount: Rs. %.2f%n", couponDiscount());
        System.out.printf("Discounted amount: Rs. %.2f%n", discountedAmount());
        System.out.printf("Payment fee: Rs. %.2f%n",payment.calculateFee());
        double finalAmount =discountedAmount() + payment.calculateFee();
        System.out.printf("Final payable: Rs. %.2f%n",finalAmount);

        payment.generateReceipt();

        System.out.println("\nRemaining stock:");

        for (int i = 0; i < cart.count; i++) {
            System.out.println(cart.products[i].productName + ": " + cart.products[i].stock);
        }
        System.out.println("\nBill closed successfully!");

        return true;
    }
}

public class lab4 {
    static Scanner sc = new Scanner(System.in);
    static Product[] catalogue = new Product[3];
    static int nextBillId = 1001;

    static void initializeProducts() {
        catalogue[0] = new Product(101, "Keyboard", 1200, 5);
        catalogue[1] = new Product(102, "Mouse", 600, 10);
        catalogue[2] = new Product(103, "Headphones", 2000, 4);
    }

    static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            }
            catch (NumberFormatException e) {
                System.out.println("Invalid input! Enter a valid number.");
            }
        }
    }

    static void displayProducts() {

        System.out.println("\n========== AVAILABLE PRODUCTS ==========");
        System.out.printf("%-10s %-15s %-15s %-10s%n","ID", "Product", "Price", "Stock");

        for (int i = 0; i < catalogue.length; i++) {
            catalogue[i].display();
        }
    }

    static Product findProduct(int id) {
        for (int i = 0; i < catalogue.length; i++) {
            if (catalogue[i].id == id) {
                return catalogue[i];
            }
        }
        return null;
    }

    static Customer createCustomer() {

        System.out.println("\n========== CUSTOMER DETAILS ==========");

        int id = readInt("Enter Customer ID: ");

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine().trim();

        while (name.isEmpty()) {
            System.out.print("Name cannot be empty. Enter name: ");
            name = sc.nextLine().trim();
        }

        System.out.println("\nCustomer Category:");
        System.out.println("1. Regular");
        System.out.println("2. Premium");

        int choice;

        while (true) {

            choice = readInt("Enter choice: ");
            if (choice == 1 || choice == 2) {
                break;
            }

            System.out.println("Invalid category! Choose 1 or 2.");
        }
        if (choice == 1) {
            return new RegularCustomer(id, name);
        }

        return new PremiumCustomer(id, name);
    }

    static void addProductToBill(Bill bill) {

        displayProducts();

        int id = readInt("\nEnter Product ID: ");

        Product p = findProduct(id);

        if (p == null) {
            System.out.println("Invalid Product ID!");
            return;
        }

        int qty = readInt("Enter quantity: ");

        bill.cart.addProduct(p, qty);
    }

    static void removeProductFromBill(Bill bill) {

        if (bill.cart.count == 0) {
            System.out.println("Cart is empty!");
            return;
        }

        bill.cart.displayCart();
        int id = readInt("\nEnter Product ID to remove: ");

        bill.cart.removeProduct(id);
    }

    static Payment selectPayment(double amount) {

        while (true) {
            System.out.println("\n========== PAYMENT MENU ==========");
            System.out.println("1. UPI");
            System.out.println("2. Credit Card");
            System.out.println("3. Cash on Delivery");
            System.out.println("4. Return to Bill Menu");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    return new UPIPayment(amount);
                case 2:
                    return new CardPayment(amount);
                case 3:
                    return new CashPayment(amount);
                case 4:
                    return null;
                default:
                    System.out.println("Invalid payment choice!");
            }
        }
    }

    static boolean checkout(Bill bill) {
        if (bill.cart.count == 0) {
            System.out.println("Cannot checkout an empty bill!");
            return false;
        }

        bill.previewBill();

        Payment payment = selectPayment(bill.discountedAmount());

        if (payment == null) {
            System.out.println("Returning to Bill Menu...");
            return false;
        }
        double finalAmount =bill.discountedAmount() + payment.calculateFee();

        System.out.printf("\nPayment fee: Rs. %.2f%n",payment.calculateFee());
        System.out.printf("Final payable amount: Rs. %.2f%n", finalAmount);
        System.out.print("\nConfirm checkout? (Y/N): ");

        String confirmation = sc.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Checkout cancelled. Stock unchanged.");
            return false;
        }
        return bill.finalizeBill(payment);
    }

    static void billMenu(Bill bill) {

        boolean active = true;

        while (active) {

            System.out.println("\n========== BILL MANAGEMENT MENU ==========");

            System.out.println("1. View Available Products");
            System.out.println("2. Add Product to Bill");
            System.out.println("3. Remove Product from Bill");
            System.out.println("4. View Current Bill");
            System.out.println("5. Apply Promotional Coupon");
            System.out.println("6. Checkout and Make Payment");
            System.out.println("7. Cancel Bill");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    displayProducts();
                    break;
                case 2:
                    addProductToBill(bill);
                    break;
                case 3:
                    removeProductFromBill(bill);
                    break;
                case 4:
                    bill.previewBill();
                    break;
                case 5:
                    bill.applyCoupon();
                    break;
                case 6:
                    if (checkout(bill)) {
                        active = false;
                    }
                    break;
                case 7:
                    System.out.println("Bill cancelled. Inventory unchanged.");
                    active = false;
                    break;
                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }

    public static void main(String[] args) {

        initializeProducts();

        boolean running = true;

        System.out.println("\n====================================");
        System.out.println("RETAIL BILLING SYSTEM");
        System.out.println("====================================");

        while (running) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Create New Bill");
            System.out.println("2. Exit");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    Customer customer = createCustomer();
                    Bill bill = new Bill(nextBillId, customer);
                    nextBillId++;
                    System.out.println("\nBill created successfully!");
                    System.out.println("Bill ID: " + bill.billId);

                    billMenu(bill);
                    break;
                case 2:
                    System.out.println("Thank you for using Retail Billing System!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
        sc.close();
    }
}
