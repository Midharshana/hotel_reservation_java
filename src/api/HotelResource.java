package api;
import model.Customer;
import model.IRoom;
import model.Reservation;
import service.CustomerService;
import service.ReservationService;

import java.util.Collection;
import java.util.Date;

public class HotelResource {

    private static final HotelResource INSTANCE = new HotelResource();

    private final CustomerService customerService;
    private final ReservationService reservationService;

    private HotelResource() {
        customerService = CustomerService.getInstance();
        reservationService = ReservationService.getInstance();
    }

    public static HotelResource getInstance() {
        return INSTANCE;
    }

    public Customer getCustomer(String email) {
        return customerService.getCustomer(email);
    }

    public void createCustomer(String email, String firstName, String lastName) {
        customerService.addCustomer(email, firstName, lastName);
    }

    public IRoom getRoom(String roomNumber) {
        return reservationService.getRoom(roomNumber);
    }

    public boolean bookRoom(String customerEmail, IRoom room,
                            Date checkIn, Date checkOut) {

        Customer customer = getCustomer(customerEmail);

        if (customer == null) {
            System.out.println("Customer not found.");
            return false;
        }

        Reservation reservation =
                reservationService.reserveRoom(customer, room, checkIn, checkOut);

        return reservation != null;
    }


    public Collection<Reservation> getCustomersReservations(String email) {
        Customer customer = getCustomer(email);
        return reservationService.getCustomerReservations(customer);
    }

    public Collection<IRoom> findARoom(Date checkIn, Date checkOut) {
        return reservationService.findAvailableRooms(checkIn, checkOut);
    }
}
