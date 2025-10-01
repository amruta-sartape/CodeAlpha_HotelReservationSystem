import java.io.*;
import java.util.*;

// Enum for Room Category
enum RoomCategory {
    STANDARD, DELUXE, SUITE;

    public static RoomCategory fromString(String s) {
        switch (s.toUpperCase()) {
            case "STANDARD":
                return STANDARD;
            case "DELUXE":
                return DELUXE;
            case "SUITE":
                return SUITE;
            default:
                throw new IllegalArgumentException("Invalid room category");
        }
    }
}

// Room class
class Room {
    private int roomNumber;
    private RoomCategory category;
    private boolean available;

    public Room(int roomNumber, RoomCategory category, boolean available) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.available = available;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " [" + category + "] - " + (available ? "Available" : "Booked");
    }
}

// Reservation class
class Reservation {
    private String guestName;
    private int roomNumber;
    private String date; // for simplicity, a single date string
    private boolean paid;

    public Reservation(String guestName, int roomNumber, String date, boolean paid) {
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.date = date;
        this.paid = paid;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getDate() {
        return date;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    @Override
    public String toString() {
        return "Reservation - Guest: " + guestName + ", Room: " + roomNumber + ", Date: " + date + ", Paid: " + (paid ? "Yes" : "No");
    }
}

// Hotel class: Manages rooms and reservations
class Hotel {
    private Map<Integer, Room> rooms = new HashMap<>();
    private List<Reservation> reservations = new ArrayList<>();

    private final String roomsFile = "rooms.txt";
    private final String reservationsFile = "reservations.txt";

    public Hotel() {
        loadRooms();
        loadReservations();
    }

    // Load rooms from file or create defaults if file not present
    private void loadRooms() {
        File file = new File(roomsFile);
        if (!file.exists()) {
            // create default rooms
            rooms.put(101, new Room(101, RoomCategory.STANDARD, true));
            rooms.put(102, new Room(102, RoomCategory.STANDARD, true));
            rooms.put(201, new Room(201, RoomCategory.DELUXE, true));
            rooms.put(202, new Room(202, RoomCategory.DELUXE, true));
            rooms.put(301, new Room(301, RoomCategory.SUITE, true));
            rooms.put(302, new Room(302, RoomCategory.SUITE, true));
            saveRooms();
            return;
        }

        // load from file
        try (BufferedReader br = new BufferedReader(new FileReader(roomsFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Format: roomNumber|category|available
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    int roomNum = Integer.parseInt(parts[0]);
                    RoomCategory cat = RoomCategory.fromString(parts[1]);
                    boolean avail = Boolean.parseBoolean(parts[2]);
                    rooms.put(roomNum, new Room(roomNum, cat, avail));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading rooms: " + e.getMessage());
        }
    }

    // Save rooms to file
    private void saveRooms() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(roomsFile))) {
            for (Room r : rooms.values()) {
                pw.println(r.getRoomNumber() + "|" + r.getCategory() + "|" + r.isAvailable());
            }
        } catch (IOException e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    // Load reservations from file
    private void loadReservations() {
        File file = new File(reservationsFile);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(reservationsFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Format: guestName|roomNumber|date|paid
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    String guestName = parts[0];
                    int roomNum = Integer.parseInt(parts[1]);
                    String date = parts[2];
                    boolean paid = Boolean.parseBoolean(parts[3]);
                    reservations.add(new Reservation(guestName, roomNum, date, paid));
                    // mark room unavailable for that date (simplified: mark unavailable if booked)
                    Room r = rooms.get(roomNum);
                    if (r != null) {
                        r.setAvailable(false);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
    }

    // Save reservations to file
    private void saveReservations() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(reservationsFile))) {
            for (Reservation res : reservations) {
                pw.println(res.getGuestName() + "|" + res.getRoomNumber() + "|" + res.getDate() + "|" + res.isPaid());
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }

    // Search rooms by category that are available
    public List<Room> searchAvailableRooms(RoomCategory category) {
        List<Room> availableRooms = new ArrayList<>();
        for (Room room : rooms.values()) {
            if (room.getCategory() == category && room.isAvailable()) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    // Make reservation
    public boolean makeReservation(String guestName, int roomNumber, String date) {
        Room room = rooms.get(roomNumber);
        if (room == null) {
            System.out.println("Room does not exist.");
            return false;
        }
        if (!room.isAvailable()) {
            System.out.println("Room is already booked.");
            return false;
        }

        Reservation reservation = new Reservation(guestName, roomNumber, date, false);
        reservations.add(reservation);
        room.setAvailable(false);
        saveRooms();
        saveReservations();
        System.out.println("Reservation made for " + guestName + " in room " + roomNumber + " on " + date);
        return true;
    }

    // Cancel reservation by guest name and room number
    public boolean cancelReservation(String guestName, int roomNumber) {
        Iterator<Reservation> iterator = reservations.iterator();
        boolean found = false;
        while (iterator.hasNext()) {
            Reservation res = iterator.next();
            if (res.getGuestName().equalsIgnoreCase(guestName) && res.getRoomNumber() == roomNumber) {
                iterator.remove();
                Room room = rooms.get(roomNumber);
                if (room != null) {
                    room.setAvailable(true);
                }
                saveRooms();
                saveReservations();
                System.out.println("Reservation cancelled for " + guestName + " in room " + roomNumber);
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("Reservation not found.");
        }
        return found;
    }

    // Simulate payment
    public boolean processPayment(String guestName, int roomNumber) {
        for (Reservation res : reservations) {
            if (res.getGuestName().equalsIgnoreCase(guestName) && res.getRoomNumber() == roomNumber) {
                if (res.isPaid()) {
                    System.out.println("Reservation is already paid.");
                    return false;
                } else {
                    res.setPaid(true);
                    saveReservations();
                    System.out.println("Payment processed for reservation of " + guestName + " in room " + roomNumber);
                    return true;
                }
            }
        }
        System.out.println("Reservation not found.");
        return false;
    }

    // View all bookings
    public void viewAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        for (Reservation res : reservations) {
            System.out.println(res);
        }
    }

    // View all rooms
    public void viewAllRooms() {
        for (Room r : rooms.values()) {
            System.out.println(r);
        }
    }
}

// Main class with menu
public class HotelReservationSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static Hotel hotel = new Hotel();

    public static void main(String[] args) {
        System.out.println("=== Welcome to Hotel Reservation System ===");

        boolean exit = false;
        while (!exit) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchRooms();
                    break;
                case "2":
                    bookRoom();
                    break;
                case "3":
                    cancelBooking();
                    break;
                case "4":
                    processPayment();
                    break;
                case "5":
                    hotel.viewAllReservations();
                    break;
                case "6":
                    hotel.viewAllRooms();
                    break;
                case "0":
                    exit = true;
                    System.out.println("Exiting... Thank you!");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\nMenu:");
        System.out.println("1. Search Available Rooms");
        System.out.println("2. Book a Room");
        System.out.println("3. Cancel a Booking");
        System.out.println("4. Make Payment");
        System.out.println("5. View All Reservations");
        System.out.println("6. View All Rooms");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void searchRooms() {
        System.out.print("Enter room category to search (Standard, Deluxe, Suite): ");
        String input = scanner.nextLine().trim();
        try {
            RoomCategory category = RoomCategory.fromString(input);
            List<Room> availableRooms = hotel.searchAvailableRooms(category);
            if (availableRooms.isEmpty()) {
                System.out.println("No available rooms found in category " + category);
            } else {
                System.out.println("Available rooms:");
                for (Room room : availableRooms) {
                    System.out.println(room);
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid category entered.");
        }
    }

    private static void bookRoom() {
        System.out.print("Enter your name: ");
        String guestName = scanner.nextLine().trim();
        System.out.print("Enter room number to book: ");
        String roomStr = scanner.nextLine().trim();
        System.out.print("Enter booking date (e.g. 2025-10-01): ");
        String date = scanner.nextLine().trim();

        int roomNumber;
        try {
            roomNumber = Integer.parseInt(roomStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number.");
            return;
        }

        if (guestName.isEmpty() || date.isEmpty()) {
            System.out.println("Guest name and date cannot be empty.");
            return;
        }

        hotel.makeReservation(guestName, roomNumber, date);
    }

    private static void cancelBooking() {
        System.out.print("Enter your name to cancel reservation: ");
        String guestName = scanner.nextLine().trim();
        System.out.print("Enter room number to cancel reservation: ");
        String roomStr = scanner.nextLine().trim();

        int roomNumber;
        try {
            roomNumber = Integer.parseInt(roomStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number.");
            return;
        }

        if (guestName.isEmpty()) {
            System.out.println("Guest name cannot be empty.");
            return;
        }

        hotel.cancelReservation(guestName, roomNumber);
    }

    private static void processPayment() {
        System.out.print("Enter your name for payment: ");
        String guestName = scanner.nextLine().trim();
        System.out.print("Enter your room number: ");
        String roomStr = scanner.nextLine().trim();

        int roomNumber;
        try {
            roomNumber = Integer.parseInt(roomStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number.");
            return;
        }

        if (guestName.isEmpty()) {
            System.out.println("Guest name cannot be empty.");
            return;
        }

        hotel.processPayment(guestName, roomNumber);
    }
}
