package service;

import dto.*;
import enums.Speciality;
import service.impl.EarliestSlotStrategy;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class AppointmentManager {

    private static volatile AppointmentManager instance;

    private int currId = 0;
    private Map<String, Doctor> doctors;
    private Map<Integer, Appointment> appointments;
    private DoctorAssignmentStrategy assignmentStrategy;
    private Map<Speciality, TreeSet<LocalDateTime>> specialityToSlots;
    private Map<LocalDateTime, List<Doctor>> slotDoctorMap;
    private Map<LocalDateTime, Map<String, Slot>> availableSlots; // slotTime -> doctorName -> Slot
    
    // Thread safety locks
    private final ReentrantLock bookingLock = new ReentrantLock();
    private final Map<LocalDateTime, ReentrantLock> slotLocks = new ConcurrentHashMap<>();

    public int getCurrId() {
        return currId;
    }

    public void setCurrId(int currId) {
        this.currId = currId;
    }

    public Map<String, Doctor> getDoctors() {
        return doctors;
    }

    public void setDoctors(Map<String, Doctor> doctors) {
        this.doctors = doctors;
    }


    public Map<Integer, Appointment> getAppointments() {
        return appointments;
    }

    public void setAppointments(Map<Integer, Appointment> appointments) {
        this.appointments = appointments;
    }

    public DoctorAssignmentStrategy getAssignmentStrategy() {
        return assignmentStrategy;
    }

    public void setAssignmentStrategy(DoctorAssignmentStrategy assignmentStrategy) {
        this.assignmentStrategy = assignmentStrategy;
    }


    public Map<Speciality, TreeSet<LocalDateTime>> getSpecialityToSlots() {
        return specialityToSlots;
    }

    public void setSpecialityToSlots(Map<Speciality, TreeSet<LocalDateTime>> specialityToSlots) {
        this.specialityToSlots = specialityToSlots;
    }

    public Map<LocalDateTime, List<Doctor>> getSlotDoctorMap() {
        return slotDoctorMap;
    }

    public void setSlotDoctorMap(Map<LocalDateTime, List<Doctor>> slotDoctorMap) {
        this.slotDoctorMap = slotDoctorMap;
    }

    public Map<LocalDateTime, Map<String, Slot>> getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(Map<LocalDateTime, Map<String, Slot>> availableSlots) {
        this.availableSlots = availableSlots;
    }





    private AppointmentManager() {
        this.doctors = new ConcurrentHashMap<>();
        this.appointments = new ConcurrentHashMap<>();
        this.assignmentStrategy = new EarliestSlotStrategy();
        this.specialityToSlots = new ConcurrentHashMap<>();
        this.slotDoctorMap = new ConcurrentHashMap<>();
        this.availableSlots = new ConcurrentHashMap<>();
    }

    public static AppointmentManager getInstance() {
        if(instance == null) {
            synchronized (AppointmentManager.class) {
                if(instance == null) {
                    instance = new AppointmentManager();
                }
            }
        }
        return instance;
    }

    void addDoctor(String name, Speciality speciality) {
        if(doctors.containsKey(name)) {
            return;
        }
        Doctor doctor = new Doctor(name, speciality);
        doctors.put(name, doctor);
    }

    void addAvailability(String doctorName, LocalDateTime slot) {
        Doctor doctor = doctors.get(doctorName);
        if(doctor == null) {
            return;
        }
        
        Slot newSlot = new Slot(slot, slot.plusMinutes(30));
        
        // Store in available slots map
        availableSlots.computeIfAbsent(slot, k -> new ConcurrentHashMap<>())
            .put(doctorName, newSlot);

        specialityToSlots.computeIfAbsent(doctor.getSpeciality(), k -> new TreeSet<>()).add(slot);
        slotDoctorMap.computeIfAbsent(slot, k -> new CopyOnWriteArrayList<>()).add(doctor);
    }

    public Map<String, List<Slot>> findAvailableSlotsDoctorWiseFromSpeciality(Speciality speciality) {
        TreeSet<LocalDateTime> slots = specialityToSlots.get(speciality);
        if (slots == null || slots.isEmpty()) {
            System.out.println("No available slots for " + speciality);
            return Collections.emptyMap();
        }

        Map<String, List<Slot>> doctorWiseSlots = new HashMap<>();

        for (LocalDateTime slotTime : slots) {
            List<Doctor> doctorsForSlot = slotDoctorMap.getOrDefault(slotTime, Collections.emptyList());

            for (Doctor doctor : doctorsForSlot) {
                if (doctor.getSpeciality() == speciality) {
                    Map<String, Slot> slotsForTime = availableSlots.get(slotTime);
                    if (slotsForTime != null) {
                        Slot slot = slotsForTime.get(doctor.getName());
                        if (slot != null && !slot.isBooked()) {
                            doctorWiseSlots
                                    .computeIfAbsent(doctor.getName(), k -> new ArrayList<>())
                                    .add(slot);
                        }
                    }
                }
            }
        }

        return doctorWiseSlots;
    }

    public int bookAppointment(String patientName, Speciality speciality, LocalDateTime startTime) {
        // Get or create a lock for this specific slot to prevent double booking
        ReentrantLock slotLock = slotLocks.computeIfAbsent(startTime, k -> new ReentrantLock());
        
        slotLock.lock();
        try {
            // Find available doctor for the specific slot
            List<Doctor> availableDoctors = slotDoctorMap.get(startTime);
            if (availableDoctors == null || availableDoctors.isEmpty()) {
                System.out.println("No doctor available for slot at " + startTime);
                return -1;
            }
            
            Doctor doctor = null;
            for (Doctor d : availableDoctors) {
                if (d.getSpeciality() == speciality) {
                    doctor = d;
                    break;
                }
            }
            
            if (doctor == null) {
                System.out.println("No " + speciality + " doctor available for slot at " + startTime);
                return -1;
            }
            
            // Find the specific slot and mark it as booked (now thread-safe)
            Map<String, Slot> slotsForTime = availableSlots.get(startTime);
            if (slotsForTime == null) {
                System.out.println("Slot at " + startTime + " is not available");
                return -1;
            }
            
            Slot slotToBook = slotsForTime.get(doctor.getName());
            if (slotToBook == null || slotToBook.isBooked()) {
                System.out.println("Slot at " + startTime + " is already booked or not available");
                return -1;
            }
            
            // Atomic booking operation
            slotToBook.setBooked(true);
            
            // Thread-safe ID generation
            int appointmentId;
            bookingLock.lock();
            try {
                appointmentId = ++currId;
            } finally {
                bookingLock.unlock();
            }
            
            Appointment appointment = new Appointment(appointmentId, doctor.getName(), patientName, slotToBook);
            appointments.put(appointment.getId(), appointment);
            
            // Remove from available slots (thread-safe with ConcurrentHashMap)
            specialityToSlots.get(speciality).remove(startTime);
            slotDoctorMap.get(startTime).remove(doctor);
            
            return appointment.getId();
        } finally {
            slotLock.unlock();
        }
    }

    public void cancelAppointment(int appointmentId) {
        Appointment appointment = appointments.get(appointmentId);
        if (appointment == null) {
            System.out.println("Appointment with ID " + appointmentId + " not found");
            return;
        }
        
        LocalDateTime startTime = appointment.getSlot().getStartTime();
        ReentrantLock slotLock = slotLocks.computeIfAbsent(startTime, k -> new ReentrantLock());
        
        slotLock.lock();
        try {
            // Double-check appointment still exists (another thread might have cancelled it)
            appointment = appointments.get(appointmentId);
            if (appointment == null) {
                System.out.println("Appointment with ID " + appointmentId + " not found");
                return;
            }
            
            // Mark slot as available again
            appointment.getSlot().setBooked(false);
            
            // Add back to available slots
            Doctor doctor = doctors.get(appointment.getDoctorName());
            if (doctor != null) {
                LocalDateTime slotStartTime = appointment.getSlot().getStartTime();
                specialityToSlots.computeIfAbsent(doctor.getSpeciality(), k -> new TreeSet<>())
                    .add(slotStartTime);
                slotDoctorMap.computeIfAbsent(slotStartTime, k -> new CopyOnWriteArrayList<>())
                    .add(doctor);
                // Restore to available slots map
                availableSlots.computeIfAbsent(slotStartTime, k -> new ConcurrentHashMap<>())
                    .put(doctor.getName(), appointment.getSlot());
            }
            
            appointments.remove(appointmentId);
            System.out.println("Booking Cancelled");
        } finally {
            slotLock.unlock();
        }
    }

    public List<Appointment> getPatientAppointments(String patientName) {
        return appointments.values().stream()
            .filter(appointment -> appointment.getPatientName().equals(patientName))
            .collect(Collectors.toList());
    }

    public List<Appointment> getDoctorAppointments(String doctorName) {
        return appointments.values().stream()
            .filter(appointment -> appointment.getDoctorName().equals(doctorName))
            .collect(Collectors.toList());
    }

}
