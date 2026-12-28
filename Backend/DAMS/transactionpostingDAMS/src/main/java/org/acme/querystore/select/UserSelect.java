package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class UserSelect 
{
    
    @Inject
    Logger loggerObj;

    public Map<String, String> GetPostingLimit() 
    {

        Map<String, String> queryMapObj = new HashMap<>();
        
        String query = """
                    SELECT POSTING_LIMIT_DR FROM USERS WHERE USER_ID = ? AND BRANCH_CODE = ?;""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
