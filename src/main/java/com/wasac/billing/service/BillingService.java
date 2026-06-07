package com.wasac.billing.service;

import com.wasac.billing.dto.BillDto;
import com.wasac.billing.dto.GenerateBillRequest;

import java.util.List;

public interface BillingService {
    BillDto generateBill(GenerateBillRequest request);
    BillDto getById(Long id);
    List<BillDto> getAll();
    List<BillDto> getMyBills();
    List<BillDto> getPendingApproval();
    BillDto approveBill(Long id);
    BillDto rejectBill(Long id, String reason);
}
