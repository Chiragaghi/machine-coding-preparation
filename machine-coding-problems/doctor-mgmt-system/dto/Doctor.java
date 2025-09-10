package dto;

import enums.Speciality;

import java.util.ArrayList;
import java.util.List;

public class Doctor {

    private String name;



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

    private Speciality speciality;

    public Doctor(String name, Speciality speciality) {
        this.name = name;
        this.speciality = speciality;
    }

}
