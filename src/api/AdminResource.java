package api;
import model.Customer;
import model.IRoom;
import service.CustomerService;
import service.ReservationService;

import java.util.Collection;
import java.util.List;

public class AdminResource {

    private static final AdminResource INSTANCE = new AdminResource();

    private final CustomerService customerService;
    private final ReservationService reservationService;

    private AdminResource() {
        customerService = CustomerService.getInstance();
        reservationService = ReservationService.getInstance();
    }

    public static AdminResource getInstance() {
        return INSTANCE;
    }

    // REQUIRED BY AdminMenu
    public Collection<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // REQUIRED BY AdminMenu
    public Collection<IRoom> getAllRooms() {
        return reservationService.getAllRooms();
    }

    // REQUIRED BY AdminMenu
    public void printAllReservations() {
        reservationService.printAllReservations();
    }

    // REQUIRED BY AdminMenu
    public void addRoomsToSystem(List<IRoom> rooms) {
        for (IRoom room : rooms) {
            reservationService.addRoom(room);
        }
    }
}
