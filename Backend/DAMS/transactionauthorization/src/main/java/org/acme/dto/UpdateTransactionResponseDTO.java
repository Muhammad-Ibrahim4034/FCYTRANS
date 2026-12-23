package org.acme.dto;

public class UpdateTransactionResponseDTO {

    private int updatedRecords;
    private String message;

    public UpdateTransactionResponseDTO() {
    }

    public UpdateTransactionResponseDTO(int updatedRecords, String message) {
        this.updatedRecords = updatedRecords;
        this.message = message;
    }

    public int getUpdatedRecords() {
        return updatedRecords;
    }

    public void setUpdatedRecords(int updatedRecords) {
        this.updatedRecords = updatedRecords;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}