package service.impl;

import dto.*;
import enums.Speciality;
import service.AppointmentManager;
import service.DoctorAssignmentStrategy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.TreeSet;

public class EarliestSlotStrategy implements DoctorAssignmentStrategy {


    @Override
    public DoctorSlot assignDoctor(Speciality speciality) {
        AppointmentManager appointmentManager = AppointmentManager.getInstance();
        TreeSet<LocalDateTime> slots = appointmentManager.getSpecialityToSlots().get(speciality);

        LocalDateTime earliestSlot = slots.first();
        List<Doctor> earliestDoctors = appointmentManager.getSlotDoctorMap().get(earliestSlot);

        if(earliestDoctors.size() == 1) {
            appointmentManager.getSpecialityToSlots().remove(speciality);
        }
        Doctor doctor = earliestDoctors.get(0);

        appointmentManager.getSlotDoctorMap().get(earliestSlot).remove(doctor);

        return new DoctorSlot(doctor.getName(), getSlotFromStartTime(earliestSlot));
    }

    private Slot getSlotFromStartTime(LocalDateTime startTime) {
        LocalDateTime endTime = startTime.plusMinutes(30);
        return new Slot(startTime, endTime);
    }


}
