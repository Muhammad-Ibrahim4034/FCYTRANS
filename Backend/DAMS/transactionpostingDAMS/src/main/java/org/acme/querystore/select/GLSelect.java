package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class GLSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetGLAcc() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT IDEN, MAIN_HD, SUB_HD1, SUB_HD2, RUN_NO, CHECK_DIGIT FROM GENERAL_LEDGER
                WHERE BRANCH_CODE = ? AND CURRENCY_CODE = ? AND IDEN = ?;
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetGLTitle() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT GL_NAME FROM GENERAL_LEDGER WHERE IDEN = ? AND MAIN_HD = ? AND 
                SUB_HD1 = ? AND SUB_HD2 = ? AND BRANCH_CODE = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
