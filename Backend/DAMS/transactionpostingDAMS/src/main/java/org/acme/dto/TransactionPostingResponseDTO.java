package org.acme.dto;

public class TransactionPostingResponseDTO
{
    String message;
    String popupmessage;
    String expCode;
    String exp;
    String action;
    String refNo;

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

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    public TransactionPostingResponseDTO(String message, String popupmessage, String expCode, String exp, String action,
            String refNo) {
        this.message = message;
        this.popupmessage = popupmessage;
        this.expCode = expCode;
        this.exp = exp;
        this.action = action;
        this.refNo = refNo;
    }

    @Override
    public String toString() {
        return "TransactionPostingResponseDTO [message=" + message + ", popupmessage=" + popupmessage + ", expCode="
                + expCode + ", exp=" + exp + ", action=" + action + ", refNo=" + refNo + "]";
    }

    
    
}
