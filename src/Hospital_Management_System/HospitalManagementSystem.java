package Hospital_Management_System;

import javax.management.Query;
import java.sql.*;
import java.util.Scanner;

import static java.lang.Class.forName;

public class HospitalManagementSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hospitaldata";
    private static final String username = "root";
    private static final String password = "snehamysql8090";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");


        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
        Scanner scanner = new Scanner(System.in);

        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            Patient patient = new Patient(connection, scanner);
            Doctor doctor = new Doctor(connection);
            while (true) {
                System.out.println("HOSPITAL MANAGEMENT SYSTEM");
                System.out.println("1.Add Patient");
                System.out.println("2.View Patients");
                System.out.println("3.View Doctors");
                System.out.println("4.Book Appointments");
                System.out.println("5.Exit!!!");
                System.out.println("Enter Your Choice: ");

                int choice = scanner.nextInt();
                switch (choice) {
                    case 1:
                        patient.addPatient();
                        //add patient
                    case 2:
                        patient.viewPatients();
                        //view patients
                    case 3:
                        doctor.viewDoctors();
                        //view doctors
                        System.out.println();
                    case 4:
                        bookAppointment(patient,doctor,connection,scanner);
                        //book appointments
                        System.out.println();
                    case 5:
                        System.out.println("THANK YOU FOR USING HOSPITAL MANAGEMENT SYSTEM!!");
                        return;

                    default: {
                        System.out.println("Enter Valid Choice!!!");
                    }
                }
            }


        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void bookAppointment(Patient patient, Doctor doctor, Connection connection, Scanner scanner) {
        System.out.println("Enter patient id: ");
        int patientId = scanner.nextInt();

        System.out.println("Enter doctor id: ");
        int doctorId = scanner.nextInt();

        System.out.println("Enter Appointment Date (YYYY-MM-DD)");
        String appointmentDate = scanner.next();

        if (patient.getPatientById(patientId) && doctor.getDoctorById(doctorId)) {
            if (checkDoctorAvailability(doctorId,appointmentDate,connection)) {
                String appointmentQuery = "INSERT INTO appointments(patient_id,doctor_id,appointment_date )VALUES(?,?,?)";
                try {
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1, patientId);
                    preparedStatement.setInt(2, doctorId);
                    preparedStatement.setString(3, appointmentDate);
                    int rowsaffected = preparedStatement.executeUpdate();
                    if (rowsaffected > 0) {
                        System.out.println("Appointement Booked!!!");
                    } else {
                        System.out.println("Failed To Book Appointement!!!");
                    }


                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }

            } else {
                System.out.println("Doctor not available on this date!!");
            }

        } else {
            System.out.println("Either Doctor or Patient doesnt exist!!!");
        }
    }

    public static boolean checkDoctorAvailability(int doctorId, String appointmentDate,Connection connection) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1,doctorId);
            preparedStatement.setString(2,appointmentDate);
            ResultSet resultSet= preparedStatement.executeQuery();
            if(resultSet.next()){
                int count= resultSet.getInt(1);
                if(count==0){
                    return true;
                }else{
                    return false;
                }

            }


        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}