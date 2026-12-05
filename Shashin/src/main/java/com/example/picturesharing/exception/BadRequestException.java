package com.example.picturesharing.exception;

// class ini menangani kesalahan permintaan
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message){
        super(message);
    }
}
