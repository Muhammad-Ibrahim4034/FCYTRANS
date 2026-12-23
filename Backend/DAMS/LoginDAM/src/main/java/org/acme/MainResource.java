package org.acme;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountDetailResponseDTO;
import org.acme.dto.ApiResponse;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.BatchResponseDTO;
import org.acme.dto.BranchDTO;
import org.acme.dto.ChequeValidationReqeustDTO;
import org.acme.dto.ChequeValidationResponseDTO;
import org.acme.dto.SignatureRequestDTO;
import org.acme.dto.loginRequestDTO;
import org.acme.dto.CurrencyDTO;
import org.acme.dto.loginResponseDTO;
import org.acme.dto.AccountRequestDTO;
import org.acme.services.ChequeService;
import org.acme.services.ChequeValidationService;
import org.acme.services.LoginService;
import org.acme.services.MainService;
import org.acme.services.SignatureService;
import org.acme.services.CurrencyService;
import org.acme.services.BranchService;
import org.acme.dto.BranchRequestDTO;
import org.acme.dto.CurrencyRequestDTO;

import org.eclipse.microprofile.jwt.JsonWebToken;

import io.quarkus.security.Authenticated;

import org.acme.services.AccountService;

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
public class MainResource 
{

    @Inject 
    LoginService loginService;

    @Inject 
    MainService mainService;

    @Inject 
    AccountService accountService;

    @Inject 
    ChequeService chequeService;

    @Inject 
    ChequeValidationService chequeValidationService;

    @Inject
    SignatureService signatureService;
    
    @Inject 
    CurrencyService currencyService;

    @Inject
    BranchService branchService;

    @Inject
    JsonWebToken jwt;

    @POST 
    @Path("/Login")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    public Response Login(loginRequestDTO loginRequestDTO)
    {
        try{
            loginResponseDTO user = loginService.Login(loginRequestDTO);

            if (user.getBranchCD() == null) {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null, user.getMessage(), false))
                .build();
            }
            return Response.ok(new ApiResponse(user, user.getMessage(), true)).build();
        }
        catch(Exception ex){
            System.err.println("Error during login");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, "Error during login", false))
            .build();
        }
    }
    
    @POST 
    @Path("/BatchOpen")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    @Authenticated
    public Response BatchOpen(BatchRequestDTO batchOpenRequestDTO)
    {
        try
        {
            String tokenUserID = jwt.getSubject();
            String tokenBranchID = jwt.getClaim("branchID");
            System.out.println("token User ID = "+tokenUserID+" token branch ID = "+tokenBranchID+" user ID = "+batchOpenRequestDTO.getUserID()+" branch ID = "+batchOpenRequestDTO.getBranchID());
            if(!tokenBranchID.equals(batchOpenRequestDTO.getBranchID()) || !tokenUserID.equals(batchOpenRequestDTO.getUserID()))
            {
                return Response.status(Response.Status.UNAUTHORIZED)
                .entity(new ApiResponse(null, "User Unauthorized", false))
                .build();
            }
            BatchResponseDTO batch = mainService.OpenBatch(batchOpenRequestDTO);
            if (!"Batch Opened successfully".equals(batch.getMessage())) {
                return Response.status(Response.Status.CONFLICT)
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
            System.err.println(e.getMessage());
            return Response.status(Response.Status.CONFLICT)
            .entity(new ApiResponse(null, e.getMessage(), false))
            .build();
        }
    }


    @POST 
    @Path("/BatchClose")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    @Authenticated
    public Response BatchClose(BatchRequestDTO batchRequestDTO)
    {
        try 
        {
            String tokenUserID = jwt.getSubject();
            String tokenBranchID = jwt.getClaim("branchID");
            if(!tokenBranchID.equals(batchRequestDTO.getBranchID()) || !tokenUserID.equals(batchRequestDTO.getUserID()))
            {
                return Response.status(Response.Status.UNAUTHORIZED)
                .entity(new ApiResponse(null, "User Unauthorized", false))
                .build();
            }
            BatchResponseDTO batch = mainService.CloseBatch(batchRequestDTO);
            if ("Error Closing Batch".equals(batch.getMessage()) || "User does not have any open batch".equals(batch.getMessage())) 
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
            System.err.println("Error during Batch Closing");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, "Error during Batch Closing", false))
            .build();        
        }
    }



    @GET 
    @Path("/GetAccount")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    @Authenticated
    public Response GetAccount(AccountDetailRequestDTO accountDetailRequestDTO)
    {
        try 
        {
            String tokenUserID = jwt.getSubject();
            String tokenBranchID = jwt.getClaim("branchID");
            if(!tokenBranchID.equals(accountDetailRequestDTO.getLoggedInBranchCode()) || !tokenUserID.equals(accountDetailRequestDTO.getUserID()))
            {
                return Response.status(Response.Status.UNAUTHORIZED)
                .entity(new ApiResponse(null, "User Unauthorized", false))
                .build();
            }
            System.out.println("Testing");
            AccountDetailResponseDTO acc = chequeService.getAccountDetails(accountDetailRequestDTO);
            System.out.println("Testing2");

            if(acc.getAccNo() == null)
            {
                return Response.status(Response.Status.OK)
                        .entity(new ApiResponse(null, acc.getMessage(), false))
                        .build();
            }
            else
            {
                // Map<String, Object> data = new LinkedHashMap<>();

                // data.put("accNo", acc.getAccNo());
                // data.put("title", acc.getTitle());
                // data.put("currencyCode", acc.getCurrencyCode());
                // data.put("IBAN", acc.getIBAN());
                // data.put("accType", acc.getAccType());
                // data.put("cnicExp", acc.getCnicExp());


                return Response.ok(new ApiResponse(acc, acc.getMessage(), true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during Account Opening");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, "Error during Account Opening", false))
            .build();        
        }
    }

    @POST 
    @Path("/ValidateCheque")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response ValidateCheque(ChequeValidationReqeustDTO chequeValidationReqeustDTO)
    {
        try 
        {
            String tokenUserID = jwt.getSubject();
            String tokenBranchID = jwt.getClaim("branchID");
            if(!tokenBranchID.equals(chequeValidationReqeustDTO.getBranchCD()) || !tokenUserID.equals(chequeValidationReqeustDTO.getUserID()))
            {
                return Response.status(Response.Status.UNAUTHORIZED)
                .entity(new ApiResponse(null, "User Unauthorized", false))
                .build();
            }
            
            ChequeValidationResponseDTO chval = chequeValidationService.ValidateCheque(chequeValidationReqeustDTO);

            if (chval.getMessage().equals("Cheque is UNPAID")) 
            {
                return Response.ok(new ApiResponse(null, chval.getMessage(), true)).build();
            }
            else
            {
                return Response.status(Response.Status.OK)
                        .entity(new ApiResponse(null, chval.getMessage(), false))
                        .build();
            }

        } 
        catch (Exception e) 
        {
            System.err.println("Error during Cheque Validation");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, "Error during Cheque Validation", false))
            .build();           
        }
    }

    @POST
    @Path("/GetAccountDetails")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response GetAccountDetails(AccountRequestDTO request) 
    {
        String tokenUserID = jwt.getSubject();
        String tokenBranchID = jwt.getClaim("branchID");

        System.out.println(
                "token User ID = " + tokenUserID +
                " token branch ID = " + tokenBranchID +
                " user ID = " + request.getLoggedInUserID() +
                " branch ID = " + request.getLoggedInBranchCD()
        );

        // Validate user and branch against JWT
        if (!Objects.equals(tokenBranchID, request.getLoggedInBranchCD()) ||
            !Objects.equals(tokenUserID, request.getLoggedInUserID())) {

            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new ApiResponse(null, "User Unauthorized", false))
                    .build();
        }
        
        ApiResponse response = accountService.GetAccountDetails(request);

        if (response.isSuccess() == false &&
                "Internal Server Error".equals(response.getMessage())) {

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(response)
                    .build();
        }

        return Response.ok(response).build();
    }

    @POST
    @Path("/GetCustomerSignature")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response GetCustomerSignature(SignatureRequestDTO request) {

        ApiResponse response =
                signatureService.GetCustomerSignature(request);

        if (response.isSuccess() == false &&
                "Internal Server Error".equals(response.getMessage())) {

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(response)
                    .build();
        }

        return Response.ok(response).build();
    }

    @POST
    @Path("/GetAllCurrencies")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response GetAllCurrencies(CurrencyRequestDTO request) {

        try {
            String tokenUserID = jwt.getSubject();
            String tokenBranchID = jwt.getClaim("branchID");

            System.out.println(
                "token User ID = " + tokenUserID +
                " token branch ID = " + tokenBranchID +
                " user ID = " + request.getLoggedInUserID() +
                " branch ID = " + request.getLoggedInBranchCD()
            );

            // Validate user and branch against JWT
            if (!Objects.equals(tokenBranchID, request.getLoggedInBranchCD()) ||
                !Objects.equals(tokenUserID, request.getLoggedInUserID())) {

                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(new ApiResponse(null, "User Unauthorized", false))
                        .build();
            }

            List<CurrencyDTO> currencies =
                    currencyService.GetAllCurrencies();

            if (currencies.isEmpty()) {

                return Response.ok(
                        new ApiResponse(
                                null,
                                "No Active Currencies Found",
                                false
                        )
                ).build();
            }

            return Response.ok(
                    new ApiResponse(
                            currencies,
                            "Currencies Retrieved Successfully",
                            true
                    )
            ).build();

        } catch (Exception e) {

            System.err.println("Error retrieving currencies");

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse(
                            null,
                            "Error retrieving currencies",
                            false
                    ))
                    .build();
        }
    }

    @POST
    @Path("/GetAllBranches")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response GetAllBranches(BranchRequestDTO request) {

        try {
            String tokenUserID = jwt.getSubject();
            String tokenBranchID = jwt.getClaim("branchID");

            System.out.println(
                "token User ID = " + tokenUserID +
                " token branch ID = " + tokenBranchID +
                " user ID = " + request.getLoggedInUserID() +
                " branch ID = " + request.getLoggedInBranchCD()
            );

            // Validate user and branch against JWT
            if (!Objects.equals(tokenBranchID, request.getLoggedInBranchCD()) ||
                !Objects.equals(tokenUserID, request.getLoggedInUserID())) {

                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(new ApiResponse(null, "User Unauthorized", false))
                        .build();
            }

            List<BranchDTO> branches = branchService.GetAllBranches();

            if (branches == null || branches.isEmpty()) {
                return Response.ok(
                        new ApiResponse(null, "No Branches Found", false)
                ).build();
            }

            // Remove the current user's branch from the list
            branches.removeIf(branch ->
                    Objects.equals(branch.getBranchCode(), request.getLoggedInBranchCD())
            );

            return Response.ok(
                    new ApiResponse(
                            branches,
                            "Branches Retrieved Successfully",
                            true
                    )
            ).build();

        } catch (Exception e) {

            e.printStackTrace();

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse(
                            null,
                            "Error retrieving branches",
                            false
                    ))
                    .build();
        }
    }

}
