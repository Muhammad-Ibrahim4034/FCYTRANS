package org.acme.querystore.update;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class AccountUpdate 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> UpdateAvailableBalance() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """       
                    UPDATE ACCOUNT SET AVAILABLE_BALANCE = AVAILABLE_BALANCE - ? WHERE BRANCH_CODE = ? AND ACCOUNT_TYPE_ID = ?
                    AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ? AND AVAILABLE_BALANCE >= ?;""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
