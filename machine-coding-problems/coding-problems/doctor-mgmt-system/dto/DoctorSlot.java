import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

public class DoctorSlot {

    private String doctor;
    private Slot slot;


    public Slot getSlot() {
        return slot;
    }

    public void setSlot(Slot slot) {
        this.slot = slot;
    }

    public String getDoctor() {
        return doctor;
    }

    public void setDoctor(String doctor) {
        this.doctor = doctor;
    }



    public DoctorSlot(String doctor, Slot slot) {
        this.doctor = doctor;
        this.slot = slot;
    }

}
