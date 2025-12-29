package menu;

import api.HotelResource;
import model.IRoom;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;
import java.util.Scanner;

public class MainMenu {

    private static final HotelResource HOTEL = HotelResource.getInstance();
    private static final Scanner INPUT = new Scanner(System.in);
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void start() {
        boolean active = true;

        while (active) {
            showMenu();
            String option = INPUT.nextLine().trim();

            switch (option) {
                case "1" -> findAndReserveRoom();
                case "2" -> viewMyReservations();
                case "3" -> registerCustomer();
                case "4" -> AdminMenu.start();
                case "5" -> {
                    System.out.println("Thank you for using the Hotel Reservation System!");
                    active = false;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n---------------------------------------");
        System.out.println("1. Find and reserve a room");
        System.out.println("2. See my reservations");
        System.out.println("3. Create an Account");
        System.out.println("4. Admin");
        System.out.println("5. Exit");
        System.out.println("---------------------------------------");
        System.out.println("Please select a number for the menu option");
    }

    // ================= MAIN FEATURE =================

    private static void findAndReserveRoom() {

        LocalDate checkInLocal =
                readDate("Enter CheckIn Date dd/mm/yyyy example 02/01/2026");
        LocalDate checkOutLocal =
                readDate("Enter CheckOut Date dd/mm/yyyy example 21/02/2026");

        Date checkIn = java.sql.Date.valueOf(checkInLocal);
        Date checkOut = java.sql.Date.valueOf(checkOutLocal);

        Collection<IRoom> rooms = HOTEL.findARoom(checkIn, checkOut);

        if (rooms.isEmpty()) {
            System.out.println("No rooms available for selected dates.");
            return;
        }

        for (IRoom room : rooms) {
            System.out.println(
                    "Room Number: " + room.getRoomNumber() + " " +
                            room.getRoomType() + " bed Room Price: $" +
                            room.getPrice()
            );
        }

        System.out.println("Would you like to book a room? y/n");
        String bookChoice = INPUT.nextLine().trim();
        if (!bookChoice.equalsIgnoreCase("y")) {
            return;
        }

        System.out.println("Do you have an account with us? y/n");
        String hasAccount = INPUT.nextLine().trim();

        String email;

        if (hasAccount.equalsIgnoreCase("y")) {
            email = readExistingCustomerEmail();
        } else {
            System.out.print("Enter email: ");
            email = INPUT.nextLine().trim();

            String firstName = readValidName("Enter first name: ");
            String lastName = readValidName("Enter last name: ");

            HOTEL.createCustomer(email, firstName, lastName);
            System.out.println("Account created successfully!");
        }

        IRoom selectedRoom = selectRoom(rooms);

        // CORRECT BOOKING (ONLY ONCE)
        boolean success =
                HOTEL.bookRoom(email, selectedRoom, checkIn, checkOut);

        if (success) {
            System.out.println("\n Reservation successful!");
        } else {
            System.out.println("\n Reservation failed. Please try again.");
        }
    }

    // ================= OTHER FEATURES =================

    private static void viewMyReservations() {
        String email = readExistingCustomerEmail();

        var reservations = HOTEL.getCustomersReservations(email);

        if (reservations.isEmpty()) {
            System.out.println("You have no reservations.");
            return;
        }

        System.out.println("\nYour Reservations:");
        reservations.forEach(System.out::println);
    }

    private static void registerCustomer() {
        System.out.print("Enter email: ");
        String email = INPUT.nextLine().trim();

        if (!isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }

        if (HOTEL.getCustomer(email) != null) {
            System.out.println("Account already exists.");
            return;
        }

        String firstName = readValidName("Enter first name: ");
        String lastName = readValidName("Enter last name: ");

        HOTEL.createCustomer(email, firstName, lastName);
        System.out.println("Account created successfully!");
    }

    // ================= HELPER METHODS =================

    private static LocalDate readDate(String message) {
        while (true) {
            System.out.println(message);
            try {
                return LocalDate.parse(INPUT.nextLine().trim(), FORMATTER);
            } catch (Exception e) {
                System.out.println("Invalid date format.");
            }
        }
    }

    private static IRoom selectRoom(Collection<IRoom> rooms) {
        while (true) {
            System.out.print("Enter room number to book: ");
            String roomNo = INPUT.nextLine().trim();

            for (IRoom room : rooms) {
                if (room.getRoomNumber().equals(roomNo)) {
                    return room;
                }
            }
            System.out.println("Invalid room number.");
        }
    }

    private static String readExistingCustomerEmail() {
        while (true) {
            System.out.print("Enter email: ");
            String email = INPUT.nextLine().trim();

            if (isValidEmail(email) && HOTEL.getCustomer(email) != null) {
                return email;
            }
            System.out.println("Invalid or unregistered email.");
        }
    }

    private static String readValidName(String message) {
        while (true) {
            System.out.print(message);
            String name = INPUT.nextLine().trim();
            if (name.matches("^[A-Za-z]{2,30}$")) {
                return name;
            }
            System.out.println("Invalid name. Alphabets only.");
        }
    }

    private static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    }
}
