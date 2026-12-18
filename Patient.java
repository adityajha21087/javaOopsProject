
package HospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.Scanner;

public class Patient {

    private Connection connection;
    private Scanner scanner;

    // Constructor
    public Patient(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Add new patient
    public void addPatient() {

        System.out.print("Enter Patient Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Patient Age: ");
        int age = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter Patient Gender: ");
        String gender = scanner.nextLine();

        String query = "INSERT INTO patients(name, age, gender) VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);

            // Number of rows inserted
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Patient Added Successfully!");
                System.out.println("Rows Affected: " + rowsAffected);
            } else {
                System.out.println("Patient Not Added!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Display all patients
    public void viewPatients() {

        String query = "SELECT * FROM patients";

        try (PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nPatients:");
            System.out.println("------------------------------------------------------");
            System.out.printf("| %-10s | %-15s | %-9s | %-15s |%n",
                    "Patient ID", "Name", "Age", "Gender");
            System.out.println("------------------------------------------------------");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int id = rs.getInt("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String gender = rs.getString("gender");

                System.out.printf("| %-10d | %-15s | %-9d | %-15s |%n",
                        id, name, age, gender);
            }

            if (!found) {
                System.out.println("No Patients Found!");
            }

            System.out.println("------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Check patient using ID
    public boolean getPatientById(int id) {

        String query = "SELECT id FROM patients WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                // true if patient exists, otherwise false
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
