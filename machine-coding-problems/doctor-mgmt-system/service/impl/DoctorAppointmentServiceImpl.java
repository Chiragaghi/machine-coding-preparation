package service.impl;

import dto.Doctor;
import dto.Slot;
import enums.Speciality;
import service.AppointmentManager;
import service.DoctorAppointmentService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import dto.Appointment;

public class DoctorAppointmentServiceImpl implements DoctorAppointmentService {

    AppointmentManager appointmentManager = AppointmentManager.getInstance();
   public Doctor addDoctor(String name, Speciality speciality) {
       Doctor doctor = new Doctor(name, speciality);
       appointmentManager.getDoctors().put(name, doctor);
       return doctor;
   }

   
    public void addAvailability(String name, List<Slot> availableSlots) {
        Doctor doctor = appointmentManager.getDoctors().get(name);
        if (doctor == null) {
            System.out.println("Doctor with name " + name + " not found!");
            return;
        }
        
        for (Slot slot : availableSlots) {
            LocalDateTime time = slot.getStartTime();
            
            // Add to AppointmentManager's available slots
            appointmentManager.getAvailableSlots().computeIfAbsent(time, k -> new ConcurrentHashMap<>())
                .put(name, slot);

            appointmentManager.getSpecialityToSlots()
                    .computeIfAbsent(doctor.getSpeciality(), k -> new TreeSet<>())
                    .add(time);

            appointmentManager.getSlotDoctorMap()
                .computeIfAbsent(time, k -> new CopyOnWriteArrayList<>()).add(doctor);
        }
    }

    public Map<String, List<Slot>> findAvailableSlotsDoctorWiseFromSpeciality(Speciality speciality) {
        return AppointmentManager.getInstance().findAvailableSlotsDoctorWiseFromSpeciality(speciality);
    }

    public int bookAppointment(String patientName, Speciality speciality, LocalDateTime startTime) {
        return AppointmentManager.getInstance().bookAppointment(patientName, speciality, startTime);
    }

    public void cancelAppointment(int appointmentId) {
         AppointmentManager.getInstance().cancelAppointment(appointmentId);
    }

    public List<Appointment> getPatientAppointments(String patientName) {
        return AppointmentManager.getInstance().getPatientAppointments(patientName);
    }

    public List<Appointment> getDoctorAppointments(String doctorName) {
        return AppointmentManager.getInstance().getDoctorAppointments(doctorName);
    }

}
