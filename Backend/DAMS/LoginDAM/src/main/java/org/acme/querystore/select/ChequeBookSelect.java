package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class ChequeBookSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetChequeStatus(String individualChequeNo) 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = "SELECT CHEQUE_"+individualChequeNo+" FROM CHEQUE_BOOK WHERE CB_NO = ? AND BRANCH_CODE  = ? AND ACCOUNT_TYPE_ID  = ? AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
