import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

public class Appointment {

    private int id;
    private String doctorName;
    private String patientName;
    private Slot slot;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Slot getSlot() {
        return slot;
    }

    public void setSlot(Slot slot) {
        this.slot = slot;
    }


    public Appointment(int id, String doctorName, String patientName, Slot slot) {
        this.id = id;
        this.doctorName = doctorName;
        this.patientName = patientName;
        this.slot = slot;
    }



}
