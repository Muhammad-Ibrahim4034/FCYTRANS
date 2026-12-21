package org.acme.exceptions;

public class TransactionPostingException extends RuntimeException {

    public TransactionPostingException(String message, Throwable cause) {
        super(message, cause);
    }
    public TransactionPostingException(String message) {
        super(message);
    }
}