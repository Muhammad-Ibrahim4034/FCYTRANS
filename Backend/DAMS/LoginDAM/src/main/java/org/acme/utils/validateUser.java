package org.acme.utils;

import java.util.Objects;

import org.acme.dto.ApiResponse;
import org.eclipse.microprofile.jwt.JsonWebToken;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;

@ApplicationScoped 
public class validateUser 
{
    public Response AuthenticateUser(JsonWebToken jwt, String branchCode, String userID)
    {
        String tokenUserID = jwt.getSubject();
        String tokenBranchID = jwt.getClaim("branchID");

        //System.out.println(tokenBranchID+" "+tokenUserID+" "+branchCode+" "+userID);
        if (tokenBranchID.equals(branchCode) && tokenUserID.equals(userID)) 
        {
                return null;            
        }

        return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(new ApiResponse(null, "User Unauthorized", false))
                        .build();    
        }
}
