package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class BatchSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetBatchID() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
            SELECT BATCH_ID
            FROM FCYTRANSACTION.BATCH
            WHERE USER_ID = ?
            AND BRANCH_CODE = ?
            AND BATCH_DATE = CURRENT DATE
            AND BATCH_STATUS = ?
            """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetCRDR() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = "SELECT DR_AMOUNT, CR_AMOUNT  FROM BATCH WHERE USER_ID = ? AND BATCH_DATE = CURRENT DATE AND BATCH_STATUS = 'OPEN' ORDER BY BATCH_ID DESC FETCH FIRST 1 ROW ONLY;";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
