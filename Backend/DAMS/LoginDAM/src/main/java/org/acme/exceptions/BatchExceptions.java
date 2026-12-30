package org.acme.exceptions;

public class BatchExceptions extends RuntimeException {

    public BatchExceptions(String message) {
        super(message);
    }

    public BatchExceptions(String message, Exception e) {
        super(message, e);
    }
}

