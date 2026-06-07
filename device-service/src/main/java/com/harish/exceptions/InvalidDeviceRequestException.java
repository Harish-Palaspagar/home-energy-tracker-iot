package com.harish.exceptions;

public class InvalidDeviceRequestException extends RuntimeException {

    public InvalidDeviceRequestException(String message) {
        super(message);
    }

}
