package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class AccountTypeSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetDrAccountLimit() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT DR_ACCOUNT_LIMIT FROM ACCOUNT_TYPE WHERE ACCOUNT_TYPE_ID = ?;""";


        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
