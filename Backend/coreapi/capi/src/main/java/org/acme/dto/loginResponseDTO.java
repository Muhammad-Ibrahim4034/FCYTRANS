package org.acme.dto;

public class loginResponseDTO 
{
    String userID;
    String branchCD;
    String branchDate;
    String module;
    String group;
    String right;
    String invalidAttempts;
    String lastLogin;
    String message;
    String token;
    Boolean ADStatus;
    String branchName;



    public loginResponseDTO() {
    }
    public String getUserID() {
        return userID;
    }
    public void setUserID(String userID) {
        this.userID = userID;
    }
    public String getBranchCD() {
        return branchCD;
    }
    public void setBranchCD(String branchCD) {
        this.branchCD = branchCD;
    }
    public String getBranchDate() {
        return branchDate;
    }
    public void setBranchDate(String branchDate) {
        this.branchDate = branchDate;
    }
    public String getModule() {
        return module;
    }
    public void setModule(String module) {
        this.module = module;
    }
    public String getGroup() {
        return group;
    }
    public void setGroup(String group) {
        this.group = group;
    }
    public String getRight() {
        return right;
    }
    public void setRight(String right) {
        this.right = right;
    }
    public String getInvalidAttempts() {
        return invalidAttempts;
    }
    public void setInvalidAttempts(String invalidAttempts) {
        this.invalidAttempts = invalidAttempts;
    }
    public String getLastLogin() {
        return lastLogin;
    }
    public void setLastLogin(String lastLogin) {
        this.lastLogin = lastLogin;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }
    public Boolean getADStatus() {
        return ADStatus;
    }
    public void setADStatus(Boolean aDStatus) {
        ADStatus = aDStatus;
    }
    public String getBranchName() {
        return branchName;
    }
    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
    public loginResponseDTO(String userID, String branchCD, String branchDate, String module, String group,
            String right, String invalidAttempts, String lastLogin, String message, String token, Boolean aDStatus,
            String branchName) {
        this.userID = userID;
        this.branchCD = branchCD;
        this.branchDate = branchDate;
        this.module = module;
        this.group = group;
        this.right = right;
        this.invalidAttempts = invalidAttempts;
        this.lastLogin = lastLogin;
        this.message = message;
        this.token = token;
        this.ADStatus = aDStatus;
        this.branchName = branchName;
    }
    @Override
    public String toString() {
        return "loginResponseDTO [userID=" + userID + ", branchCD=" + branchCD + ", branchDate=" + branchDate
                + ", module=" + module + ", group=" + group + ", right=" + right + ", invalidAttempts="
                + invalidAttempts + ", lastLogin=" + lastLogin + ", message=" + message + ", token=" + token
                + ", ADStatus=" + ADStatus + ", branchName=" + branchName + "]";
    }
    
}
