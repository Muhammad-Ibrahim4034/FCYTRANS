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
import org.acme.dto.logoutRequestDTO;
import org.acme.dto.AccountRequestDTO;
import org.acme.services.ChequeService;
import org.acme.services.ChequeValidationService;
import org.acme.services.LoginService;
import org.acme.services.MainService;
import org.acme.services.SignatureService;
import org.acme.utils.validateUser;
import org.acme.services.CurrencyService;
import org.acme.services.GetLocalEquivalent;
import org.acme.services.BranchService;
import org.acme.services.LogoutService;
import org.acme.dto.BranchRequestDTO;
import org.acme.dto.CurrencyRequestDTO;
import org.acme.dto.LocalEquivalentrequestDTO;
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

import org.acme.utils.RequestUtils;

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
    LogoutService logoutService;

    @Inject
    JsonWebToken jwt;

    @Inject 
    GetLocalEquivalent getLocalEquivalent;

    @Inject 
    validateUser validateUser;

    @POST 
    @Path("/Login")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    public Response Login(loginRequestDTO loginRequestDTO)
    {
        try{
            loginResponseDTO user = loginService.Login(loginRequestDTO);

            if (user.getBranchCD() == null) 
            {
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
            validateUser.AuthenticateUser(jwt, batchOpenRequestDTO.getBranchID(), batchOpenRequestDTO.getUserID());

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
            validateUser.AuthenticateUser(jwt, batchRequestDTO.getBranchID(), batchRequestDTO.getUserID());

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



    @POST 
    @Path("/GetAccount")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    @Authenticated
    public Response GetAccount(AccountDetailRequestDTO accountDetailRequestDTO)
    {
        try 
        {
            validateUser.AuthenticateUser(jwt, accountDetailRequestDTO.getLoggedInBranchCode(), accountDetailRequestDTO.getUserID());

            AccountDetailResponseDTO acc = chequeService.getAccountDetails(accountDetailRequestDTO);

            if(acc.getAccNo() == null)
            {
                return Response.status(Response.Status.OK)
                        .entity(new ApiResponse(null, acc.getMessage(), false))
                        .build();
            }
            else
            {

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
            validateUser.AuthenticateUser(jwt, chequeValidationReqeustDTO.getLoggedInBranchCD(), chequeValidationReqeustDTO.getLoggedInUserID());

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
        validateUser.AuthenticateUser(jwt, request.getLoggedInBranchCD(), request.getLoggedInUserID());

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
    public Response GetCustomerSignature(SignatureRequestDTO request) 
    {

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
            validateUser.AuthenticateUser(jwt, request.getLoggedInBranchCD(), request.getLoggedInUserID());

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
            validateUser.AuthenticateUser(jwt, request.getLoggedInBranchCD(), request.getLoggedInUserID());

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




    @POST
    @Path("/Logout")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response Logout(logoutRequestDTO logoutRequestDTO) {

        try {

            validateUser.AuthenticateUser(jwt, logoutRequestDTO.getLoggedInBranchCD(), logoutRequestDTO.getLoggedInUserID());


            // =========================================
            // 3. CALL LOGOUT SERVICE
            // =========================================

            ApiResponse response = logoutService.Logout(logoutRequestDTO);

            return Response.ok(response).build();

        } catch (Exception ex) {

            System.err.println("Error during logout: " + ex.getMessage());

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse(null, "Error during logout", false))
                    .build();
        }
    }

    @POST
    @Path("/getlocalequivalent")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response GetLocalEquivalent(LocalEquivalentrequestDTO localEquivalentrequestDTO) 
    {

        try 
        {

            validateUser.AuthenticateUser(jwt, localEquivalentrequestDTO.getLoggedInBranchCD(), localEquivalentrequestDTO.getLoggedInUserID());
            
            String localEquivalent = getLocalEquivalent.getlocalequivalent(localEquivalentrequestDTO);
            if (localEquivalent == null || localEquivalent.isEmpty()) {
                return Response.ok(
                        new ApiResponse(null, "No Local equivalent Found", false)
                ).build();
            }


            return Response.ok(new ApiResponse(localEquivalent,"local equivalent Retrieved Successfully",true)).build();

        } catch (Exception e) {

            e.printStackTrace();

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse(
                            null,
                            "Error retrieving local equivalent",
                            false
                    ))
                    .build();
        }
    } 


}
