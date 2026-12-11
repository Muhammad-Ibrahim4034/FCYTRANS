package org.acme.dto;

public class BatchStatus {
    String batchStatus;

    public String getBatchStatus() {
        return batchStatus;
    }

    public void setBatchStatus(String batchStatus) {
        this.batchStatus = batchStatus;
    }

    public BatchStatus(String batchStatus) {
        this.batchStatus = batchStatus;
    }

    @Override
    public String toString() {
        return "BatchStatus [batchStatus=" + batchStatus + "]";
    }
    
}
