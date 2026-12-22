package org.acme;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.print.DocFlavor.STRING;

import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountDetailResponseDTO;
import org.acme.dto.ApiResponse;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.BatchResponseDTO;
import org.acme.dto.BranchDTO;
import org.acme.dto.ChequeValidationReqeustDTO;
import org.acme.dto.ChequeValidationResponseDTO;
import org.acme.dto.SignatureRequestDTO;
import org.acme.dto.UserInfo;
import org.acme.dto.loginRequestDTO;
import org.acme.dto.CurrencyDTO;
import org.acme.dto.AccountRequestDTO;
import org.acme.services.ChequeService;
import org.acme.services.ChequeValidationService;
import org.acme.services.MainService;
import org.acme.services.SignatureService;
import org.acme.services.CurrencyService;
import org.acme.services.BranchService;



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
public class MainResource {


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
            .entity(new ApiResponse(null, "Error during login", false))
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
    public Response GetAccount(AccountDetailRequestDTO accountDetailRequestDTO)
    {
        try 
        {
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
                Map<String, Object> data = new LinkedHashMap<>();

                data.put("accNo", acc.getAccNo());
                data.put("title", acc.getTitle());
                data.put("currencyCode", acc.getCurrencyCode());
                data.put("IBAN", acc.getIBAN());
                data.put("accType", acc.getAccType());
                data.put("cnicExp", acc.getCnicExp());


                return Response.ok(new ApiResponse(data, acc.getMessage(), true)).build();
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
    public Response ValidateCheque(ChequeValidationReqeustDTO chequeValidationReqeustDTO)
    {
        try 
        {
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
    public Response GetAccountDetails(AccountRequestDTO request) {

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

    @GET
    @Path("/GetAllCurrencies")
    @Produces(MediaType.APPLICATION_JSON)
    public Response GetAllCurrencies() {

        try {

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

    @GET
    @Path("/GetAllBranches")
    @Produces(MediaType.APPLICATION_JSON)
    public Response GetAllBranches() {

        try {

            List<BranchDTO> branches = branchService.GetAllBranches();

            if (branches.isEmpty()) {

                return Response.ok(
                        new ApiResponse(
                                null,
                                "No Branches Found",
                                false
                        )
                ).build();
            }

            return Response.ok(
                    new ApiResponse(
                            branches,
                            "Branches Retrieved Successfully",
                            true
                    )
            ).build();

        } catch (Exception e) {

            System.err.println("Error retrieving branches");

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
