import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

/**
 * Simplified Doctor Management System
 * Consolidated version for easy IDE recognition
 */
public class SimpleDoctorSystem {
    
    public static void main(String[] args) {
        System.out.println("=== Simplified Doctor Management System ===");
        System.out.println("This is a simplified version for IDE compatibility.");
        System.out.println("The full system is available in the subdirectories.");
        System.out.println();
        System.out.println("Features:");
        System.out.println("- Doctor registration");
        System.out.println("- Appointment booking");
        System.out.println("- Slot management");
        System.out.println("- Patient management");
        System.out.println();
        System.out.println("To run the full system, use the terminal:");
        System.out.println("cd doctor-mgmt-system");
        System.out.println("javac *.java dto/*.java enums/*.java service/*.java service/impl/*.java");
        System.out.println("java -cp .:dto:enums:service:service/impl DoctorAppointmentSystem");
    }
}
