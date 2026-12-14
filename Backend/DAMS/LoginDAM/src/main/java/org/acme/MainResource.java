package org.acme;

import javax.print.DocFlavor.STRING;

import org.acme.dto.ApiResponse;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.BatchResponseDTO;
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
    
    @POST 
    @Path("/BatchOpen")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    public Response BatchOpen(BatchRequestDTO batchOpenRequestDTO)
    {
        try
        {
            BatchResponseDTO batch = mainService.OpenBatch(batchOpenRequestDTO);
            if (!"Batch Opened successfully".equals(batch.getMessage())) {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null, batch.getMessage(), false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(batch.getBatchID(), batch.getMessage(), true)).build();
            }
        }
        catch(Exception e)
        {
            System.err.println("Error during Batch Opening");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, "Internal Server Error", false))
            .build();
        }
    }


    @POST 
    @Path("/BatchClose")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    public Response BatchClose(BatchRequestDTO batchRequestDTO)
    {
        try 
        {
            BatchResponseDTO batch = mainService.CloseBatch(batchRequestDTO);
            if ("Error Closing Batch".equals(batch.getMessage())) 
            {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null, batch.getMessage(), false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(batch.getBatchID(), batch.getMessage(), true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during Batch Opening");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, "Internal Server Error", false))
            .build();        
        }
    }
}
