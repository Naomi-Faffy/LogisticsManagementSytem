# Shipping and Logistics Management System

A Java-based logistics management system with a modern purple/black glassmorphism UI.

## How to Run

### Option 1: Double-click
Simply double-click `run.bat`

### Option 2: Command Line
```
javac LogisticsSystem.java
java LogisticsSystem
```

## Requirements
- Java JDK 8 or higher
- Download Java: https://www.oracle.com/java/technologies/downloads/

## Features

### Customers
- Individual customers (with National ID)
- Corporate customers (with registration details)

### Vehicles
- Light vehicles (with dimension limits)
- Heavy vehicles:
  - Container Trucks
  - Open Trucks
  - Refrigerated Trucks

### Drivers
- Unique driver identification
- License tracking
- Vehicle assignment (one vehicle per driver)

### Shipments
- Status workflow: Pending → Processed → In Transit → Delivered
- Vehicle and driver assignment at dispatch

### Dispatch Center
- Process pending shipments
- Assign vehicles to shipments

## Data Storage
Data is saved automatically to `logistics_data.dat`

## Files for Submission
- LogisticsSystem.java (main application)
- run.bat (launcher script)
- README.md (this file)
