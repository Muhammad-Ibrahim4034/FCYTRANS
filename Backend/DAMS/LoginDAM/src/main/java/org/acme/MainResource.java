package org.acme;

import org.acme.dto.ApiResponse;
import org.acme.dto.UserInfo;
import org.acme.dto.loginRequestDTO;
import org.acme.services.MainService;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/main")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MainResource {


    @Inject 
    MainService mainService;

    @POST 
    @Path("/Login")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    public Response Login(loginRequestDTO loginRequestDTO)
    {
        try{
            UserInfo user = mainService.Login(loginRequestDTO);
            mainService.updateUser(loginRequestDTO);

            if (user == null) {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null, "Invalid Credentials", false))
                .build();
            }
            return Response.ok(new ApiResponse(user, "Login Successfull", true)).build();
        }
        catch(Exception ex){
            System.err.println("Error during login");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, "Internal Server Error", false))
            .build();
        }
    }
    
}
