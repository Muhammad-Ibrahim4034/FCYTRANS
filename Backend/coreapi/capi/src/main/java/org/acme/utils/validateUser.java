package org.acme.utils;

import java.util.Objects;

import org.acme.dto.ApiResponse;
import org.eclipse.microprofile.jwt.JsonWebToken;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class validateUser {

    public Response AuthenticateUser(
            JsonWebToken jwt,
            String branchCode,
            String userID) {

        String tokenUserID = jwt.getSubject();
        String tokenBranchID = jwt.getClaim("branchID");

        System.out.println("Token User ID: " + tokenUserID);
        System.out.println("Token Branch ID: " + tokenBranchID);

        System.out.println("Request User ID: " + userID);
        System.out.println("Request Branch ID: " + branchCode);

        if (Objects.equals(tokenUserID, userID)
                && Objects.equals(tokenBranchID, branchCode)) {
            return null;
        }

        return Response.status(Response.Status.UNAUTHORIZED)
                .entity(new ApiResponse(null, "User Unauthorized", false))
                .build();
    }
}
