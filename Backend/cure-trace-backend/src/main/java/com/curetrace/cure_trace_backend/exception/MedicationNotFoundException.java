package com.curetrace.cure_trace_backend.exception;

public class MedicationNotFoundException extends RuntimeException {

    public MedicationNotFoundException(String message) {
        super(message);
    }
}