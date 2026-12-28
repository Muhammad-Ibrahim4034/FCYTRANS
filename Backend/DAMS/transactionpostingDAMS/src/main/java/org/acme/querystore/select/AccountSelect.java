package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class AccountSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetAccountTitle() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT ACCOUNT_TITLE FROM ACCOUNT
                WHERE BRANCH_CODE = ? AND ACCOUNT_TYPE_ID = ? AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;""";


        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetBalance() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                        SELECT AVAILABLE_BALANCE FROM ACCOUNT
                        WHERE BRANCH_CODE = ? AND ACCOUNT_TYPE_ID = ? AND CUSTOMER_NO = ? AND RUN_NO = ? 
                        AND CHECK_DIGIT = ? AND CURRENCY_CODE = ?;""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
