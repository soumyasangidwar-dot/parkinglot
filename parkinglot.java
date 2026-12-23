import java.sql.*;
import java.util.ArrayList;

public class parkinglot {

    private ArrayList<parkingslot> slots = new ArrayList<>();

    public parkinglot(int capacity) {

        for (int i = 1; i <= capacity; i++) {
            slots.add(new parkingslot(i));
        }
    }

    // Initialize parking slots in database
    public void initializeSlots() {

        String sql = "INSERT IGNORE INTO parking_slots(slot_id, is_occupied) VALUES (?, FALSE)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (parkingslot slot : slots) {
                ps.setInt(1, slot.getSlotId());
                ps.executeUpdate();
            }

            System.out.println("Slots initialized!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Park vehicle
    public void parkVehicle(Vehicle vehicle) {

        String insert = "INSERT INTO vehicles(registration_number, owner_name, vehicle_type, slot_id) VALUES (?, ?, ?, ?)";
        String update = "UPDATE parking_slots SET is_occupied = TRUE WHERE slot_id = ? AND is_occupied = FALSE";

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Prevent duplicate vehicle
                String check = "SELECT vehicle_id FROM vehicles WHERE registration_number = ?";

                try (PreparedStatement checkPs = con.prepareStatement(check)) {
                    checkPs.setString(1, vehicle.getVehicleNumber());

                    try (ResultSet rs = checkPs.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("Vehicle already parked!");
                            con.rollback();
                            return;
                        }
                    }
                }

                // Find and reserve available slot
                int slotId = -1;

                for (parkingslot slot : slots) {

                    try (PreparedStatement ps = con.prepareStatement(update)) {

                        ps.setInt(1, slot.getSlotId());

                        if (ps.executeUpdate() == 1) {
                            slotId = slot.getSlotId();
                            break;
                        }
                    }
                }

                if (slotId == -1) {
                    con.rollback();
                    System.out.println("Parking lot is full!");
                    return;
                }

                // Insert vehicle
                try (PreparedStatement ps = con.prepareStatement(insert)) {

                    ps.setString(1, vehicle.getVehicleNumber());
                    ps.setString(2, vehicle.getOwnerName());
                    ps.setString(3, vehicle.getVehicleType());
                    ps.setInt(4, slotId);

                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("Vehicle parked in slot " + slotId);

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Display vehicles
    public void displayVehicles() {

        String sql = "SELECT * FROM vehicles";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                System.out.println("Vehicle ID: " + rs.getInt("vehicle_id"));
                System.out.println("Registration: " + rs.getString("registration_number"));
                System.out.println("Owner: " + rs.getString("owner_name"));
                System.out.println("Type: " + rs.getString("vehicle_type"));
                System.out.println("Slot: " + rs.getInt("slot_id"));

                System.out.println("----------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Search vehicle
    public void searchVehicle(String number) {

        String sql = "SELECT * FROM vehicles WHERE registration_number = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, number);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("Vehicle found!");
                    System.out.println("Registration: " + rs.getString("registration_number"));
                    System.out.println("Owner: " + rs.getString("owner_name"));
                    System.out.println("Slot: " + rs.getInt("slot_id"));

                } else {
                    System.out.println("Vehicle not found!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Remove vehicle
    public void removeVehicle(String number) {

        String find = "SELECT slot_id FROM vehicles WHERE registration_number = ?";
        String delete = "DELETE FROM vehicles WHERE registration_number = ?";
        String update = "UPDATE parking_slots SET is_occupied = FALSE WHERE slot_id = ?";

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int slotId;

                try (PreparedStatement ps = con.prepareStatement(find)) {

                    ps.setString(1, number);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            System.out.println("Vehicle not found!");
                            con.rollback();
                            return;
                        }

                        slotId = rs.getInt("slot_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(delete)) {
                    ps.setString(1, number);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(update)) {
                    ps.setInt(1, slotId);
                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("Vehicle removed successfully!");

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Available slots
    public void availableSlots() {

        String sql = "SELECT COUNT(*) FROM parking_slots WHERE is_occupied = FALSE";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Available slots: " + rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}