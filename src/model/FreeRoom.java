package model;

public class FreeRoom extends Room {

    public FreeRoom(String roomNumber, RoomType roomType) {
        super(roomNumber, Double.valueOf(0), roomType);
    }

    @Override
    public boolean isFree() {
        return true;
    }

    @Override
    public String toString() {
        return "Free Room Details -> " +
                "Room No: " + getRoomNumber() +
                ", Type: " + getRoomType() +
                ", Cost: FREE";
    }
}
