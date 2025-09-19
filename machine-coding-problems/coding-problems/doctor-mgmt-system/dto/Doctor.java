import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;



public class Doctor {

    private String name;
    private Speciality speciality;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Speciality getSpeciality() {
        return speciality;
    }

    public void setSpeciality(Speciality speciality) {
        this.speciality = speciality;
    }


    public Doctor(String name, Speciality speciality) {
        this.name = name;
        this.speciality = speciality;
    }

}
