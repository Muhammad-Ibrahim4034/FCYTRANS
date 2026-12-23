package org.acme.dto;

import java.util.List;

public class GetPostersResponseDTO 
{
    List<String> users;
    String message;
    String vouchertype;
    public List<String> getUsers() {
        return users;
    }
    public void setUsers(List<String> users) {
        this.users = users;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getVouchertype() {
        return vouchertype;
    }
    public void setVouchertype(String vouchertype) {
        this.vouchertype = vouchertype;
    }
    public GetPostersResponseDTO(List<String> users, String message, String vouchertype) {
        this.users = users;
        this.message = message;
        this.vouchertype = vouchertype;
    }
    @Override
    public String toString() {
        return "GetPostersResponseDTO [users=" + users + ", message=" + message + ", vouchertype=" + vouchertype + "]";
    }

    
}
