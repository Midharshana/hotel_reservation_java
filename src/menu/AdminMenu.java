package menu;

import api.AdminResource;
import model.Customer;
import model.IRoom;
import model.Room;
import model.RoomType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private static final AdminResource ADMIN_RESOURCE =
            AdminResource.getInstance();

    private static final Scanner SCANNER =
            new Scanner(System.in);

    public static void start() {
        boolean running = true;

        while (running) {
            printAdminMenu();
            System.out.print("Enter your choice: ");
            String option = SCANNER.nextLine().trim();

            switch (option) {
                case "1" -> showCustomers();
                case "2" -> showRooms();
                case "3" -> showReservations();
                case "4" -> createRooms();
                case "5" -> running = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // ---------- Menu Display ----------

    private static void printAdminMenu() {
        System.out.println("\n===== ADMIN MENU =====");
        System.out.println("1. Display All Customers");
        System.out.println("2. Display All Rooms");
        System.out.println("3. Display All Reservations");
        System.out.println("4. Add New Rooms");
        System.out.println("5. Return to Main Menu");
    }

    // ---------- Menu Actions ----------

    private static void showCustomers() {
        Collection<Customer> customers =
                ADMIN_RESOURCE.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers available.");
            return;
        }

        customers.forEach(System.out::println);
    }

    private static void showRooms() {
        Collection<IRoom> rooms =
                ADMIN_RESOURCE.getAllRooms();

        if (rooms.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }

        rooms.forEach(System.out::println);
    }

    private static void showReservations() {
        ADMIN_RESOURCE.printAllReservations();
    }

    private static void createRooms() {
        List<IRoom> roomsToAdd = new ArrayList<>();
        boolean addMore = true;

        while (addMore) {
            String roomNumber = readRequired("Enter room number: ");
            double price = readPrice();
            RoomType type = readRoomType();

            roomsToAdd.add(new Room(roomNumber, price, type));
            addMore = confirm("Add another room? (y/n): ");
        }

        ADMIN_RESOURCE.addRoomsToSystem(roomsToAdd);
        System.out.println("Rooms added successfully.");
    }

    // ---------- Helper Methods ----------

    private static String readRequired(String message) {
        String input;
        do {
            System.out.print(message);
            input = SCANNER.nextLine().trim();
        } while (input.isEmpty());
        return input;
    }

    private static double readPrice() {
        while (true) {
            System.out.print("Enter price: ");
            try {
                double price = Double.parseDouble(SCANNER.nextLine());
                if (price >= 0) {
                    return price;
                }
                System.out.println("Price cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format.");
            }
        }
    }

    private static RoomType readRoomType() {
        while (true) {
            System.out.print("Room type (1 = SINGLE, 2 = DOUBLE): ");
            try {
                int choice = Integer.parseInt(SCANNER.nextLine());
                if (choice == 1) return RoomType.SINGLE;
                if (choice == 2) return RoomType.DOUBLE;
                System.out.println("Please choose 1 or 2.");
            } catch (NumberFormatException e) {
                System.out.println("Numbers only.");
            }
        }
    }

    private static boolean confirm(String message) {
        System.out.print(message);
        String answer = SCANNER.nextLine().trim().toLowerCase();
        return answer.equals("y");
    }
}
