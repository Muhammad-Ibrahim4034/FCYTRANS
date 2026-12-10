package org.acme.dto;

public class ApiResponse {
    Object data;
    String message;
    boolean success = true;
    public Object getData() {
        return data;
    }
    public void setData(Object data) {
        this.data = data;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public boolean isSuccess() {
        return success;
    }
    public void setSuccess(boolean success) {
        this.success = success;
    }
    @Override
    public String toString() {
        return "ApiResponse [data=" + data + ", message=" + message + ", success=" + success + "]";
    }
    public ApiResponse(Object data, String message, boolean success) {
        this.data = data;
        this.message = message;
        this.success = success;
    }
} 