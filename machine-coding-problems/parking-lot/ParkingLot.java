import java.util.*;

// Enums
enum VehicleType {
    CAR, BIKE, TRUCK
}

enum SpotType {
    SMALL, MEDIUM, LARGE
}

enum SpotStatus {
    AVAILABLE, OCCUPIED, MAINTENANCE
}

// Vehicle classes
abstract class Vehicle {
    protected String licensePlate;
    protected VehicleType type;
    protected SpotType requiredSpotType;
    
    public Vehicle(String licensePlate, VehicleType type, SpotType requiredSpotType) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.requiredSpotType = requiredSpotType;
    }
    
    public String getLicensePlate() { return licensePlate; }
    public VehicleType getType() { return type; }
    public SpotType getRequiredSpotType() { return requiredSpotType; }
}

class Car extends Vehicle {
    public Car(String licensePlate) {
        super(licensePlate, VehicleType.CAR, SpotType.MEDIUM);
    }
}

class Bike extends Vehicle {
    public Bike(String licensePlate) {
        super(licensePlate, VehicleType.BIKE, SpotType.SMALL);
    }
}

class Truck extends Vehicle {
    public Truck(String licensePlate) {
        super(licensePlate, VehicleType.TRUCK, SpotType.LARGE);
    }
}

// Parking Spot
class ParkingSpot {
    private String spotId;
    private SpotType type;
    private SpotStatus status;
    private Vehicle parkedVehicle;
    private int floorNumber;
    
    public ParkingSpot(String spotId, SpotType type, int floorNumber) {
        this.spotId = spotId;
        this.type = type;
        this.status = SpotStatus.AVAILABLE;
        this.floorNumber = floorNumber;
    }
    
    public boolean canPark(Vehicle vehicle) {
        return status == SpotStatus.AVAILABLE && 
               canAccommodateVehicle(vehicle);
    }
    
    private boolean canAccommodateVehicle(Vehicle vehicle) {
        switch (vehicle.getRequiredSpotType()) {
            case SMALL:
                return type == SpotType.SMALL;
            case MEDIUM:
                return type == SpotType.MEDIUM || type == SpotType.LARGE;
            case LARGE:
                return type == SpotType.LARGE;
            default:
                return false;
        }
    }
    
    public void parkVehicle(Vehicle vehicle) {
        this.parkedVehicle = vehicle;
        this.status = SpotStatus.OCCUPIED;
    }
    
    public Vehicle unparkVehicle() {
        Vehicle vehicle = this.parkedVehicle;
        this.parkedVehicle = null;
        this.status = SpotStatus.AVAILABLE;
        return vehicle;
    }
    
    // Getters
    public String getSpotId() { return spotId; }
    public SpotType getType() { return type; }
    public SpotStatus getStatus() { return status; }
    public Vehicle getParkedVehicle() { return parkedVehicle; }
    public int getFloorNumber() { return floorNumber; }
}

// Floor
class Floor {
    private int floorNumber;
    private List<ParkingSpot> spots;
    
    public Floor(int floorNumber, int smallSpots, int mediumSpots, int largeSpots) {
        this.floorNumber = floorNumber;
        this.spots = new ArrayList<>();
        
        // Create small spots
        for (int i = 0; i < smallSpots; i++) {
            spots.add(new ParkingSpot(floorNumber + "-S" + i, SpotType.SMALL, floorNumber));
        }
        
        // Create medium spots
        for (int i = 0; i < mediumSpots; i++) {
            spots.add(new ParkingSpot(floorNumber + "-M" + i, SpotType.MEDIUM, floorNumber));
        }
        
        // Create large spots
        for (int i = 0; i < largeSpots; i++) {
            spots.add(new ParkingSpot(floorNumber + "-L" + i, SpotType.LARGE, floorNumber));
        }
    }
    
    public List<ParkingSpot> getAvailableSpots(VehicleType vehicleType) {
        SpotType requiredType = getRequiredSpotType(vehicleType);
        return spots.stream()
                .filter(spot -> spot.getStatus() == SpotStatus.AVAILABLE)
                .filter(spot -> canAccommodate(spot.getType(), requiredType))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    private SpotType getRequiredSpotType(VehicleType vehicleType) {
        switch (vehicleType) {
            case BIKE: return SpotType.SMALL;
            case CAR: return SpotType.MEDIUM;
            case TRUCK: return SpotType.LARGE;
            default: return SpotType.SMALL;
        }
    }
    
    private boolean canAccommodate(SpotType spotType, SpotType requiredType) {
        switch (requiredType) {
            case SMALL:
                return spotType == SpotType.SMALL;
            case MEDIUM:
                return spotType == SpotType.MEDIUM || spotType == SpotType.LARGE;
            case LARGE:
                return spotType == SpotType.LARGE;
            default:
                return false;
        }
    }
    
    public int getFloorNumber() { return floorNumber; }
    public List<ParkingSpot> getAllSpots() { return spots; }
}

// Parking Ticket
class ParkingTicket {
    private String ticketId;
    private String spotId;
    private String vehicleLicensePlate;
    private long entryTime;
    private int floorNumber;
    
    public ParkingTicket(String spotId, String vehicleLicensePlate, int floorNumber) {
        this.ticketId = UUID.randomUUID().toString();
        this.spotId = spotId;
        this.vehicleLicensePlate = vehicleLicensePlate;
        this.entryTime = System.currentTimeMillis();
        this.floorNumber = floorNumber;
    }
    
    // Getters
    public String getTicketId() { return ticketId; }
    public String getSpotId() { return spotId; }
    public String getVehicleLicensePlate() { return vehicleLicensePlate; }
    public long getEntryTime() { return entryTime; }
    public int getFloorNumber() { return floorNumber; }
}

// Vehicle Factory
class VehicleFactory {
    public static Vehicle createVehicle(VehicleType type, String licensePlate) {
        switch (type) {
            case CAR:
                return new Car(licensePlate);
            case BIKE:
                return new Bike(licensePlate);
            case TRUCK:
                return new Truck(licensePlate);
            default:
                throw new IllegalArgumentException("Invalid vehicle type");
        }
    }
}

// Parking Strategy Interface
interface ParkingStrategy {
    ParkingSpot findSpot(List<Floor> floors, VehicleType vehicleType);
}

// Nearest Spot Strategy
class NearestSpotStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot findSpot(List<Floor> floors, VehicleType vehicleType) {
        for (Floor floor : floors) {
            List<ParkingSpot> availableSpots = floor.getAvailableSpots(vehicleType);
            if (!availableSpots.isEmpty()) {
                return availableSpots.get(0); // Return first available spot
            }
        }
        return null;
    }
}

// Main Parking Lot Manager (Singleton)
class ParkingLotManager {
    private static volatile ParkingLotManager instance;
    private List<Floor> floors;
    private Map<String, ParkingTicket> activeTickets;
    private ParkingStrategy parkingStrategy;
    
    private ParkingLotManager() {
        this.floors = new ArrayList<>();
        this.activeTickets = new HashMap<>();
        this.parkingStrategy = new NearestSpotStrategy();
    }
    
    public static ParkingLotManager getInstance() {
        if (instance == null) {
            synchronized (ParkingLotManager.class) {
                if (instance == null) {
                    instance = new ParkingLotManager();
                }
            }
        }
        return instance;
    }
    
    public void initializeParkingLot(int floors, int smallSpotsPerFloor, 
                                   int mediumSpotsPerFloor, int largeSpotsPerFloor) {
        for (int i = 1; i <= floors; i++) {
            this.floors.add(new Floor(i, smallSpotsPerFloor, mediumSpotsPerFloor, largeSpotsPerFloor));
        }
        System.out.println("Parking lot initialized with " + floors + " floors");
    }
    
    public String parkVehicle(VehicleType vehicleType, String licensePlate) {
        Vehicle vehicle = VehicleFactory.createVehicle(vehicleType, licensePlate);
        ParkingSpot spot = parkingStrategy.findSpot(floors, vehicleType);
        
        if (spot == null) {
            return "PARKING_FULL";
        }
        
        spot.parkVehicle(vehicle);
        ParkingTicket ticket = new ParkingTicket(spot.getSpotId(), licensePlate, spot.getFloorNumber());
        activeTickets.put(ticket.getTicketId(), ticket);
        
        System.out.println("Vehicle " + licensePlate + " parked at spot " + spot.getSpotId() + 
                          " on floor " + spot.getFloorNumber());
        return ticket.getTicketId();
    }
    
    public boolean unparkVehicle(String ticketId) {
        ParkingTicket ticket = activeTickets.get(ticketId);
        if (ticket == null) {
            System.out.println("Invalid ticket ID");
            return false;
        }
        
        // Find the spot and unpark
        for (Floor floor : floors) {
            for (ParkingSpot spot : floor.getAllSpots()) {
                if (spot.getSpotId().equals(ticket.getSpotId())) {
                    Vehicle vehicle = spot.unparkVehicle();
                    activeTickets.remove(ticketId);
                    
                    long duration = System.currentTimeMillis() - ticket.getEntryTime();
                    System.out.println("Vehicle " + vehicle.getLicensePlate() + 
                                      " unparked from spot " + spot.getSpotId() + 
                                      " after " + (duration / 1000) + " seconds");
                    return true;
                }
            }
        }
        return false;
    }
    
    public int getAvailableSpots(VehicleType vehicleType) {
        int count = 0;
        for (Floor floor : floors) {
            count += floor.getAvailableSpots(vehicleType).size();
        }
        return count;
    }
    
    public int getTotalSpots() {
        int count = 0;
        for (Floor floor : floors) {
            count += floor.getAllSpots().size();
        }
        return count;
    }
    
    public void displayStatus() {
        System.out.println("\n=== Parking Lot Status ===");
        for (Floor floor : floors) {
            int available = floor.getAvailableSpots(VehicleType.CAR).size() + 
                          floor.getAvailableSpots(VehicleType.BIKE).size() + 
                          floor.getAvailableSpots(VehicleType.TRUCK).size();
            int total = floor.getAllSpots().size();
            System.out.println("Floor " + floor.getFloorNumber() + ": " + 
                             available + "/" + total + " spots available");
        }
        System.out.println("Active tickets: " + activeTickets.size());
    }
}

// Main class for testing
public class ParkingLot {
    public static void main(String[] args) {
        ParkingLotManager manager = ParkingLotManager.getInstance();
        
        // Initialize parking lot: 3 floors, 10 small, 10 medium, 5 large spots per floor
        manager.initializeParkingLot(3, 10, 10, 5);
        
        // Park some vehicles
        String ticket1 = manager.parkVehicle(VehicleType.CAR, "ABC123");
        String ticket2 = manager.parkVehicle(VehicleType.BIKE, "XYZ789");
        String ticket3 = manager.parkVehicle(VehicleType.TRUCK, "DEF456");
        
        manager.displayStatus();
        
        // Unpark a vehicle
        manager.unparkVehicle(ticket1);
        
        manager.displayStatus();
        
        // Check available spots
        System.out.println("Available car spots: " + manager.getAvailableSpots(VehicleType.CAR));
        System.out.println("Available bike spots: " + manager.getAvailableSpots(VehicleType.BIKE));
        System.out.println("Available truck spots: " + manager.getAvailableSpots(VehicleType.TRUCK));
    }
}
