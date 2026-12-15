package org.acme.dto;

import org.acme.utils.ResponseParam;
import org.acme.utils.Table;

public class BatchResponseDTO {


    @Table(column = "BATCH_ID")
    @ResponseParam(name = "batchID")
    String batchID;

    String message;
    
    public String getBatchID() {
        return batchID;
    }
    public void setBatchID(String batchID) {
        this.batchID = batchID;
    }

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public BatchResponseDTO(String batchID, String message) {
        this.batchID = batchID;
        this.message = message;
    }
    @Override
    public String toString() {
        return "BatchOpenResponseDTO [batchID=" + batchID + ", message=" + message + "]";
    }
    
}
