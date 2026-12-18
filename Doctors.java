
package HospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class Doctors {

    private Connection connection;

    // Constructor
    public Doctors(Connection connection) {
        this.connection = connection;
    }

    // Display all doctors
    public void viewDoctors() {

        String query = "SELECT * FROM doctors";

        try (PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nDoctors:");
            System.out.println("------------------------------------------------------------");

            System.out.printf("| %-10s | %-20s | %-20s |%n",
                    "Doctor ID", "Name", "Specialization");

            System.out.println("------------------------------------------------------------");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int id = rs.getInt("id");
                String name = rs.getString("name");
                String specialization = rs.getString("specialization");

                System.out.printf("| %-10d | %-20s | %-20s |%n",
                        id, name, specialization);
            }

            if (!found) {
                System.out.println("No Doctors Found!");
            }

            System.out.println("------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Check doctor ID
    public boolean getDoctorById(int id) {

        String query = "SELECT id FROM doctors WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
