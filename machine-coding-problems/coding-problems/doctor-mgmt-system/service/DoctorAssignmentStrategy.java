
import DoctorSlot;
import Speciality;


public interface DoctorAssignmentStrategy {

    DoctorSlot assignDoctor(Speciality speciality);
}
