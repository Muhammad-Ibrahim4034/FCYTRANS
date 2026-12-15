package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class UserQuery {
    @Inject
    Logger loggerObj;

    public Map<String, String> CheckUser()
    {
        Map<String,String> queryMapObj = new HashMap<>();
        String query = "SELECT USER_ID FROM USERS WHERE USER_ID = ? AND PASSWORD_HASH = ? AND BRANCH_CODE = ?";
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }

}
