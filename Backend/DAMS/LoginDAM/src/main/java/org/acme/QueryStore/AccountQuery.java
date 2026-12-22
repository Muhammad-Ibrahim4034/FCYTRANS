package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AccountQuery {

    @Inject
    Logger loggerObj;

    public Map<String, String> GetAccountDetails() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT
                    BRANCH_CODE,
                    ACCOUNT_TYPE_ID,
                    CUSTOMER_NO,
                    RUN_NO,
                    CHECK_DIGIT,
                    ACCOUNT_TITLE
                FROM FCYTRANSACTION.ACCOUNT
                WHERE BRANCH_CODE = ?
                AND ACCOUNT_TYPE_ID = ?
                AND CUSTOMER_NO = ?
                AND RUN_NO = ?
                AND CHECK_DIGIT = ?
                AND CURRENCY_CODE = ?
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetAccountDetailsByIBAN() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT
                    BRANCH_CODE,
                    ACCOUNT_TYPE_ID,
                    CUSTOMER_NO,
                    RUN_NO,
                    CHECK_DIGIT,
                    ACCOUNT_TITLE,
                    IBAN
                FROM FCYTRANSACTION.ACCOUNT
                WHERE IBAN = ?
                AND CURRENCY_CODE = ?
                """;

        loggerObj.info("ACCOUNT DETAILS IBAN QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put(
                "errorMessage",
                "TieUp 201: No Data Found Against IBAN"
        );

        return queryMapObj;
    }
}