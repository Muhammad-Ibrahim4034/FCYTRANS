package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class IDTypesSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetIDTypes() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = "SELECT ID_TYPE_NAME FROM ID_TYPES;";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
