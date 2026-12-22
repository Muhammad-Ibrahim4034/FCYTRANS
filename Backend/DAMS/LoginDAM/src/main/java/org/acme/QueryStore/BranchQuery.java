
package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class BranchQuery {

    @Inject
    Logger loggerObj;

    public Map<String, String> GetBranchAuthorization() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT
                    BRANCH_AD
                FROM FCYTRANSACTION.BRANCH
                WHERE BRANCH_CODE = ?
                """;

        loggerObj.info("BRANCH AUTHORIZATION QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "Branch is not authorized to do FCY transaction");

        return queryMapObj;
    }
    public Map<String, String> GetAllBranches() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
            SELECT BRANCH_NAME, BRANCH_CODE, BRANCH_AD
            FROM BRANCH
            """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        return queryMapObj;
    }
}
