package org.acme.dto;

public class TransactionExceptionResponseDTO 
{
    String message;
    String popupmessage;
    String expCode;
    String exp;
    String action;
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
    public String getExpCode() {
        return expCode;
    }
    public void setExpCode(String expCode) {
        this.expCode = expCode;
    }
    public String getExp() {
        return exp;
    }
    public void setExp(String exp) {
        this.exp = exp;
    }
    public String getAction() {
        return action;
    }
    public void setAction(String action) {
        this.action = action;
    }
    public TransactionExceptionResponseDTO(String message, String popupmessage, String expCode, String exp,
            String action) {
        this.message = message;
        this.popupmessage = popupmessage;
        this.expCode = expCode;
        this.exp = exp;
        this.action = action;
    }
    @Override
    public String toString() {
        return "TransactionExceptionResponseDTO [message=" + message + ", popupmessage=" + popupmessage + ", expCode="
                + expCode + ", exp=" + exp + ", action=" + action + "]";
    }

    
}
