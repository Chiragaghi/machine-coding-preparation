import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

// Fixed import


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
