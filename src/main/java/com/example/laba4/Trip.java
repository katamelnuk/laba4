package com.example.laba4;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import java.time.LocalTime;

public class Trip {
    private final StringProperty routeNumber;
    private final StringProperty destination;
    private final LocalTime arrivalTime;

    public Trip(String routeNumber, String destination, LocalTime arrivalTime) {
        this.routeNumber = new SimpleStringProperty(routeNumber);
        this.destination = new SimpleStringProperty(destination);
        this.arrivalTime = arrivalTime;
    }

    public StringProperty routeNumberProperty() {
        return routeNumber;
    }

    public StringProperty destinationProperty() {
        return destination;
    }

    public String getRouteNumber() {
        return routeNumber.get();
    }

    public String getDestination() {
        return destination.get();
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public String getTimeString() {
        return arrivalTime.toString();
    }
}