
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

class FoodItem {
    private final String name;
    private final int price;

    public FoodItem(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }
}

class Hotel {
    private final String name;
    private final boolean pureVeg;

    public Hotel(String name, boolean pureVeg) {
        this.name = name;
        this.pureVeg = pureVeg;
    }

    public String getName() {
        return name;
    }

    public boolean isPureVeg() {
        return pureVeg;
    }
}

class CartItem {
    private final FoodItem food;
    private int quantity;

    public CartItem(FoodItem food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    public FoodItem getFood() {
        return food;
    }

    public int getQuantity() {
        return quantity;
    }

    public void addQuantity(int amount) {
        quantity += amount;
    }

    public int getSubtotal() {
        return food.getPrice() * quantity;
    }
}

public class FoodOrderingSystem {

    
    private static final Scanner sc = new Scanner(System.in);
    private static final Random random = new Random();

    private static final Hotel[] hotels = {
        new Hotel("Green Leaf Hotel", true),
        new Hotel("Spice Garden", false),
        new Hotel("Royal Food Court", false)
    };

    private static final List<FoodItem> vegMenu =
            new ArrayList<FoodItem>();

    private static final List<FoodItem> nonVegMenu =
            new ArrayList<FoodItem>();

    private static final List<CartItem> cart =
            new ArrayList<CartItem>();

    private static Hotel selectedHotel;

    private static List<FoodItem> currentMenu =
            new ArrayList<FoodItem>();

    private static FoodItem pendingFood;

    private static int page = 1;
    private static int previousPage = 1;
    private static int otp;

    public static void main(String[] args) {

        loadMenus();

        boolean running = true;

        while (running) {

            printSeparator();

            switch (page) {

                case 1:
                    showHotelPage();
                    break;

                case 2:
                    showCategoryPage();
                    break;

                case 3:
                    showMenuPage();
                    break;

                case 4:
                    showQuantityPage();
                    break;

                case 5:
                    showBillPage();
                    break;

                case 6:
                    showOtpPage();
                    break;

                case 7:
                    showSuccessPage();
                    break;

                case 8:
                    running = showExitPage();
                    break;

                default:
                    System.out.println("Unexpected page.");
                    page = 1;
            }
        }

        sc.close();
    }

    private static void loadMenus() {

        vegMenu.add(new FoodItem("Veg Fried Rice", 120));
        vegMenu.add(new FoodItem("Paneer Butter Masala", 180));
        vegMenu.add(new FoodItem("Veg Biryani", 150));
        vegMenu.add(new FoodItem("Masala Dosa", 80));
        vegMenu.add(new FoodItem("Gobi Manchurian", 130));

        nonVegMenu.add(new FoodItem("Chicken Biryani", 200));
        nonVegMenu.add(new FoodItem("Chicken Fried Rice", 180));
        nonVegMenu.add(new FoodItem("Chicken 65", 160));
        nonVegMenu.add(new FoodItem("Mutton Biryani", 280));
        nonVegMenu.add(new FoodItem("Fish Fry", 190));
    }

    // PAGE 1: HOTEL SELECTION
    private static void showHotelPage() {

        System.out.println("          FOOD ORDERING SYSTEM");

        System.out.println("1. Green Leaf Hotel (Pure Vegetarian)");
        System.out.println("2. Spice Garden (Veg & Non-Veg)");
        System.out.println("3. Royal Food Court (Veg & Non-Veg)");
        System.out.println("0. Exit");

        int choice = readInt("Choose a hotel: ", 0, hotels.length);

        if (choice == 0) {
            previousPage = 1;
            page = 8;
            return;
        }

        selectedHotel = hotels[choice - 1];

        cart.clear();
        pendingFood = null;

        if (selectedHotel.isPureVeg()) {

            currentMenu = vegMenu;
            page = 3;

        } else {

            page = 2;
        }
    }

    // PAGE 2: FOOD CATEGORY
    private static void showCategoryPage() {

        System.out.println("HOTEL: " + selectedHotel.getName());

        System.out.println("1. Vegetarian");
        System.out.println("2. Non-Vegetarian");
        System.out.println("0. Back to hotel selection");

        int choice = readInt("Choose food category: ", 0, 2);

        switch (choice) {

            case 1:
                currentMenu = vegMenu;
                page = 3;
                break;

            case 2:
                currentMenu = nonVegMenu;
                page = 3;
                break;

            case 0:
                page = 1;
                break;

            default:
                page = 1;
        }
    }

    // PAGE 3: FOOD MENU
    private static void showMenuPage() {

        System.out.println("HOTEL: " + selectedHotel.getName());

        System.out.println("---------------- MENU ----------------");

        for (int i = 0; i < currentMenu.size(); i++) {

            FoodItem item = currentMenu.get(i);

            System.out.println(
                (i + 1) + ". " + item.getName()
                + " - Rs." + item.getPrice()
            );
        }

        System.out.println("0. Proceed to bill");
        System.out.println("9. Back");

        showCart();

        int choice = readInt("Select a food item: ", 0, 9);

        if (choice == 0) {

            if (cart.isEmpty()) {

                System.out.println(
                    "Your cart is empty. Please add at least one item."
                );

            } else {

                page = 5;
            }

        } else if (choice == 9) {

            if (selectedHotel.isPureVeg()) {
                page = 1;
            } else {
                page = 2;
            }

        } else if (choice >= 1 && choice <= currentMenu.size()) {

            pendingFood = currentMenu.get(choice - 1);
            page = 4;

        } else {

            System.out.println("Invalid menu choice.");
        }
    }

    // PAGE 4: QUANTITY SELECTION
    private static void showQuantityPage() {

        if (pendingFood == null) {

            System.out.println("No food item selected.");
            page = 3;
            return;
        }

        System.out.println("Selected: " + pendingFood.getName());

        System.out.println(
            "Price per item: Rs." + pendingFood.getPrice()
        );

        System.out.println("Enter quantity (1 to 50).");
        System.out.println("Enter 0 to go back to menu.");

        int quantity = readInt("Quantity: ", 0, 50);

        if (quantity == 0) {

            page = 3;
            return;
        }

        addToCart(pendingFood, quantity);

        System.out.println(
            quantity + " x " + pendingFood.getName()
            + " added to your cart."
        );

        pendingFood = null;

        loading("Adding item");

        page = 3;
    }

    // ADD MULTIPLE ITEMS TO CART
    private static void addToCart(FoodItem food, int quantity) {

        for (int i = 0; i < cart.size(); i++) {

            CartItem cartItem = cart.get(i);

            if (cartItem.getFood().getName().equals(food.getName())) {

                cartItem.addQuantity(quantity);
                return;
            }
        }

        cart.add(new CartItem(food, quantity));
    }

    // DISPLAY CART
    private static void showCart() {

        System.out.println("------------- YOUR CART -------------");

        if (cart.isEmpty()) {

            System.out.println("Cart is empty.");

        } else {

            for (CartItem item : cart) {

                System.out.println(
                    item.getFood().getName()
                    + " | Qty: " + item.getQuantity()
                    + " | Subtotal: Rs." + item.getSubtotal()
                );
            }

            System.out.println("Cart total: Rs." + getTotal());
        }

        System.out.println("-------------------------------------");
    }

    // PAGE 5: BILL
    private static void showBillPage() {

        System.out.println("                 ORDER BILL");

        System.out.println("Hotel: " + selectedHotel.getName());

        System.out.println(
            "--------------------------------------------------"
        );

        System.out.printf(
            "%-22s %6s %10s %10s%n",
            "Food item", "Price", "Quantity", "Amount"
        );

        for (CartItem item : cart) {

            System.out.printf(
                "%-22s %6d %10d %10d%n",
                item.getFood().getName(),
                item.getFood().getPrice(),
                item.getQuantity(),
                item.getSubtotal()
            );
        }

        System.out.println(
            "--------------------------------------------------"
        );

        System.out.println("TOTAL AMOUNT: Rs." + getTotal());

        System.out.println("1. Confirm order and continue to OTP");
        System.out.println("0. Back to menu (add more items)");

        int choice = readInt("Enter choice: ", 0, 1);

        if (choice == 1) {

            page = 6;

            otp = random.nextInt(900000) + 100000;

            loading("Generating OTP");

        } else {

            page = 3;
        }
    }

    // PAGE 6: OTP VERIFICATION
    private static void showOtpPage() {

        System.out.println("             OTP VERIFICATION");

        System.out.println("Demo OTP: " + otp);

        System.out.println(
            "(In a real application, this would be sent to your mobile.)"
        );

        System.out.println("Enter 0 to go back to the bill.");

        while (true) {

            int entered = readInt("Enter OTP: ", 0, 999999);

            if (entered == 0) {

                page = 5;
                return;
            }

            if (entered == otp) {

                loading("Verifying OTP");

                page = 7;
                return;

            } else {

                System.out.println(
                    "Incorrect OTP. Please try again."
                );
            }
        }
    }

    // PAGE 7: ORDER SUCCESS
    private static void showSuccessPage() {

        System.out.println(
            "       THANK YOU! YOUR ORDER IS CONFIRMED."
        );

        System.out.println(
            "Thanks for ordering with "
            + selectedHotel.getName() + "!"
        );

        System.out.println("1. Place a new order");
        System.out.println("2. Exit");

        int choice = readInt("Enter choice: ", 1, 2);

        if (choice == 1) {

            resetOrder();
            page = 1;

        } else {

            previousPage = 7;
            page = 8;
        }
    }

    // PAGE 8: EXIT CONFIRMATION
    private static boolean showExitPage() {

        System.out.println("Are you sure you want to exit?");

        System.out.println("1. Yes, exit");
        System.out.println("2. No, return to previous page");

        int choice = readInt("Enter choice: ", 1, 2);

        if (choice == 1) {

            loading("Exiting application");

            System.out.println(
                "Thank you for using Food Ordering System. Goodbye!"
            );

            return false;

        } else {

            loading("Returning to previous page");

            page = previousPage;

            return true;
        }
    }

    // CALCULATE TOTAL
    private static int getTotal() {

        int total = 0;

        for (CartItem item : cart) {

            total += item.getSubtotal();
        }

        return total;
    }

    // SAFE INTEGER INPUT
    private static int readInt(
        String prompt, int min, int max
    ) {

        while (true) {

            System.out.print(prompt);

            String input = sc.nextLine().trim();

            try {

                int value = Integer.parseInt(input);

                if (value >= min && value <= max) {

                    return value;

                } else {

                    System.out.println(
                        "Please enter a number from "
                        + min + " to " + max + "."
                    );
                }

            } catch (NumberFormatException e) {

                System.out.println(
                    "Invalid input. Please enter numbers only."
                );
            }
        }
    }

    // LETTER-BY-LETTER LOADING EFFECT
    private static void loading(String message) {

        try {

            for (int i = 1; i <= message.length(); i++) {

                System.out.print(
                    "\r" + message.substring(0, i)
                );

                System.out.flush();

                Thread.sleep(100);
            }

            for (int i = 0; i < 4; i++) {

                System.out.print(".");

                System.out.flush();

                Thread.sleep(250);
            }

            System.out.println();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println();
        }
    }

    // RESET ORDER
    private static void resetOrder() {

        selectedHotel = null;
        pendingFood = null;

        currentMenu = new ArrayList<FoodItem>();

        cart.clear();

        otp = 0;
    }

    // PAGE SEPARATOR
    private static void printSeparator() {

        System.out.println();

        System.out.println(
            "============================================================"
        );
    }
}

