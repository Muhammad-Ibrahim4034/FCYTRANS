package org.acme.dto;

public class TransactionPostingResponseDTO
{
    String message;
    String ftrID;
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getFtrID() {
        return ftrID;
    }
    public void setFtrID(String ftrID) {
        this.ftrID = ftrID;
    }
    public TransactionPostingResponseDTO(String message, String ftrID) {
        this.message = message;
        this.ftrID = ftrID;
    }
    @Override
    public String toString() {
        return "TransactionPostingResponseDTO [message=" + message + ", ftrID=" + ftrID + "]";
    }

    
}
