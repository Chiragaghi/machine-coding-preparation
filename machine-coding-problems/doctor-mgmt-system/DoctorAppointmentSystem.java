import dto.Appointment;
import dto.Slot;
import enums.Speciality;
import service.DoctorAppointmentService;
import service.impl.DoctorAppointmentServiceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public class DoctorAppointmentSystem {

    public static void main(String[] args) {
        DoctorAppointmentService service = new DoctorAppointmentServiceImpl();
        
        // Test Case 1: Register Doctor (Dr. Steph, Cardiologist)
        System.out.println("=== Test Case 1: Register Doctor ===");
        service.addDoctor("Dr. Steph", Speciality.CARDIOLOGIST);
        System.out.println("Doctor Dr. Steph registered as CARDIOLOGIST");
        
        // Test Case 2: Mark Doctor Availability
        System.out.println("\n=== Test Case 2: Mark Doctor Availability ===");
        LocalDate today = LocalDate.now();
        LocalDateTime slot1 = LocalDateTime.of(today, LocalTime.of(9, 30));
        LocalDateTime slot2 = LocalDateTime.of(today, LocalTime.of(12, 30));
        LocalDateTime slot3 = LocalDateTime.of(today, LocalTime.of(16, 0));
        
        service.addAvailability("Dr. Steph", java.util.Arrays.asList(
            new Slot(slot1, slot1.plusMinutes(30)),
            new Slot(slot2, slot2.plusMinutes(30)),
            new Slot(slot3, slot3.plusMinutes(30))
        ));
        System.out.println("Mark Doctor Availability Mr Steph 9:30-10:00, 12:30-13:00, 16:00-16:30");
        
        // Test Case 3: Show Availability By Specialist
        System.out.println("\n=== Test Case 3: Show Availability By Specialist ===");
        Map<String, List<Slot>> availableSlots = service.findAvailableSlotsDoctorWiseFromSpeciality(Speciality.CARDIOLOGIST);
        System.out.println("Show Availability By Specialist: Cardiologist");
        for (Map.Entry<String, List<Slot>> entry : availableSlots.entrySet()) {
            for (Slot slot : entry.getValue()) {
                System.out.println(entry.getKey() + ": (" + 
                    slot.getStartTime().toLocalTime() + "-" + 
                    slot.getEndTime().toLocalTime() + ")");
            }
        }
        
        // Test Case 4: Book Appointment
        System.out.println("\n=== Test Case 4: Book Appointment ===");
        int appointmentId = service.bookAppointment("A", Speciality.CARDIOLOGIST, slot1);
        System.out.println("Book Appointment: (A, Dr.Steph, 9:30)");
        System.out.println("Booking id: " + appointmentId);
        
        // Test Case 5: Show Availability After Booking
        System.out.println("\n=== Test Case 5: Show Availability After Booking ===");
        availableSlots = service.findAvailableSlotsDoctorWiseFromSpeciality(Speciality.CARDIOLOGIST);
        System.out.println("Show Availability By Specialist: Cardiologist");
        for (Map.Entry<String, List<Slot>> entry : availableSlots.entrySet()) {
            for (Slot slot : entry.getValue()) {
                System.out.println(entry.getKey() + ": (" + 
                    slot.getStartTime().toLocalTime() + "-" + 
                    slot.getEndTime().toLocalTime() + ")");
            }
        }
        
        // Test Case 6: Cancel Booking
        System.out.println("\n=== Test Case 6: Cancel Booking ===");
        System.out.println("Cancel Booking: " + appointmentId);
        service.cancelAppointment(appointmentId);
        
        // Test Case 7: Show Availability After Cancellation
        System.out.println("\n=== Test Case 7: Show Availability After Cancellation ===");
        availableSlots = service.findAvailableSlotsDoctorWiseFromSpeciality(Speciality.CARDIOLOGIST);
        System.out.println("Show Availability By Specialist: Cardiologist");
        for (Map.Entry<String, List<Slot>> entry : availableSlots.entrySet()) {
            for (Slot slot : entry.getValue()) {
                System.out.println(entry.getKey() + ": (" + 
                    slot.getStartTime().toLocalTime() + "-" + 
                    slot.getEndTime().toLocalTime() + ")");
            }
        }
        
        // Additional Test: View Appointments
        System.out.println("\n=== Additional Test: View Appointments ===");
        List<Appointment> patientAppointments = service.getPatientAppointments("A");
        System.out.println("Patient A appointments: " + patientAppointments.size());
        
        List<Appointment> doctorAppointments = service.getDoctorAppointments("Dr. Steph");
        System.out.println("Dr. Steph appointments: " + doctorAppointments.size());
    }
}
