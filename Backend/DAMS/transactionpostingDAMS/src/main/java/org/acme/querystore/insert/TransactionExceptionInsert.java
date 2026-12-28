package org.acme.querystore.insert;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class TransactionExceptionInsert 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> InsertTransactionException() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                INSERT INTO TRANSACTION_EXCEPTION (TRANSACTION_REF_NO, TRANSACTION_TRAN_NO, TRANSACTION_BRANCH_CODE, 
                TRANSACTION_POST_DATE, E_ID, EXCEPTION_MESSAGE)
                VALUES (?, ?, ?, ?, '122', 'Inter Branch Transaction');""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
