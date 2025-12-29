package service;

import model.Customer;
import model.IRoom;
import model.Reservation;

import java.util.*;

public class ReservationService {

    private static final ReservationService INSTANCE = new ReservationService();

    private final Map<String, IRoom> roomMap = new HashMap<>();
    private final Set<Reservation> reservationSet = new HashSet<>();

    private ReservationService() {
    }

    public static ReservationService getInstance() {
        return INSTANCE;
    }

    // ---------- Room Management ----------

    public void addRoom(IRoom room) {
        roomMap.put(room.getRoomNumber(), room);
    }

    public IRoom getRoom(String roomNumber) {
        return roomMap.get(roomNumber);
    }

    public Collection<IRoom> getAllRooms() {
        return roomMap.values();
    }

    // ---------- Reservation Logic ----------

    public Reservation reserveRoom(Customer customer,
                                   IRoom room,
                                   Date checkIn,
                                   Date checkOut) {

        // Step 1: validate input
        if (!validateReservationInput(customer, room, checkIn, checkOut)) {
            return null;
        }

        // Step 2: prevent double booking
        for (Reservation existing : reservationSet) {
            if (existing.getRoom().getRoomNumber().equals(room.getRoomNumber())
                    && datesOverlap(checkIn, checkOut,
                    existing.getCheckInDate(),
                    existing.getCheckOutDate())) {

                System.out.println("Room is already booked for the selected dates.");
                return null;
            }
        }

        // Step 3: create reservation
        Reservation reservation =
                new Reservation(customer, room, checkIn, checkOut);

        reservationSet.add(reservation);
        System.out.println("Room booked successfully!");
        return reservation;
    }

    public Collection<IRoom> findAvailableRooms(Date checkIn, Date checkOut) {
        Calendar todayCal = Calendar.getInstance();
        todayCal.set(Calendar.HOUR_OF_DAY, 0);
        todayCal.set(Calendar.MINUTE, 0);
        todayCal.set(Calendar.SECOND, 0);
        todayCal.set(Calendar.MILLISECOND, 0);

        Date today = todayCal.getTime();

        if (checkIn.before(today)) {
            System.out.println("Check-in date cannot be in the past.");
            return Collections.emptyList(); // stop further processing
        }
        Collection<IRoom> availableRooms =
                new ArrayList<>(roomMap.values());

        for (Reservation res : reservationSet) {
            if (datesOverlap(checkIn, checkOut,
                    res.getCheckInDate(),
                    res.getCheckOutDate())) {
                availableRooms.remove(res.getRoom());
            }
        }
        return availableRooms;
    }

    public Collection<Reservation> getCustomerReservations(Customer customer) {
        Collection<Reservation> result = new ArrayList<>();

        for (Reservation res : reservationSet) {
            if (res.getCustomer().getEmail()
                    .equalsIgnoreCase(customer.getEmail())) {
                result.add(res);
            }
        }
        return result;
    }

    public void printAllReservations() {
        if (reservationSet.isEmpty()) {
            System.out.println("No reservations available.");
            return;
        }
        reservationSet.forEach(System.out::println);
    }

    // ---------- Recommendation Logic ----------

    public Collection<IRoom> findRecommendedRooms(Date checkIn, Date checkOut) {
        Calendar cal = Calendar.getInstance();

        cal.setTime(checkIn);
        cal.add(Calendar.DATE, 7);
        Date newCheckIn = cal.getTime();

        cal.setTime(checkOut);
        cal.add(Calendar.DATE, 7);
        Date newCheckOut = cal.getTime();

        return findAvailableRooms(newCheckIn, newCheckOut);
    }

    // ---------- Helper Methods ----------

    private boolean validateReservationInput(Customer customer,
                                             IRoom room,
                                             Date checkIn,
                                             Date checkOut) {

        if (customer == null || room == null ||
                checkIn == null || checkOut == null) {
            System.out.println("Customer, room, and dates must not be null.");
            return false;
        }

        if (!checkOut.after(checkIn)) {
            System.out.println("Check-out date must be after check-in date.");
            return false;
        }

        Calendar todayCal = Calendar.getInstance();
        todayCal.set(Calendar.HOUR_OF_DAY, 0);
        todayCal.set(Calendar.MINUTE, 0);
        todayCal.set(Calendar.SECOND, 0);
        todayCal.set(Calendar.MILLISECOND, 0);

        Date today = todayCal.getTime();

        if (checkIn.before(today)) {
            System.out.println("Check-in date cannot be in the past.");
            return false;
        }

        return true;
    }

    private boolean datesOverlap(Date start1,
                                 Date end1,
                                 Date start2,
                                 Date end2) {
        return start1.before(end2) && start2.before(end1);
    }
}
