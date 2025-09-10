# Parking Lot System

## Problem Statement
Design a parking lot system that can:
- Park different types of vehicles (Car, Bike, Truck)
- Assign appropriate parking spots based on vehicle size
- Handle parking and unparking operations
- Track available spots
- Support multiple floors

## Requirements
1. **Vehicle Types**: Car, Bike, Truck with different sizes
2. **Parking Spots**: Different sizes (Small, Medium, Large)
3. **Multiple Floors**: Support for multiple floors
4. **Parking Operations**: Park and unpark vehicles
5. **Spot Assignment**: Assign nearest available spot
6. **Status Tracking**: Track occupied and available spots

## Design Patterns Used
- **Factory Pattern**: Create different vehicle types
- **Strategy Pattern**: Different parking strategies
- **Observer Pattern**: Notify when spots become available
- **Singleton Pattern**: Single parking lot manager

## Classes Design
```
ParkingLot
├── Floor
│   ├── ParkingSpot
│   └── SpotType (SMALL, MEDIUM, LARGE)
├── Vehicle
│   ├── Car
│   ├── Bike
│   └── Truck
├── ParkingLotManager (Singleton)
├── ParkingStrategy
└── SpotAssignmentStrategy
```

## Key Methods
- `parkVehicle(Vehicle vehicle) -> String`
- `unparkVehicle(String ticketId) -> boolean`
- `getAvailableSpots(VehicleType type) -> int`
- `getOccupiedSpots() -> int`
