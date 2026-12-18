
package HospitalManagementSystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.Scanner;

public class HospitalManagementSystem {

  private static final String url =
          "jdbc:mysql://localhost:3306/hospital";

  private static final String username = "root";
  private static final String password = "sonujha@21o8";

  public static void main(String[] args) {

    try {
      // JDBC driver load karna
      Class.forName("com.mysql.cj.jdbc.Driver");

      // Database connection aur Scanner
      try (
              Connection connection =
                      DriverManager.getConnection(url, username, password);

              Scanner scanner = new Scanner(System.in)
      ) {

        System.out.println("Database Connected Successfully!");

        Patient patient = new Patient(connection, scanner);
        Doctors doctor = new Doctors(connection);

        while (true) {

          System.out.println("\n===== HOSPITAL MANAGEMENT SYSTEM =====");
          System.out.println("1. Add Patient");
          System.out.println("2. View Patients");
          System.out.println("3. View Doctors");
          System.out.println("4. Book Appointment");
          System.out.println("5. Exit");

          System.out.print("Enter your choice: ");
          int choice = scanner.nextInt();
          scanner.nextLine();

          switch (choice) {

            case 1:
              patient.addPatient();
              break;

            case 2:
              patient.viewPatients();
              break;

            case 3:
              doctor.viewDoctors();
              break;

            case 4:
              bookAppointment(
                      patient, doctor, connection, scanner
              );
              break;

            case 5:
              System.out.println("Thank You!");
              return;

            default:
              System.out.println("Invalid Choice!");
          }
        }
      }

    } catch (ClassNotFoundException e) {
      System.out.println("JDBC Driver Not Found!");
    } catch (SQLException e) {
      System.out.println("Database Error: " + e.getMessage());
    }
  }


  // Book appointment method
  public static void bookAppointment(
          Patient patient,
          Doctors doctor,
          Connection connection,
          Scanner scanner) {

    System.out.print("Enter Patient ID: ");
    int patientId = scanner.nextInt();

    System.out.print("Enter Doctor ID: ");
    int doctorId = scanner.nextInt();

    scanner.nextLine();

    System.out.print("Enter Appointment Date (YYYY-MM-DD): ");
    String appointmentDate = scanner.nextLine();

    try {

      // Check patient exists or not
      if (!patient.getPatientById(patientId)) {
        System.out.println("Patient Not Found!");
        return;
      }

      // Check doctor exists or not
      if (!doctor.getDoctorById(doctorId)) {
        System.out.println("Doctor Not Found!");
        return;
      }

      // Check doctor and patient availability
      if (!checkDoctorAvailability(
              patientId, doctorId, appointmentDate, connection)) {

        System.out.println("Doctor or Patient is Not Available!");
        return;
      }

      // Insert appointment into database
      String query = "INSERT INTO appointment " +
              "(patient_id, doctor_id, appointment_date) " +
              "VALUES (?, ?, ?)";

      try (PreparedStatement ps =
                   connection.prepareStatement(query)) {

        ps.setInt(1, patientId);
        ps.setInt(2, doctorId);
        ps.setDate(3, Date.valueOf(appointmentDate));

        // Store affected rows
        int rowsAffected = ps.executeUpdate();

        if (rowsAffected > 0) {
          System.out.println("Appointment Booked Successfully!");
          System.out.println("Rows Affected: " + rowsAffected);
        } else {
          System.out.println("Appointment Booking Failed!");
        }
      }

    } catch (SQLException | IllegalArgumentException e) {
      System.out.println("Error: " + e.getMessage());
    }
  }


  // Check doctor and patient availability
  public static boolean checkDoctorAvailability(
          int patientId,
          int doctorId,
          String appointmentDate,
          Connection connection) {

    String query = "SELECT COUNT(*) FROM appointment " +
            "WHERE (doctor_id = ? OR patient_id = ?) " +
            "AND appointment_date = ?";

    try (PreparedStatement ps =
                 connection.prepareStatement(query)) {

      // Set doctor ID
      ps.setInt(1, doctorId);

      // Set patient ID
      ps.setInt(2, patientId);

      // Set appointment date
      ps.setDate(3, Date.valueOf(appointmentDate));

      try (ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {

          int count = rs.getInt(1);

          // Zero means both are available
          return count == 0;
        }
      }

    } catch (SQLException | IllegalArgumentException e) {
      System.out.println(
              "Availability Check Error: " + e.getMessage()
      );
    }

    return false;
  }
}
