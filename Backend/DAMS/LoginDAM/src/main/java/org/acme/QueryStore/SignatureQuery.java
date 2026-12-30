
package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class SignatureQuery {

    @Inject
    Logger loggerObj;

    public Map<String, String> GetSignatureByAccount() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT
                    A.CUSTOMER_NO,
                    A.CATEGORY,
                    S.SIGNATURE,
                    S.CAPTURED_BY,
                    S.CERTIFIED_BY,
                    S.AUTHORIZED_BY
                FROM FCYTRANSACTION.SIGNATURE S
                INNER JOIN FCYTRANSACTION.ACCOUNT A
                    ON S.CUSTOMER_NO = A.CUSTOMER_NO
                WHERE A.BRANCH_CODE = ?
                AND A.ACCOUNT_TYPE_ID = ?
                AND A.CUSTOMER_NO = ?
                AND A.RUN_NO = ?
                AND A.CHECK_DIGIT = ?
                AND A.ACCOUNT_TITLE = ?
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "No Signature Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetSignatureByTransaction() {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                SELECT
                    T.CUSTOMER_NO,
                    T.ACCOUNT_TYPE_ID,
                    T.BRANCH_CODE,
                    T.RUN_NO,
                    T.CHECK_DIGIT,
                    S.SIGNATURE,
                    A.CATEGORY,
                    S.SIGNATURE,
                    S.CAPTURED_BY,
                    S.CERTIFIED_BY,
                    S.AUTHORIZED_BY
                FROM FCYTRANSACTION.TRANSACTIONS T
                INNER JOIN SIGNATURE s ON (s.CUSTOMER_NO = T.CUSTOMER_NO AND s.BRANCH_CODE = T.BRANCH_CODE)
                INNER JOIN FCYTRANSACTION.ACCOUNT A
                    ON S.CUSTOMER_NO = A.CUSTOMER_NO
                WHERE T.REF_NO = ?
                AND T.INSTRUMENT_NO = ?
                AND T.BRANCH_CODE = ?
                AND T.CUSTOMER_NO = ?
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "No Signature Found Against Transaction Details");

        return queryMapObj;
    }
}
