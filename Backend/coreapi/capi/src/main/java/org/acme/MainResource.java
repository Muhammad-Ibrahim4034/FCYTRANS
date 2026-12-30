package org.acme;

import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountRequestDTO;
import org.acme.dto.ApiResponse;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.BranchRequestDTO;
import org.acme.dto.ChequeValidationReqeustDTO;
import org.acme.dto.CurrencyRequestDTO;
import org.acme.dto.GetAuthExceptionRequestDTO;
import org.acme.dto.GetPostersRequestDTO;
import org.acme.dto.GetTransactionInfoRequestDTO;
import org.acme.dto.GetUserTransactionsRequestDTO;
import org.acme.dto.LocalEquivalentrequestDTO;
import org.acme.dto.ReportRequestDTO;
import org.acme.dto.SignatureRequestDTO;
import org.acme.dto.TransactionExceptionReqeustDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionVoucherRequestDTO;
import org.acme.dto.UpdateTransactionRequestDTO;
import org.acme.dto.loginRequestDTO;
import org.acme.dto.logoutRequestDTO;
import org.acme.services.JwtService;
import org.acme.services.LoginService;
import org.acme.services.TransactionAuthService;
import org.acme.services.TransactionPostingService;
import org.acme.utils.validateUser;
import org.eclipse.microprofile.jwt.JsonWebToken;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


@Path("/capi")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MainResource 
{
    @Inject 
    LoginService loginService;

    @Inject
    JsonWebToken jwt;

    @Inject 
    JwtService jwtService;

    @Inject 
    validateUser validateUser;

    @Inject 
    TransactionPostingService transactionPostingService;

    @Inject 
    TransactionAuthService transactionAuthService;


    @POST 
    @Path("/Login")
    public ApiResponse getLogin(@Valid loginRequestDTO loginRequestDTO)
    {
        String token = jwtService.generateToken(loginRequestDTO.getUserID(), loginRequestDTO.getBranchID());

        return loginService.login(loginRequestDTO, token);
    }

    @POST
    @Path("/BatchOpen")
    @Authenticated 
    public Response BatchOpen(BatchRequestDTO batchRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,batchRequestDTO.getBranchID(),batchRequestDTO.getUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.BatchOpen(batchRequestDTO);
    }
    
    @POST 
    @Path("/BatchClose")
    @Authenticated 
    public Response BatchClose(BatchRequestDTO batchRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,batchRequestDTO.getBranchID(),batchRequestDTO.getUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.BatchClose(batchRequestDTO);
    } 

    @POST 
    @Path("/GetAccount")
    @Authenticated 
    public Response getAccount(AccountDetailRequestDTO accountDetailRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,accountDetailRequestDTO.getLoggedInBranchCode(),
                                                                    accountDetailRequestDTO.getUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.GetAccount(accountDetailRequestDTO);
    } 


    @POST 
    @Path("/ValidateCheque")
    @Authenticated 
    public Response ValidateCheque(ChequeValidationReqeustDTO chequeValidationReqeustDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,chequeValidationReqeustDTO.getLoggedInBranchCD(),
                                                                    chequeValidationReqeustDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.ValidateCheque(chequeValidationReqeustDTO);
    } 

    @POST 
    @Path("/GetAccountDetails")
    @Authenticated 
    public Response getAccountDetails(AccountRequestDTO accountRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,accountRequestDTO.getLoggedInBranchCD(),
                                                                    accountRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.GetAccountDetails(accountRequestDTO);
    } 


    @POST 
    @Path("/GetSignature")
    @Authenticated 
    public Response getSignature(SignatureRequestDTO signatureRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,signatureRequestDTO.getLoggedInBranchCD(),
                                                                    signatureRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.GetSign(signatureRequestDTO);
    } 


    @POST 
    @Path("/GetCurrency")
    @Authenticated 
    public Response getCurrency(CurrencyRequestDTO currencyRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,currencyRequestDTO.getLoggedInBranchCD(),
                                                                    currencyRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.GetCurrency(currencyRequestDTO);
    } 

    @POST 
    @Path("/GetBranches")
    @Authenticated 
    public Response getBranches(BranchRequestDTO branchRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,branchRequestDTO.getLoggedInBranchCD(),
                                                                    branchRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.GetBranch(branchRequestDTO);
    } 

    @POST 
    @Path("/Logout")
    @Authenticated 
    public Response Logout(logoutRequestDTO logoutRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,logoutRequestDTO.getLoggedInBranchCD(),
                                                                    logoutRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.logout(logoutRequestDTO);
    } 

    @POST 
    @Path("/LocalEquivalent")
    @Authenticated 
    public Response LocalEquivalent(LocalEquivalentrequestDTO localEquivalentrequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,localEquivalentrequestDTO.getLoggedInBranchCD(),
                                                                    localEquivalentrequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return loginService.getLocalEquivalent(localEquivalentrequestDTO);
    }
    
    @POST 
    @Path("/PostTransaction")
    @Authenticated 
    public Response PostTransaction(TransactionPostingRequestDTO transactionPostingRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,transactionPostingRequestDTO.getBranchCD(),
                                                                    transactionPostingRequestDTO.getUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionPostingService.PostTransaction(transactionPostingRequestDTO);
    }

    @POST 
    @Path("/TransactionVoucher")
    @Authenticated 
    public Response TransactionVoucher(TransactionVoucherRequestDTO transactionVoucherRequestDTO)
    {
        String userID;
        if(transactionVoucherRequestDTO.getLoggedInUserID() == null)
        {
            userID = transactionVoucherRequestDTO.getPosterID();
        }
        else
        {
            userID = transactionVoucherRequestDTO.getLoggedInUserID();
        }
        Response validationResponse = validateUser.AuthenticateUser(jwt,transactionVoucherRequestDTO.getBranchID(),
                                                                    userID);

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionPostingService.TransactionVoucher(transactionVoucherRequestDTO);
    }
    
    @POST 
    @Path("/TransactionException")
    @Authenticated 
    public Response TransactionException(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,transactionExceptionReqeustDTO.getBranchCD(),
                                                                    transactionExceptionReqeustDTO.getUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionPostingService.TransactionException(transactionExceptionReqeustDTO);
    }

    @POST 
    @Path("/GetTransaction")
    @Authenticated 
    public Response GetTransaction(GetUserTransactionsRequestDTO getUserTransactionsRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,getUserTransactionsRequestDTO.getLoggedInBranchCD(),
                                                                    getUserTransactionsRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionAuthService.GetTransaction(getUserTransactionsRequestDTO);
    }

    @POST 
    @Path("/GetPoster")
    @Authenticated 
    public Response GetPoster(GetPostersRequestDTO getPostersRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,getPostersRequestDTO.getLoggedInBranchCD(),
                                                                    getPostersRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionAuthService.GetPoster(getPostersRequestDTO);
    }

    @POST 
    @Path("/GetAuthException")
    @Authenticated 
    public Response GetAuthException(GetAuthExceptionRequestDTO getAuthExceptionRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,getAuthExceptionRequestDTO.getLoggedInBranchCD(),
                                                                    getAuthExceptionRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionAuthService.GetAuthException(getAuthExceptionRequestDTO);
    }

    @POST 
    @Path("/updateTransaction")
    @Authenticated 
    public Response updateTransaction(UpdateTransactionRequestDTO updateTransactionRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,updateTransactionRequestDTO.getLoggedInBranchCD(),
                                                                    updateTransactionRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionAuthService.updateTransaction(updateTransactionRequestDTO);
    }

    @POST 
    @Path("/GetTransactionInfo")
    @Authenticated 
    public Response GetTransactionInfo(GetTransactionInfoRequestDTO getTransactionInfoRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,getTransactionInfoRequestDTO.getLoggedInBranchCD(),
                                                                    getTransactionInfoRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionAuthService.GetTransactionInfo(getTransactionInfoRequestDTO);
    }

    @POST 
    @Path("/GetReport")
    @Authenticated 
    public Response GetReport(ReportRequestDTO reportRequestDTO)
    {

        Response validationResponse = validateUser.AuthenticateUser(jwt,reportRequestDTO.getLoggedInBranchCD(),
                                                                    reportRequestDTO.getLoggedInUserID());

        if (validationResponse != null) {
            return validationResponse;
        }

        return transactionAuthService.GetReport(reportRequestDTO);
    }
}
