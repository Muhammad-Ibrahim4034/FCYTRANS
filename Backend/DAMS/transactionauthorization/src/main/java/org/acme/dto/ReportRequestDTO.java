package org.acme.dto;

public class ReportRequestDTO {

    private String loggedInUserID;
    private String loggedInBranchCD;
    private String dateFrom;
    private String dateTo;

    public ReportRequestDTO() {
    }

    

    public String getLoggedInUserID() {
        return loggedInUserID;
    }

    public void setLoggedInUserID(String loggedInUserID) {
        this.loggedInUserID = loggedInUserID;
    }

    public String getLoggedInBranchCD() {
        return loggedInBranchCD;
    }

    public void setLoggedInBranchCD(String loggedInBranchCD) {
        this.loggedInBranchCD = loggedInBranchCD;
    }



    public String getDateFrom() {
        return dateFrom;
    }



    public void setDateFrom(String dateFrom) {
        this.dateFrom = dateFrom;
    }



    public String getDateTo() {
        return dateTo;
    }



    public void setDateTo(String dateTo) {
        this.dateTo = dateTo;
    }



    public ReportRequestDTO(String loggedInUserID, String loggedInBranchCD, String dateFrom, String dateTo) {
        this.loggedInUserID = loggedInUserID;
        this.loggedInBranchCD = loggedInBranchCD;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }



    @Override
    public String toString() {
        return "ReportRequestDTO [loggedInUserID=" + loggedInUserID + ", loggedInBranchCD=" + loggedInBranchCD
                + ", dateFrom=" + dateFrom + ", dateTo=" + dateTo + "]";
    }

    
}