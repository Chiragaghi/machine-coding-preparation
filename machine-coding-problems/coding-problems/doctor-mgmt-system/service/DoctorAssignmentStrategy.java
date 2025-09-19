import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;



public interface DoctorAssignmentStrategy {

    DoctorSlot assignDoctor(Speciality speciality);
}
