package com.parkinglot.observer;

public class ParkingEvent {
    private ParkingEventType type;
    private Object data;

    public ParkingEvent(ParkingEventType type, Object data) {
        this.type = type;
        this.data = data;
    }

    public ParkingEventType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }
}
