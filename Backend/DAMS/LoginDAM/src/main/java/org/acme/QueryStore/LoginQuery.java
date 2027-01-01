package org.acme.QueryStore;

import java.util.HashMap;
import java.util.Map;

import org.acme.dto.loginRequestDTO;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class LoginQuery {

    @Inject 
    Logger loggerObj;

    public Map<String,String> getLoginDetails(loginRequestDTO loginRequestDTO){
        Map<String,String> queryMapObj=new HashMap<>();
        String query = """
                SELECT u.USER_ID AS USER_ID, b.BRANCH_NAME AS BRANCH_NAME, u.BRANCH_CODE AS BRANCH_CODE, b.BRANCH_AD AS BRANCH_AD, m.MODULE_NAME AS MODULE_NAME, 
                pg.GROUP_NAME AS GROUP_NAME, r.RIGHT_NAME AS RIGHT_NAME, u.INVALID_ATTEMPTS AS INVALID_ATTEMPTS,
                u.LAST_LOGGED_IN AS LAST_LOGGED_IN FROM USERS u
                INNER JOIN USER_PERMISSION_MAPPING upm ON upm.USER_ID = u.USER_ID
                INNER JOIN MODULES m ON m.MODULE_ID = upm.MODULE_ID 
                INNER JOIN PERMISSION_GROUPS pg ON pg.GROUP_ID = upm.GROUP_ID 
                INNER JOIN RIGHTS r ON r.RIGHT_ID = upm.RIGHT_ID
                INNER JOIN BRANCH b ON b.BRANCH_CODE = u.BRANCH_CODE
                WHERE u.USER_ID = ? AND u.BRANCH_CODE = ? AND u.PASSWORD_HASH = ?;""";
                
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }

    public Map<String, String> updateLastLogin(loginRequestDTO loginRequestDTO)
    {
        Map<String,String> queryMapObj = new HashMap<>();
        String query = """
                UPDATE USERS
                SET LAST_LOGGED_IN = VARCHAR_FORMAT(CURRENT TIMESTAMP + 5 HOURS, 'YYYY-MM-DD HH24:MI:SS'),
                    INVALID_ATTEMPTS = 0,
                    IS_LOGGED_IN = TRUE
                WHERE USER_ID = ?
                AND PASSWORD_HASH = ?
                AND BRANCH_CODE = ?;
                """;
                
        loggerObj.info("QUERY _____ "+query);
        queryMapObj.put("queryString",query);
        queryMapObj.put("errorMessage","TieUp 201: No Data Found Against ");
        return queryMapObj;
    }
}
