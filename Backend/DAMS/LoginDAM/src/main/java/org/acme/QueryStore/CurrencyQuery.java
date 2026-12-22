
package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class CurrencyQuery {

    @Inject
    Logger logger;

    public Map<String, String> GetAllCurrencies() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
            SELECT CURRENCY_CODE, CURRENCY_NAME
            FROM CURRENCY
            WHERE STATUS = TRUE
            """;

        logger.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);
        queryMapObj.put("errorMessage", "No Active Currencies Found");

        return queryMapObj;
    }
}
