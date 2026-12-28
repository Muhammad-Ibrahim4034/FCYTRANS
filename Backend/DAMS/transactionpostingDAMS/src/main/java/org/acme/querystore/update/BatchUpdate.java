package org.acme.querystore.update;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class BatchUpdate 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> UpdateBatchBalance() 
    {

        Map<String, String> queryMapObj = new HashMap<>();


        String query = """
                UPDATE BATCH SET DR_AMOUNT = DR_AMOUNT + ?, CR_AMOUNT = CR_AMOUNT + ?
                WHERE BATCH_ID = ? AND USER_ID = ? AND BRANCH_CODE = ? AND BATCH_STATUS = 'OPEN';""";
                
        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
