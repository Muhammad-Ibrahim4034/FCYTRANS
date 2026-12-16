package org.acme.dto;

public class ChequeValidationResponseDTO 
{
    String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ChequeValidationResponseDTO(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ChequeValidationResponseDTO [message=" + message + "]";
    }

    
    
}
