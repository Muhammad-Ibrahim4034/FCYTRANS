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

    public Map<String, String> GetAccountfromIBAN() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT BRANCH_CODE, ACCOUNT_TYPE_ID, CUSTOMER_NO, RUN_NO, CHECK_DIGIT  
                FROM ACCOUNT WHERE IBAN = ?;
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetComleteAccountDetails() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """                        
                        SELECT a.ACCOUNT_TITLE AS ACCOUNT_TITLE, a.CURRENCY_CODE AS CURRENCY_CODE, 
                        c.CURRENCY_NAME AS CURRENCY_NAME, a.IBAN AS IBAN, 
                        a.ACCOUNT_TYPE_ID AS ACCOUNT_TYPE_ID, at2.ACCOUNT_TYPE_NAME AS ACCOUNT_TYPE_NAME, 
                        c2.CNIC_EXPIRY AS CNIC_EXPIRY, ex.EXCHANGE_RATE AS EXCHANGE_RATE FROM ACCOUNT a
                        INNER JOIN CURRENCY c ON a.CURRENCY_CODE = c.CURRENCY_CODE 
                        INNER JOIN ACCOUNT_TYPE at2 ON a.ACCOUNT_TYPE_ID = AT2.ACCOUNT_TYPE_ID 
                        INNER JOIN CUSTOMER c2 ON c2.CUSTOMER_NO = a.CUSTOMER_NO 
                        INNER JOIN EXCHANGE_RATE ex on ex.CURRENCY_CODE = c.CURRENCY_CODE
                        WHERE a.BRANCH_CODE = ? AND a.ACCOUNT_TYPE_ID = ? AND a.CUSTOMER_NO = ? AND a.RUN_NO = ? 
                        AND a.CHECK_DIGIT = ? AND a.CURRENCY_CODE = ?;""";
        
        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetAccountDetails() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                    SELECT a.BRANCH_CODE AS BRANCH_CODE, a.ACCOUNT_TYPE_ID AS ACCOUNT_TYPE_ID,
                    a.CUSTOMER_NO AS CUSTOMER_NO, a.RUN_NO AS RUN_NO, a.CHECK_DIGIT AS CHECK_DIGIT, 
                    as2.AS_NAME AS AS_NAME, a.CURRENCY_CODE AS CURRENCY_CODE FROM ACCOUNT a 
                    INNER JOIN ACCOUNT_STATUS_MAPPING asm 
                    ON a.BRANCH_CODE = asm.BRANCH_CODE AND a.ACCOUNT_TYPE_ID = asm.ACCOUNT_TYPE_ID 
                    AND a.CUSTOMER_NO = asm.CUSTOMER_NO AND a.RUN_NO = asm.RUN_NO AND a.CHECK_DIGIT = asm.CHECK_DIGIT
                    INNER JOIN ACCOUNT_STATUS as2
                    ON asm.AS_CODE = as2.AS_CODE 
                    WHERE a.BRANCH_CODE = ? AND a.ACCOUNT_TYPE_ID = ? AND a.CUSTOMER_NO = ? AND a.RUN_NO = ? 
                    AND a.CHECK_DIGIT = ?;""";
        
        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }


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
}
