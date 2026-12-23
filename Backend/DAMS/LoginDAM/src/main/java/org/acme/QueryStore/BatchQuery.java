package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.acme.dto.BatchRequestDTO;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class BatchQuery {
    @Inject 
    Logger loggerObj;
    
    public Map<String, String> InsertBatch(BatchRequestDTO batchOpenRequestDTO)
    {
        Map<String,String> queryMapObj = new HashMap<>();
        String query = "INSERT INTO BATCH (BATCH_ID, USER_ID, BRANCH_CODE, BATCH_DATE, BATCH_STATUS) VALUES(NEXT VALUE FOR FCYTRANSACTION.BATCH_ID_SEQ,\n" + //
                                        " ?, ?, CURRENT DATE, 'OPEN' );";
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }

    public Map<String, String> CheckStatus(BatchRequestDTO batchOpenRequestDTO)
    {
        Map<String,String> queryMapObj = new HashMap<>();
        String query = "SELECT USER_ID, BATCH_ID FROM BATCH WHERE USER_ID = ? AND BATCH_STATUS = ? AND BATCH_DATE = CURRENT DATE;";
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }
    
    public Map<String, String> UpdateStatus(BatchRequestDTO batchOpenRequestDTO)
    {
        Map<String,String> queryMapObj = new HashMap<>();
        String query = """
            UPDATE FCYTRANSACTION.BATCH
            SET BATCH_STATUS = ?
            WHERE BATCH_ID = (
                SELECT BATCH_ID
                FROM FCYTRANSACTION.BATCH
                WHERE USER_ID = ?
                AND BATCH_DATE = CURRENT DATE
                AND BATCH_STATUS IN (?, ?)
                ORDER BY BATCH_ID DESC
                FETCH FIRST 1 ROW ONLY
            )
            """;        
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }

    
    public Map<String, String> GetStatus(BatchRequestDTO batchOpenRequestDTO)
    {
        Map<String,String> queryMapObj = new HashMap<>();
        String query = "SELECT BATCH_STATUS\n" + //
                        "FROM FCYTRANSACTION.BATCH\n" + //
                        "WHERE USER_ID = ?\n" + //
                        "AND BATCH_DATE = CURRENT DATE\n" + //
                        "ORDER BY BATCH_ID DESC\n" + //
                        "FETCH FIRST 1 ROW ONLY";
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }
}
