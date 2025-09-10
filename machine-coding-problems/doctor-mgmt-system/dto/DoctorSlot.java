package dto;

public class DoctorSlot {

    private String doctor;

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

    private Slot slot;


    public DoctorSlot(String doctor, Slot slot) {
        this.doctor = doctor;
        this.slot = slot;
    }

}
