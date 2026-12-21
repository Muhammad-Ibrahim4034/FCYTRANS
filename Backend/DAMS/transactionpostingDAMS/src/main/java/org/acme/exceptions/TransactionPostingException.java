package org.acme.exceptions;

public class TransactionPostingException extends RuntimeException {

    public TransactionPostingException(String message) {
        super(message);
    }
}