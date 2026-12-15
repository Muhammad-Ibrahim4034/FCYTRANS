package org.acme.dto;

public class AccountNo 
{
    String message;
    Boolean accStatus;
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public Boolean getAccStatus() {
        return accStatus;
    }
    public void setAccStatus(Boolean accStatus) {
        this.accStatus = accStatus;
    }
    public AccountNo(String message, Boolean accStatus) {
        this.message = message;
        this.accStatus = accStatus;
    }
    @Override
    public String toString() {
        return "AccountNo [message=" + message + ", accStatus=" + accStatus + "]";
    }
    
}
