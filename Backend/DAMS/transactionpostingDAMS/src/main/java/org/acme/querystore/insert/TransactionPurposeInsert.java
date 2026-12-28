package org.acme.querystore.insert;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class TransactionPurposeInsert 
{
            
    @Inject
    Logger loggerObj;

    public Map<String, String> InsertTransactionPurpose() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                INSERT INTO TRANSACTION_PURPOSE (PURPOSE_ID, REF_NO, TRAN_NO, BRANCH_CODE, POST_DATE, OTHER_PURPOSE)
                VALUES (?, ?, ?, ?, ?, ?)""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
