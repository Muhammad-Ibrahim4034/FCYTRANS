package org.acme.dto;

public class GetAuthExceptionResponseDTO 
{
    String Exception;
    String message;
    public String getException() {
        return Exception;
    }
    public void setException(String exception) {
        Exception = exception;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public GetAuthExceptionResponseDTO(String exception, String message) {
        Exception = exception;
        this.message = message;
    }
    @Override
    public String toString() {
        return "GetAuthExceptionResponseDTO [Exception=" + Exception + ", message=" + message + "]";
    }
    
    
}
