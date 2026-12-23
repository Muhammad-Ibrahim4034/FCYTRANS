package org.acme.dto;

public class UserInfoDto {
    String loginId;
    String branchCode;
    int role;
    String lastLoggedInDate;
    String currentLoggedInDate;
    public String getLoginId() {
        return loginId;
    }
    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }
    public String getBranchCode() {
        return branchCode;
    }
    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }
    public int getRole() {
        return role;
    }
    public void setRole(int role) {
        this.role = role;
    }
    public String getLastLoggedInDate() {
        return lastLoggedInDate;
    }
    public void setLastLoggedInDate(String lastLoggedInDate) {
        this.lastLoggedInDate = lastLoggedInDate;
    }
    public String getCurrentLoggedInDate() {
        return currentLoggedInDate;
    }
    public void setCurrentLoggedInDate(String currentLoggedInDate) {
        this.currentLoggedInDate = currentLoggedInDate;
    }
    public UserInfoDto(String loginId, String branchCode, int role, String lastLoggedInDate,
            String currentLoggedInDate) {
        this.loginId = loginId;
        this.branchCode = branchCode;
        this.role = role;
        this.lastLoggedInDate = lastLoggedInDate;
        this.currentLoggedInDate = currentLoggedInDate;
    }
    @Override
    public String toString() {
        return "UserInfoDto [loginId=" + loginId + ", branchCode=" + branchCode + ", role=" + role
                + ", lastLoggedInDate=" + lastLoggedInDate + ", currentLoggedInDate=" + currentLoggedInDate + "]";
    }
    
    
}