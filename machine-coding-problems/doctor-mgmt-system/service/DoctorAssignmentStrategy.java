package service;

import dto.DoctorSlot;
import enums.Speciality;


public interface DoctorAssignmentStrategy {

    DoctorSlot assignDoctor(Speciality speciality);
}
