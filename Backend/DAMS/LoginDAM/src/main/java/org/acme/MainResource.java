package org.acme;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.print.DocFlavor.STRING;

import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountDetailResponseDTO;
import org.acme.dto.ApiResponse;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.BatchResponseDTO;
import org.acme.dto.ChequeValidationReqeustDTO;
import org.acme.dto.ChequeValidationResponseDTO;
import org.acme.dto.UserInfo;
import org.acme.dto.loginRequestDTO;
import org.acme.dto.AccountDetails;
import org.acme.dto.AccountRequestDTO;
import org.acme.services.ChequeService;
import org.acme.services.ChequeValidationService;
import org.acme.services.MainService;

import com.ibm.db2.jcc.am.ch;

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
            .entity(new ApiResponse(null, "Error during Batch Opening", false))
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

        try {

            // 1. Validate request
            if (request == null) {
                return Response.ok(
                        new ApiResponse(null, "Invalid Request", false)
                ).build();
            }

            // 2. Validate branch code
            if (request.getBranchCode() == null ||request.getCurrencyCode().trim().isEmpty()) {
                return Response.ok(
                        new ApiResponse(null, "Invalid Branch Code", false)
                ).build();
            }

            // 3. Validate currency code
            if (request.getCurrencyCode() == null ||
                    request.getCurrencyCode().trim().isEmpty()) {

                return Response.ok(
                        new ApiResponse(null, "Currency Code is required", false)
                ).build();
            }

            String currencyCode =
                    request.getCurrencyCode().trim().toUpperCase();

            if (currencyCode == null ||currencyCode.trim().isEmpty()) {

                return Response.ok(
                        new ApiResponse(null, "Invalid Currency Code", false)
                ).build();
            }

            // 4. Validate account number
            String accountNumber = request.getAccountNumber();

            if (accountNumber == null ||
                    accountNumber.trim().isEmpty()) {

                return Response.ok(
                        new ApiResponse(null, "Account Number is required", false)
                ).build();
            }

            accountNumber = accountNumber.trim();

            // 5. Validate account number format
            // Expected: 1047-0071-013021-01-7

            String regex = "^\\d{4}-\\d{4}-\\d{6}-\\d{2}-\\d$";

            if (!accountNumber.matches(regex)) {

                return Response.ok(
                        new ApiResponse(
                                null,
                                "Invalid Account Number Format. Expected XXXX-XXXX-XXXXXX-XX-X",
                                false
                        )
                ).build();
            }

            // 6. Split account number

            String[] parts = accountNumber.split("-");

            String accountBranchCode = parts[0];
            // System.out.println(accountBranchCode+"iii"+request.getBranchCode());

            String accountTypeId = parts[1];

            String customerNo = parts[2];

            String runNo = parts[3];

            String checkDigit = parts[4];

            System.out.println(accountBranchCode+accountTypeId+customerNo+runNo+checkDigit);

            // 7. Validate branch code

            if (!accountBranchCode.equals(request.getBranchCode())) {

                return Response.ok(
                        new ApiResponse(
                                null,
                                "Branch Code does not match Account Number",
                                false
                        )
                ).build();
            }

            // 8. Fetch account details

            AccountDetails account = accountService.GetAccountDetails(
                    accountBranchCode,
                    accountTypeId,
                    customerNo,
                    runNo,
                    checkDigit,
                    currencyCode
            );

            // 9. Validate account existence

            if (account == null) {

                return Response.ok(
                        new ApiResponse(null, "Account Not Found", false)
                ).build();
            }

            // 10. Success response

            return Response.ok(
                    new ApiResponse(
                            account,
                            "Account Details Fetched Successfully",
                            true
                    )
            ).build();

        } catch (Exception ex) {

            ex.printStackTrace();

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse(
                            null,
                            "Internal Server Error",
                            false
                    ))
                    .build();
        }
    }
}
