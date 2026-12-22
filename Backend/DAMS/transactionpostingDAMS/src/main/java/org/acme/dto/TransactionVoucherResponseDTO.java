package org.acme.dto;

import java.util.List;

public class TransactionVoucherResponseDTO 
{
    List<TransactionVoucher> voucher;

    public List<TransactionVoucher> getVoucher() {
        return voucher;
    }

    public void setVoucher(List<TransactionVoucher> voucher) {
        this.voucher = voucher;
    }

    public TransactionVoucherResponseDTO(List<TransactionVoucher> voucher) {
        this.voucher = voucher;
    }

    @Override
    public String toString() {
        return "TransactionVoucherResponseDTO [voucher=" + voucher + "]";
    }
    
    
}
