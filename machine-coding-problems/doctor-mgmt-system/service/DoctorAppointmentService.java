package service;

import dto.Appointment;
import dto.Doctor;
import dto.Slot;
import enums.Speciality;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface DoctorAppointmentService {

    Doctor addDoctor(String name, Speciality speciality);

    void addAvailability(String doctor, List<Slot> availableSlots);

    Map<String, List<Slot>> findAvailableSlotsDoctorWiseFromSpeciality(Speciality speciality);

    int bookAppointment(String patientName, Speciality speciality, LocalDateTime startTime);

    void cancelAppointment(int appointmentId);

    List<Appointment> getPatientAppointments(String patientName);

    List<Appointment> getDoctorAppointments(String doctorName);

}
