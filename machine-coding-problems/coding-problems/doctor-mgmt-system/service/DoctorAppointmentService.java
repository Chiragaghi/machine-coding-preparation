import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;



public interface DoctorAppointmentService {

    Doctor addDoctor(String name, Speciality speciality);

    void addAvailability(String doctor, List<Slot> availableSlots);

    Map<String, List<Slot>> findAvailableSlotsDoctorWiseFromSpeciality(Speciality speciality);

    int bookAppointment(String patientName, Speciality speciality, LocalDateTime startTime);

    void cancelAppointment(int appointmentId);

    List<Appointment> getPatientAppointments(String patientName);

    List<Appointment> getDoctorAppointments(String doctorName);

}
