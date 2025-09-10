package dto;

public class Appointment {

    private int id;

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

    private String doctorName;

    public Appointment(int id, String doctorName, String patientName, Slot slot) {
        this.id = id;
        this.doctorName = doctorName;
        this.patientName = patientName;
        this.slot = slot;
    }

    private String patientName;
    private Slot slot;

}
