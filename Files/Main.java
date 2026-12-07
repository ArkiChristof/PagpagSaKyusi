package com.pagpagsakyusi;

import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import com.pagpagsakyusi.model.Account;
import com.pagpagsakyusi.model.AdminAccount;
import com.pagpagsakyusi.model.Cart;
import com.pagpagsakyusi.model.CustomerAccount;
import com.pagpagsakyusi.model.CustomerServiceRequest;
import com.pagpagsakyusi.model.DessertItem;
import com.pagpagsakyusi.model.DineInOrder;
import com.pagpagsakyusi.model.DrinkItem;
import com.pagpagsakyusi.model.Feedback;
import com.pagpagsakyusi.model.FoodItem;
import com.pagpagsakyusi.model.MenuItem;
import com.pagpagsakyusi.model.Order;
import com.pagpagsakyusi.model.PreOrder;
import com.pagpagsakyusi.model.Reservation;
import com.pagpagsakyusi.model.StaffAccount;
import com.pagpagsakyusi.model.TakeOutOrder;

import com.pagpagsakyusi.logic.AccountLogic;
import com.pagpagsakyusi.logic.InventoryLogic;
import com.pagpagsakyusi.logic.MenuArrayLogic;
import com.pagpagsakyusi.logic.PreOrderMinHeap;
import com.pagpagsakyusi.logic.RewardLogic;
import com.pagpagsakyusi.logic.SearchSortLogic;
import com.pagpagsakyusi.logic.WaitingListLogic;

// PAGPAGSAKYUSI - Restaurant Ordering and Management System
// Beginner-friendly Java console application based on the supplied Programiz code style.
public class Main {
    private Scanner input;
    private AccountLogic accountLogic;
    private MenuArrayLogic menuLogic;
    private WaitingListLogic waitingListLogic;
    private PreOrderMinHeap preOrderHeap;
    private SearchSortLogic searchSortLogic;
    private InventoryLogic inventoryLogic;
    private RewardLogic rewardLogic;

    private ArrayList<Order> orderList;
    private ArrayList<Reservation> reservationList;
    private ArrayList<Feedback> feedbackList;
    private ArrayList<CustomerServiceRequest> serviceRequestList;
    private ArrayList<String> staffTaskList;

    private int orderCounter;
    private int reservationCounter;
    private int productCounter;

    public Main() {
        input = new Scanner(System.in);
        accountLogic = new AccountLogic();
        menuLogic = new MenuArrayLogic();
        waitingListLogic = new WaitingListLogic();
        preOrderHeap = new PreOrderMinHeap();
        searchSortLogic = new SearchSortLogic();
        inventoryLogic = new InventoryLogic();
        rewardLogic = new RewardLogic();

        orderList = new ArrayList<Order>();
        reservationList = new ArrayList<Reservation>();
        feedbackList = new ArrayList<Feedback>();
        serviceRequestList = new ArrayList<CustomerServiceRequest>();
        staffTaskList = new ArrayList<String>();

        orderCounter = 1000;
        reservationCounter = 2000;
        productCounter = 100;

        loadSampleProducts();
        loadSampleStaffTasks();
    }

    public static void main(String[] args) {
        Main application = new Main();
        application.run();
    }

    public void run() {
        while (true) {
            System.out.println("+----------------------------------------------+");
            System.out.println("|             PAGPAG SA KYUSI                  |");
            System.out.println("|     Restaurant Ordering and Management       |");
            System.out.println("+----------------------------------------------+");
            System.out.println("1 - Register Customer Account");
            System.out.println("2 - Login");
            System.out.println("0 - Exit");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    registerCustomer();
                    break;
                case 2:
                    login();
                    break;
                case 0:
                    System.out.println("Thank you for visiting PagpagSaKyusi!");
                    input.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please select 0, 1, or 2.");
            }
        }
    }

    //  METHOD DECLARATION, PARAMETERS, RETURN TYPE, METHOD BODY
    private void registerCustomer() {
        System.out.println("========== CUSTOMER REGISTRATION ==========");

        String username;
        while (true) {
            System.out.print("Create Username: ");
            username = input.nextLine().trim();
            if (!username.matches("[A-Za-z0-9]{3,20}")) {
                System.out.println("Use 3-20 letters or numbers only.");
            } else if (accountLogic.usernameExists(username)) {
                System.out.println("That username is already registered or reserved. Choose another.");
            } else {
                break;
            }
        }

        String password;
        while (true) {
            System.out.print("Create Password (at least 4 characters): ");
            password = input.nextLine();
            if (password.length() >= 4) {
                break;
            }
            System.out.println("Password must contain at least 4 characters.");
        }

        System.out.print("Phone Number: ");
        String phoneNumber = input.nextLine().trim();
        int age = readInt("Age: ");
        System.out.print("Birthday (MM/DD/YYYY): ");
        String birthday = input.nextLine().trim();
        System.out.print("City: ");
        String city = input.nextLine().trim();

        //  OBJECT CREATION AND PARAMETERIZED CONSTRUCTOR
        CustomerAccount newCustomer = new CustomerAccount(
                username, password, phoneNumber, age, birthday, city);

        if (accountLogic.registerCustomer(newCustomer)) {
            System.out.println("Customer account created successfully!");
            System.out.println("You may now log in using your saved username and password.");
        } else {
            System.out.println("Registration failed. Please try again.");
        }
    }

    private void login() {
        System.out.println("================ LOGIN ================");
        System.out.print("Username: ");
        String username = input.nextLine().trim();
        System.out.print("Password: ");
        String password = input.nextLine();

        // Login compares the entered values with the saved fields of each Account object.
        Account activeAccount = accountLogic.login(username, password);
        if (activeAccount == null) {
            System.out.println("Invalid username or password, or account is inactive.");
            return;
        }

        System.out.println("Login successful!");

        //  RUNTIME POLYMORPHISM AND DYNAMIC METHOD DISPATCH
        // The overridden dashboard method is selected using the actual object type.
        activeAccount.displayDashboard();

        //  INSTANCEOF AND DOWNCASTING
        if (activeAccount instanceof CustomerAccount) {
            CustomerAccount customer = (CustomerAccount) activeAccount;
            customerMenu(customer);
        } else if (activeAccount instanceof StaffAccount) {
            StaffAccount staff = (StaffAccount) activeAccount;
            staffMenu(staff);
        } else if (activeAccount instanceof AdminAccount) {
            AdminAccount admin = (AdminAccount) activeAccount;
            adminMenu(admin);
        }
    }

    private void customerMenu(CustomerAccount customer) {
        Cart customerCart = new Cart();
        while (true) {
            System.out.println("========== CUSTOMER DASHBOARD ==========");
            System.out.println("Welcome, " + customer.getSavedUsername());
            System.out.println("1 - Food, Dessert and Drink Menu");
            System.out.println("2 - Add Product to Shopping Cart");
            System.out.println("3 - View Cart and Checkout");
            System.out.println("4 - Schedule Pre-Order");
            System.out.println("5 - Table Reservation");
            System.out.println("6 - My Orders");
            System.out.println("7 - Customer Reward Points");
            System.out.println("8 - Join Smart Waiting List");
            System.out.println("9 - Custom Meal Builder");
            System.out.println("10 - Submit Feedback");
            System.out.println("11 - Customer Service");
            System.out.println("12 - Account Management");
            System.out.println("0 - Logout");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    customerViewMenu();
                    break;
                case 2:
                    addProductToCart(customerCart);
                    break;
                case 3:
                    customerCart.displayCart();
                    if (!customerCart.isEmpty()) {
                        System.out.println("1 - Checkout Now");
                        System.out.println("0 - Return");
                        if (readInt("Enter choice: ") == 1) {
                            checkout(customer, customerCart, false);
                        }
                    }
                    break;
                case 4:
                    customerCart.displayCart();
                    if (!customerCart.isEmpty()) {
                        checkout(customer, customerCart, true);
                    } else {
                        System.out.println("Add products to your cart before scheduling a pre-order.");
                    }
                    break;
                case 5:
                    makeReservation(customer);
                    break;
                case 6:
                    displayCustomerOrders(customer.getSavedUsername());
                    break;
                case 7:
                    System.out.println("Your reward points: " + customer.getRewardPoints());
                    System.out.println("Points are added after an order is marked Completed.");
                    break;
                case 8:
                    waitingListLogic.addCustomer(customer.getSavedUsername());
                    System.out.println("You have been added to the waiting list.");
                    break;
                case 9:
                    buildCustomMeal(customerCart);
                    break;
                case 10:
                    submitFeedback(customer);
                    break;
                case 11:
                    createServiceRequest(customer);
                    break;
                case 12:
                    manageCustomerAccount(customer);
                    break;
                case 0:
                    System.out.println("Customer logged out.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void customerViewMenu() {
        System.out.println("================ FOOD MENU ================");
        menuLogic.displayProducts();
        System.out.println("Menu Tools:");
        System.out.println("1 - Sort by Price");
        System.out.println("2 - Sort by Name");
        System.out.println("3 - Search Product by Name");
        System.out.println("4 - Search Product by Name and Category");
        System.out.println("0 - Return");
        int choice = readInt("Enter choice: ");
        ArrayList<MenuItem> sortedProducts;
        if (choice == 1) {
            sortedProducts = searchSortLogic.sortProductsByPrice(menuLogic.getProductList());
            for (MenuItem item : sortedProducts) item.displayProduct();
        } else if (choice == 2) {
            sortedProducts = searchSortLogic.sortProductsByName(menuLogic.getProductList());
            for (MenuItem item : sortedProducts) item.displayProduct();
        } else if (choice == 3) {
            System.out.print("Enter exact product name: ");
            String productName = input.nextLine().trim();
            MenuItem foundProduct = searchSortLogic.searchProduct(menuLogic.getProductList(), productName);
            if (foundProduct == null) System.out.println("Product not found.");
            else foundProduct.displayProduct();
        } else if (choice == 4) {
            System.out.print("Enter product name: ");
            String productName = input.nextLine().trim();
            System.out.print("Enter category (FOOD, DESSERT, DRINK): ");
            String category = input.nextLine().trim();
            MenuItem foundProduct = searchSortLogic.searchProduct(
                    menuLogic.getProductList(), productName, category);
            if (foundProduct == null) System.out.println("Product not found in that category.");
            else foundProduct.displayProduct();
        }
    }

    private void addProductToCart(Cart customerCart) {
        menuLogic.displayProducts();
        System.out.print("Enter Product ID: ");
        String productId = input.nextLine().trim();
        MenuItem selectedProduct = menuLogic.getProduct(productId);
        if (selectedProduct == null) {
            System.out.println("Product not found.");
            return;
        }
        if (selectedProduct.getStockCount() <= 0) {
            System.out.println("This product is currently out of stock.");
            return;
        }
        int quantity = readInt("Quantity: ");
        if (quantity <= 0 || quantity > selectedProduct.getStockCount()) {
            System.out.println("Invalid quantity or insufficient stock.");
            return;
        }
        int alreadyInCart = countCartItem(customerCart, productId);
        if (alreadyInCart + quantity > selectedProduct.getStockCount()) {
            System.out.println("Your cart already contains this product. The requested quantity is too high.");
            return;
        }
        for (int i = 0; i < quantity; i++) {
            customerCart.addItem(selectedProduct);
        }
        System.out.println("Product added to your shopping cart.");
    }

    private int countCartItem(Cart customerCart, String productId) {
        int count = 0;
        ArrayList<MenuItem> items = customerCart.getItems();
        for (MenuItem item : items) {
            if (item.getProductId().equalsIgnoreCase(productId)) {
                count++;
            }
        }
        return count;
    }

    private void checkout(CustomerAccount customer, Cart customerCart, boolean scheduled) {
        ArrayList<MenuItem> cartItems = customerCart.getItems();
        if (cartItems.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        if (!hasEnoughStock(cartItems)) {
            System.out.println("Some products no longer have enough stock. Please review your cart.");
            return;
        }

        Order newOrder;
        String orderId = createOrderId();

        if (scheduled) {
            System.out.println("Use this date and time format: yyyy-MM-dd HH:mm");
            System.out.println("Example: 2026-12-20 14:30");
            System.out.print("Scheduled Pickup Date and Time: ");
            String scheduledTime = input.nextLine().trim();
            if (!isValidSchedule(scheduledTime)) {
                System.out.println("Invalid date or time format. Pre-order was not created.");
                return;
            }

            //  UPCASTING - PreOrder object stored in an Order reference.
            newOrder = new PreOrder(orderId, customer.getSavedUsername(), cartItems, scheduledTime);
            preOrderHeap.insert((PreOrder) newOrder);
        } else {
            System.out.println("1 - Dine-In");
            System.out.println("2 - Take-Out");
            int orderChoice = readInt("Choose order type: ");
            if (orderChoice == 1) {
                System.out.print("Table Number (or enter Walk-in): ");
                String tableNumber = input.nextLine().trim();
                //  UPCASTING - DineInOrder object stored in an Order reference.
                newOrder = new DineInOrder(orderId, customer.getSavedUsername(), cartItems, tableNumber);
            } else if (orderChoice == 2) {
                //  UPCASTING - TakeOutOrder object stored in an Order reference.
                newOrder = new TakeOutOrder(orderId, customer.getSavedUsername(), cartItems);
            } else {
                System.out.println("Invalid order type. Checkout cancelled.");
                return;
            }
        }

        reduceCartStock(cartItems);
        orderList.add(newOrder);

        //  RUNTIME POLYMORPHISM / DYNAMIC METHOD DISPATCH
        // The correct processOrder() implementation runs for the actual order object.
        newOrder.processOrder();
        System.out.println("Order created successfully. Your Order ID is " + orderId);
        System.out.printf("Order Total: PHP %.2f%n", newOrder.calculateTotal());
        customerCart.clearCart();
    }

    private boolean hasEnoughStock(ArrayList<MenuItem> items) {
        for (int i = 0; i < items.size(); i++) {
            MenuItem currentItem = items.get(i);
            boolean checkedBefore = false;
            for (int previous = 0; previous < i; previous++) {
                if (items.get(previous).getProductId().equalsIgnoreCase(currentItem.getProductId())) {
                    checkedBefore = true;
                    break;
                }
            }
            if (!checkedBefore) {
                int requestedQuantity = 0;
                for (MenuItem item : items) {
                    if (item.getProductId().equalsIgnoreCase(currentItem.getProductId())) {
                        requestedQuantity++;
                    }
                }
                if (currentItem.getStockCount() < requestedQuantity) {
                    return false;
                }
            }
        }
        return true;
    }

    private void reduceCartStock(ArrayList<MenuItem> items) {
        for (int i = 0; i < items.size(); i++) {
            MenuItem currentItem = items.get(i);
            boolean reducedBefore = false;
            for (int previous = 0; previous < i; previous++) {
                if (items.get(previous).getProductId().equalsIgnoreCase(currentItem.getProductId())) {
                    reducedBefore = true;
                    break;
                }
            }
            if (!reducedBefore) {
                int requestedQuantity = 0;
                for (MenuItem item : items) {
                    if (item.getProductId().equalsIgnoreCase(currentItem.getProductId())) {
                        requestedQuantity++;
                    }
                }
                inventoryLogic.reduceStock(currentItem, requestedQuantity);
            }
        }
    }

    private boolean isValidSchedule(String scheduledTime) {
        try {
            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime.parse(scheduledTime, format);
            return true;
        } catch (DateTimeParseException exception) {
            return false;
        }
    }

    private void makeReservation(CustomerAccount customer) {
        System.out.println("========== TABLE RESERVATION ==========");
        System.out.print("Reservation Date (MM/DD/YYYY): ");
        String date = input.nextLine().trim();
        System.out.print("Reservation Time: ");
        String time = input.nextLine().trim();
        int guests = readInt("Number of Guests: ");
        if (guests <= 0) {
            System.out.println("Guest count must be at least one.");
            return;
        }
        reservationCounter++;
        Reservation reservation = new Reservation("RES" + reservationCounter,
                customer.getSavedUsername(), date, time, guests);
        reservationList.add(reservation);
        System.out.println("Reservation request submitted. Reference: RES" + reservationCounter);
    }

    private void displayCustomerOrders(String username) {
        boolean found = false;
        for (Order order : orderList) {
            if (order.getCustomerUsername().equalsIgnoreCase(username)) {
                order.displayOrder();
                System.out.println("----------------------------------");
                found = true;
            }
        }
        if (!found) {
            System.out.println("You do not have any orders yet.");
            return;
        }
        System.out.println("1 - Search My Order by Order ID");
        System.out.println("0 - Return");
        if (readInt("Enter choice: ") == 1) {
            System.out.print("Order ID: ");
            String orderId = input.nextLine().trim();
            // DSA CHECKLIST: ORDER SEARCHING
            Order selectedOrder = searchSortLogic.searchOrder(orderList, orderId);
            if (selectedOrder != null && selectedOrder.getCustomerUsername().equalsIgnoreCase(username)) {
                selectedOrder.displayOrder();
            } else {
                System.out.println("Your order was not found.");
            }
        }
    }

    private void buildCustomMeal(Cart customerCart) {
        System.out.println("========== CUSTOM MEAL BUILDER ==========");
        System.out.println("Choose a main meal, side, dessert, or drink and add them to one cart.");
        menuLogic.displayProducts();
        System.out.println("Enter a Product ID to add, or type DONE to finish.");
        while (true) {
            System.out.print("Product ID: ");
            String productId = input.nextLine().trim();
            if (productId.equalsIgnoreCase("DONE")) {
                break;
            }
            MenuItem selectedProduct = menuLogic.getProduct(productId);
            if (selectedProduct == null || selectedProduct.getStockCount() <= countCartItem(customerCart, productId)) {
                System.out.println("Product not found or no additional stock available.");
            } else {
                customerCart.addItem(selectedProduct);
                System.out.println(selectedProduct.getItemName() + " added to your custom meal.");
            }
        }
        customerCart.displayCart();
    }

    private void submitFeedback(CustomerAccount customer) {
        int rating = readInt("Rate your experience (1-5): ");
        if (rating < 1 || rating > 5) {
            System.out.println("Rating must be from 1 to 5.");
            return;
        }
        System.out.print("Comment: ");
        String comment = input.nextLine().trim();
        feedbackList.add(new Feedback(customer.getSavedUsername(), rating, comment));
        System.out.println("Thank you for your feedback!");
    }

    private void createServiceRequest(CustomerAccount customer) {
        System.out.print("Describe your concern or request: ");
        String message = input.nextLine().trim();
        if (message.isEmpty()) {
            System.out.println("Request cannot be empty.");
            return;
        }
        serviceRequestList.add(new CustomerServiceRequest(customer.getSavedUsername(), message));
        System.out.println("Your customer service request has been submitted.");
    }

    private void manageCustomerAccount(CustomerAccount customer) {
        while (true) {
            System.out.println("========== ACCOUNT MANAGEMENT ==========");
            System.out.println("1 - View My Profile");
            System.out.println("2 - Update Phone Number");
            System.out.println("3 - Update City");
            System.out.println("4 - Update Birthday");
            System.out.println("5 - Change Password");
            System.out.println("0 - Return");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    customer.displayProfile();
                    System.out.println("Reward Points: " + customer.getRewardPoints());
                    break;
                case 2:
                    System.out.print("New Phone Number: ");
                    customer.setPhoneNumber(input.nextLine().trim());
                    System.out.println("Phone number updated.");
                    break;
                case 3:
                    System.out.print("New City: ");
                    customer.setCity(input.nextLine().trim());
                    System.out.println("City updated.");
                    break;
                case 4:
                    System.out.print("New Birthday (MM/DD/YYYY): ");
                    customer.setBirthday(input.nextLine().trim());
                    System.out.println("Birthday updated.");
                    break;
                case 5:
                    System.out.print("Current Password: ");
                    String currentPassword = input.nextLine();
                    if (!customer.verifyPassword(currentPassword)) {
                        System.out.println("Current password does not match.");
                    } else {
                        System.out.print("New Password: ");
                        String newPassword = input.nextLine();
                        if (newPassword.length() >= 4) {
                            customer.setPassword(newPassword);
                            System.out.println("Password changed.");
                        } else {
                            System.out.println("Password must contain at least 4 characters.");
                        }
                    }
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void staffMenu(StaffAccount staff) {
        while (true) {
            System.out.println("========== STAFF DASHBOARD ==========");
            System.out.println("Staff: " + staff.getSavedUsername());
            System.out.println("Private customer and staff profiles are restricted to the administrator.");
            System.out.println("1 - View Products");
            System.out.println("2 - Add Products");
            System.out.println("3 - Remove Products");
            System.out.println("4 - View Incoming Orders");
            System.out.println("5 - Process Orders / Update Status");
            System.out.println("6 - View Scheduled Pre-Orders");
            System.out.println("7 - Manage Reservations");
            System.out.println("8 - Manage Waiting List");
            System.out.println("9 - View Customer Feedback");
            System.out.println("10 - Customer Service Requests");
            System.out.println("11 - Staff Task Management");
            System.out.println("12 - Inventory Management");
            System.out.println("0 - Logout");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    menuLogic.displayProducts();
                    break;
                case 2:
                    addNewProduct();
                    break;
                case 3:
                    removeProduct();
                    break;
                case 4:
                    viewIncomingOrders();
                    break;
                case 5:
                    processOrderStatus();
                    break;
                case 6:
                    preOrderHeap.displayScheduledOrders();
                    break;
                case 7:
                    manageReservations();
                    break;
                case 8:
                    manageWaitingList();
                    break;
                case 9:
                    viewFeedback();
                    break;
                case 10:
                    manageServiceRequests();
                    break;
                case 11:
                    manageStaffTasks();
                    break;
                case 12:
                    manageInventory();
                    break;
                case 0:
                    System.out.println("Staff logged out.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void addNewProduct() {
        System.out.println("1 - Food");
        System.out.println("2 - Dessert");
        System.out.println("3 - Drink");
        int category = readInt("Choose product category: ");
        if (category < 1 || category > 3) {
            System.out.println("Invalid category.");
            return;
        }
        System.out.print("Product Name: ");
        String name = input.nextLine().trim();
        double price = readDouble("Price: ");
        int stock = readInt("Initial Stock: ");
        if (name.isEmpty() || price < 0 || stock < 0) {
            System.out.println("Invalid product information.");
            return;
        }
        productCounter++;
        String productId = "P" + productCounter;
        MenuItem newProduct;
        if (category == 1) {
            newProduct = new FoodItem(productId, name, price, stock);
        } else if (category == 2) {
            newProduct = new DessertItem(productId, name, price, stock);
        } else {
            newProduct = new DrinkItem(productId, name, price, stock);
        }
        menuLogic.addProduct(newProduct);
        System.out.println("Product added. Product ID: " + productId);
    }

    private void removeProduct() {
        menuLogic.displayProducts();
        System.out.print("Enter Product ID to remove: ");
        String productId = input.nextLine().trim();
        if (menuLogic.removeProduct(productId)) {
            System.out.println("Product removed successfully.");
        } else {
            System.out.println("Product ID not found.");
        }
    }

    private void viewIncomingOrders() {
        if (orderList.isEmpty()) {
            System.out.println("No incoming orders.");
            return;
        }
        System.out.println("1 - Display in Order ID order");
        System.out.println("2 - Display original order");
        int choice = readInt("Enter choice: ");
        ArrayList<Order> ordersToDisplay;
        if (choice == 1) {
            ordersToDisplay = searchSortLogic.sortOrdersById(orderList);
        } else {
            ordersToDisplay = new ArrayList<Order>(orderList);
        }
        for (Order order : ordersToDisplay) {
            order.displayOrder();
            System.out.println("----------------------------------");
        }
    }

    private void processOrderStatus() {
        if (orderList.isEmpty()) {
            System.out.println("No orders to process.");
            return;
        }
        System.out.print("Enter Order ID: ");
        String orderId = input.nextLine().trim();
        Order selectedOrder = searchSortLogic.searchOrder(orderList, orderId);
        if (selectedOrder == null) {
            System.out.println("Order not found.");
            return;
        }

        //  INSTANCEOF AND DOWNCASTING
        if (selectedOrder instanceof PreOrder) {
            PreOrder scheduledOrder = (PreOrder) selectedOrder;
            System.out.println("Scheduled pickup: " + scheduledOrder.getScheduledTime());
        }

        selectedOrder.processOrder();
        System.out.println("1 - Pending");
        System.out.println("2 - Preparing");
        System.out.println("3 - Ready");
        System.out.println("4 - Completed");
        System.out.println("5 - Cancelled");
        int choice = readInt("New Order Status: ");
        String newStatus;
        switch (choice) {
            case 1: newStatus = "Pending"; break;
            case 2: newStatus = "Preparing"; break;
            case 3: newStatus = "Ready"; break;
            case 4: newStatus = "Completed"; break;
            case 5: newStatus = "Cancelled"; break;
            default:
                System.out.println("Invalid status.");
                return;
        }
        selectedOrder.updateStatus(newStatus);
        System.out.println("Order status updated to " + newStatus + ".");

        if (selectedOrder instanceof PreOrder && !newStatus.equals("Pending")) {
            preOrderHeap.removeByOrderId(selectedOrder.getOrderId());
        }

        if (newStatus.equals("Completed") && !selectedOrder.isRewardGranted()) {
            Account targetAccount = accountLogic.searchAccount(selectedOrder.getCustomerUsername());
            //  INSTANCEOF AND DOWNCASTING
            if (targetAccount instanceof CustomerAccount) {
                CustomerAccount customer = (CustomerAccount) targetAccount;
                int earnedPoints = rewardLogic.calculatePoints(selectedOrder.calculateTotal());
                customer.addRewardPoints(earnedPoints);
                selectedOrder.setRewardGranted(true);
                System.out.println("Customer earned " + earnedPoints + " reward points.");
            }
        }
    }

    private void manageReservations() {
        if (reservationList.isEmpty()) {
            System.out.println("No reservation requests.");
            return;
        }
        for (int i = 0; i < reservationList.size(); i++) {
            System.out.print((i + 1) + ". ");
            reservationList.get(i).displayReservation();
        }
        int selected = readInt("Select reservation number to update (0 to return): ");
        if (selected == 0) {
            return;
        }
        if (selected < 1 || selected > reservationList.size()) {
            System.out.println("Invalid reservation number.");
            return;
        }
        System.out.println("1 - Approved");
        System.out.println("2 - Rejected");
        int statusChoice = readInt("Enter choice: ");
        if (statusChoice == 1) {
            reservationList.get(selected - 1).setReservationStatus("Approved");
        } else if (statusChoice == 2) {
            reservationList.get(selected - 1).setReservationStatus("Rejected");
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        System.out.println("Reservation updated.");
    }

    private void manageWaitingList() {
        waitingListLogic.displayWaitingList();
        System.out.println("1 - Serve Next Customer");
        System.out.println("2 - Remove Customer by Username");
        System.out.println("0 - Return");
        int choice = readInt("Enter choice: ");
        if (choice == 1) {
            String servedCustomer = waitingListLogic.serveNextCustomer();
            if (servedCustomer == null) {
                System.out.println("Waiting list is empty.");
            } else {
                System.out.println("Now serving: " + servedCustomer);
            }
        } else if (choice == 2) {
            System.out.print("Username to remove: ");
            String username = input.nextLine().trim();
            System.out.println(waitingListLogic.removeCustomer(username)
                    ? "Customer removed from waiting list." : "Customer not found.");
        }
    }

    private void viewFeedback() {
        if (feedbackList.isEmpty()) {
            System.out.println("No customer feedback has been submitted.");
            return;
        }
        for (Feedback feedback : feedbackList) {
            feedback.displayFeedback();
        }
    }

    private void manageServiceRequests() {
        if (serviceRequestList.isEmpty()) {
            System.out.println("No customer service requests.");
            return;
        }
        for (int i = 0; i < serviceRequestList.size(); i++) {
            System.out.print((i + 1) + ". ");
            serviceRequestList.get(i).displayRequest();
        }
        int selected = readInt("Select request number to mark handled (0 to return): ");
        if (selected > 0 && selected <= serviceRequestList.size()) {
            serviceRequestList.get(selected - 1).setRequestStatus("Handled");
            System.out.println("Request marked as handled.");
        }
    }

    private void manageStaffTasks() {
        while (true) {
            System.out.println("========== STAFF TASK MANAGEMENT ==========");
            for (int i = 0; i < staffTaskList.size(); i++) {
                System.out.println((i + 1) + ". " + staffTaskList.get(i));
            }
            System.out.println("1 - Add Staff Task");
            System.out.println("0 - Return");
            int choice = readInt("Enter choice: ");
            if (choice == 0) {
                return;
            } else if (choice == 1) {
                System.out.print("Task Description: ");
                String task = input.nextLine().trim();
                if (!task.isEmpty()) {
                    staffTaskList.add(task);
                    System.out.println("Task added.");
                }
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void manageInventory() {
        menuLogic.displayProducts();
        System.out.print("Enter Product ID to restock (or 0 to return): ");
        String productId = input.nextLine().trim();
        if (productId.equals("0")) {
            return;
        }
        MenuItem item = menuLogic.getProduct(productId);
        if (item == null) {
            System.out.println("Product not found.");
            return;
        }
        int quantity = readInt("Quantity to add: ");
        if (quantity <= 0) {
            System.out.println("Quantity must be positive.");
            return;
        }
        inventoryLogic.restock(item, quantity);
        System.out.println("Inventory updated. New stock: " + item.getStockCount());
    }

    // ADMIN DASHBOARD: intentionally limited to the two requested functions.
    private void adminMenu(AdminAccount admin) {
        while (true) {
            System.out.println("========== ADMINISTRATOR DASHBOARD ==========");
            System.out.println("Administrator: " + admin.getSavedUsername());
            System.out.println("1 - Promote or Demote Accounts");
            System.out.println("2 - Account Deletion or Password Assistance");
            System.out.println("0 - Logout");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    changeAccountRole(admin);
                    break;
                case 2:
                    accountAssistance(admin);
                    break;
                case 0:
                    System.out.println("Administrator logged out.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ADMIN-ONLY: the signed-in AdminAccount is passed to the logic layer for permission checking.
    private void changeAccountRole(AdminAccount admin) {
        System.out.println("========== ACCOUNT ROLE MANAGEMENT ==========");
        displayManageableAccounts(admin);
        System.out.print("Enter username to promote or demote: ");
        String username = input.nextLine().trim();
        Account account = accountLogic.findAccountForAdmin(username, admin);
        if (account == null) {
            System.out.println("Account not found or you do not have permission.");
            return;
        }

        if (account instanceof CustomerAccount) {
            System.out.println("Current role: CUSTOMER");
            System.out.print("Promote this account to STAFF? (YES/NO): ");
            String answer = input.nextLine().trim();
            if (answer.equalsIgnoreCase("YES")) {
                System.out.println(accountLogic.changeRole(username, "STAFF", admin)
                        ? "Account promoted to STAFF." : "Role change was not allowed.");
            }
        } else if (account instanceof StaffAccount) {
            System.out.println("Current role: STAFF");
            System.out.print("Demote this account to CUSTOMER? (YES/NO): ");
            String answer = input.nextLine().trim();
            if (answer.equalsIgnoreCase("YES")) {
                System.out.println(accountLogic.changeRole(username, "CUSTOMER", admin)
                        ? "Account demoted to CUSTOMER." : "Role change was not allowed.");
            }
        }
    }

    // The administrator still has only two main dashboard functions.
    // Viewing profiles, deleting accounts, and resetting passwords are grouped under Account Assistance.
    private void accountAssistance(AdminAccount admin) {
        while (true) {
            System.out.println("========== ACCOUNT ASSISTANCE ==========");
            System.out.println("1 - View All Customer and Staff Data");
            System.out.println("2 - Delete Customer or Staff Account");
            System.out.println("3 - Assist with Password Reset");
            System.out.println("0 - Return");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    displayAllProfilesForAdmin(admin);
                    break;
                case 2:
                    deleteAccountForAdmin(admin);
                    break;
                case 3:
                    resetAccountPasswordForAdmin(admin);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // DATA HIDING: only a verified administrator can request the full customer/staff profile list.
    private void displayAllProfilesForAdmin(AdminAccount admin) {
        System.out.println("========== PRIVATE ACCOUNT RECORDS ==========");
        ArrayList<String> profiles = accountLogic.getAllProfilesForAdmin(admin);
        if (profiles.isEmpty()) {
            System.out.println("No customer or staff records found, or administrator access was denied.");
            return;
        }

        for (int i = 0; i < profiles.size(); i++) {
            System.out.println((i + 1) + ". " + profiles.get(i));
        }
        System.out.println("NOTE: Passwords are hidden and cannot be viewed.");
    }

    private void deleteAccountForAdmin(AdminAccount admin) {
        displayManageableAccounts(admin);
        System.out.print("Enter username to delete: ");
        String username = input.nextLine().trim();
        Account account = accountLogic.findAccountForAdmin(username, admin);
        if (account == null) {
            System.out.println("Account not found or administrator accounts are protected.");
            return;
        }

        System.out.print("Confirm account deletion? (YES/NO): ");
        String answer = input.nextLine().trim();
        if (answer.equalsIgnoreCase("YES")) {
            System.out.println(accountLogic.deleteAccount(username, admin)
                    ? "Account deleted." : "Account could not be deleted.");
        } else {
            System.out.println("Account deletion cancelled.");
        }
    }

    private void resetAccountPasswordForAdmin(AdminAccount admin) {
        displayManageableAccounts(admin);
        System.out.print("Enter username for password assistance: ");
        String username = input.nextLine().trim();
        if (accountLogic.findAccountForAdmin(username, admin) == null) {
            System.out.println("Account not found or administrator accounts are protected.");
            return;
        }

        System.out.print("Enter a new temporary password: ");
        String newPassword = input.nextLine();
        if (newPassword.trim().length() < 4) {
            System.out.println("Password must contain at least 4 characters.");
            return;
        }

        System.out.println(accountLogic.resetPassword(username, newPassword, admin)
                ? "Password reset successfully. The old password was not revealed."
                : "Password reset failed.");
    }

    // This list contains only usernames and roles; detailed profile data is shown in the admin-only option.
    private void displayManageableAccounts(AdminAccount admin) {
        System.out.println("---- Customer and Staff Accounts ----");
        ArrayList<String> summaries = accountLogic.getAccountSummariesForAdmin(admin);
        if (summaries.isEmpty()) {
            System.out.println("No manageable accounts found or administrator access was denied.");
            return;
        }
        for (String summary : summaries) {
            System.out.println(summary);
        }
    }

    private void loadSampleProducts() {
        menuLogic.addProduct(new FoodItem("F001", "Pork Sisig Rice", 129.00, 20));
        menuLogic.addProduct(new FoodItem("F002", "Chicken Adobo Rice", 115.00, 20));
        menuLogic.addProduct(new FoodItem("F003", "Tapsilog", 119.00, 15));
        menuLogic.addProduct(new FoodItem("F004", "Pancit Canton", 89.00, 18));
        menuLogic.addProduct(new FoodItem("F005", "Lumpiang Shanghai", 75.00, 25));
        menuLogic.addProduct(new DessertItem("D001", "Halo-Halo", 85.00, 12));
        menuLogic.addProduct(new DessertItem("D002", "Leche Flan", 55.00, 15));
        menuLogic.addProduct(new DessertItem("D003", "Turon", 30.00, 20));
        menuLogic.addProduct(new DessertItem("D004", "Buko Pandan", 60.00, 12));
        menuLogic.addProduct(new DrinkItem("B001", "Iced Tea", 35.00, 30));
        menuLogic.addProduct(new DrinkItem("B002", "Sago't Gulaman", 40.00, 25));
        menuLogic.addProduct(new DrinkItem("B003", "Bottled Water", 20.00, 40));
    }

    private void loadSampleStaffTasks() {
        staffTaskList.add("Check dining area cleanliness");
        staffTaskList.add("Review available ingredients");
        staffTaskList.add("Prepare the opening station");
    }

    private String createOrderId() {
        orderCounter++;
        return "ORD" + orderCounter;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}