
package org.acme.querystore.select;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SelectUserPermissionQuery {

    public final String selectUserPermissions = """
            SELECT RIGHT_ID
            FROM USER_PERMISSION_MAPPING
            WHERE USER_ID = ?
            """;
}
