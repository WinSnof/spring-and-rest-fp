package com.service.hotel.exception;

public class RoomAlreadyBookedException extends RuntimeException {
    public RoomAlreadyBookedException(String s) {
        super(s);
    }
}
