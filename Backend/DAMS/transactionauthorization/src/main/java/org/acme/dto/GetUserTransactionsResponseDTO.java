package org.acme.dto;

import java.util.List;

public class GetUserTransactionsResponseDTO 
{
    List<String> refNos;
    String message;

    public List<String> getRefNos() {
        return refNos;
    }

    public void setRefNos(List<String> refNos) {
        this.refNos = refNos;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public GetUserTransactionsResponseDTO(List<String> refNos, String message) {
        this.refNos = refNos;
        this.message = message;
    }

    @Override
    public String toString() {
        return "GetUserTransactionsResponseDTO [refNos=" + refNos + ", message=" + message + "]";
    }

    
}
