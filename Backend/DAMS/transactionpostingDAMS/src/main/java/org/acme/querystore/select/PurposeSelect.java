package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class PurposeSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetPurpose() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = "SELECT PURPOSE_ID FROM PURPOSE WHERE PURPOSE_NAME = ?;";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
