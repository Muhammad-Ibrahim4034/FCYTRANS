package org.acme.querystore.update;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class UsersUpdate 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> updateLastLogin() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                UPDATE USERS SET LAST_INVALID_LOGIN = VARCHAR_FORMAT(CURRENT TIMESTAMP + 5 HOURS , 'YYYY-MM-DD HH24:MI:SS'), 
                INVALID_ATTEMPTS = INVALID_ATTEMPTS + 1 WHERE USER_ID = ? AND BRANCH_CODE = ?;""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
