package org.acme.querystore.update;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class GLUpdate 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> UpdateGL(String type) 
    {

        Map<String, String> queryMapObj = new HashMap<>();


        String query = "UPDATE GENERAL_LEDGER SET SHADOW_"+type+" = SHADOW_"+type+" + ? WHERE MAIN_HD = ? AND SUB_HD1 = ? AND SUB_HD2 = ? AND IDEN = ? AND RUN_NO = ? AND CHECK_DIGIT = ? AND BRANCH_CODE = ?;";
                
        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
