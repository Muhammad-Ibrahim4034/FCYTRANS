package org.acme.dto;

public class TransactionPostingResponseDTO
{
    String message;
    String popupmessage;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPopupmessage() {
        return popupmessage;
    }

    public void setPopupmessage(String popupmessage) {
        this.popupmessage = popupmessage;
    }

    public TransactionPostingResponseDTO(String message, String popupmessage) {
        this.message = message;
        this.popupmessage = popupmessage;
    }

    @Override
    public String toString() {
        return "TransactionPostingResponseDTO [message=" + message + ", popupmessage=" + popupmessage + "]";
    }

    
    
}
