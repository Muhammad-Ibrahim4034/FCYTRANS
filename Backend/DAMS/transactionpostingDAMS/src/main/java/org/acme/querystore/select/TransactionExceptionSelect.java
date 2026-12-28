package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class TransactionExceptionSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetException() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = "SELECT E_ID, EXCEPTION_MESSAGE FROM TRANSACTION_EXCEPTION WHERE TRANSACTION_REF_NO = ?;";
     
        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
