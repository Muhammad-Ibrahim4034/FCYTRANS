package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.acme.dto.loginRequestDTO;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class LoginQuery {

    @Inject 
    Logger loggerObj;

    public Map<String,String> getLoginDetails(loginRequestDTO loginRequestDTO){
        Map<String,String> queryMapObj=new HashMap<>();
        String query = "SELECT USER_ID, NAME, LAST_LOGGED_IN  FROM USERS u WHERE USER_ID = ? AND PASSWORD_HASH = ? AND BRANCH_CODE = ?;";
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }

    public Map<String, String> updateLastLogin(loginRequestDTO loginRequestDTO)
    {
        Map<String,String> queryMapObj = new HashMap<>();
        String query = "UPDATE USERS SET LAST_LOGGED_IN = VARCHAR_FORMAT(CURRENT TIMESTAMP + 5 HOURS , 'YYYY-MM-DD HH24:MI:SS') WHERE USER_ID = ? AND PASSWORD_HASH = ? AND BRANCH_CODE = ?;";
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }
}
