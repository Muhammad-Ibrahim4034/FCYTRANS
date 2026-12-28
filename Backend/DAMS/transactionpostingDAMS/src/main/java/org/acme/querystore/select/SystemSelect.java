package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class SystemSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetSequenceValue(String sequence) 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = "SELECT NEXT VALUE FOR "+sequence+" FROM SYSIBM.SYSDUMMY1;";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
