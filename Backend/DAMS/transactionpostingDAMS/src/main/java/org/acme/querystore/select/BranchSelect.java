package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class BranchSelect 
{
    
    @Inject
    Logger loggerObj;

    public Map<String, String> GetAD() 
    {

        Map<String, String> queryMapObj = new HashMap<>();
        String query = """
                SELECT BRANCH_AD FROM BRANCH WHERE BRANCH_CODE = ?;
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetBranchLimitDR() 
    {

        Map<String, String> queryMapObj = new HashMap<>();
        
        String query = "SELECT BRANCH_LIMIT_DR, BRANCH_TRANSACTION_LIMIT_DR FROM BRANCH WHERE BRANCH_CODE = ?;";


        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
