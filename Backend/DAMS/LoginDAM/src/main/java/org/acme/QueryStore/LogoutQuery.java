
package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class LogoutQuery {

    @Inject
    Logger loggerObj;

    public Map<String, String> updateUserLogoutStatus() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                UPDATE USERS
                SET IS_LOGGED_IN = FALSE
                WHERE USER_ID = ?
                AND BRANCH_CODE = ?;
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);
        queryMapObj.put("errorMessage", "Unable to update user logout status");

        return queryMapObj;
    }

    public Map<String, String> updateBatchStatus() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                UPDATE BATCH
                SET BATCH_STATUS = 'PENDING'
                WHERE USER_ID = ?
                AND BATCH_ID = ?
                AND BRANCH_CODE = ?
                AND BATCH_STATUS = 'OPEN';
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);
        queryMapObj.put("errorMessage", "Unable to update batch status");

        return queryMapObj;
    }
}
