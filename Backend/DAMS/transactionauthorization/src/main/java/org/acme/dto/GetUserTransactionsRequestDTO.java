package org.acme.dto;

public class GetUserTransactionsRequestDTO 
{
    String posterID;
    public String getPosterID() {
        return posterID;
    }
    public void setPosterID(String posterID) {
        this.posterID = posterID;
    }
    
    public GetUserTransactionsRequestDTO(String posterID) {
        this.posterID = posterID;
    }
    @Override
    public String toString() {
        return "GetUserTransactionsRequestDTO [posterID=" + posterID + "]";
    }
}
