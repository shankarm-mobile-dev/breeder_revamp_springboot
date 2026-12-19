package com.suguna.breeder_revamp.service;

import com.suguna.breeder_revamp.dto.*;
import com.suguna.breeder_revamp.model.BranchUser;
import com.suguna.breeder_revamp.model.SugMaiBreederVehicleGateinout;
import com.suguna.breeder_revamp.model.TransferPlace;
import org.springframework.web.multipart.MultipartFile;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public interface TransferService {
    ArrayList<TransferPlace> getTransferPlace(BranchRequest branchRequest);

    ArrayList<TransferPlace.EggItemDetails> getEggItemMaster(BranchRequest branchRequest);

    ArrayList<TransferPlace.FeedItemDetails> getFeedItemMaster(BranchRequest branchRequest);

    ArrayList<TransferPlace.MedicineVaccineDetails> getMedicineVaccineMaster(BranchRequest branchRequest);

    ArrayList<TransferPlace.TransferInHdr> getTransferInHdr(BranchRequest branchRequest);

    String saveTransOut(ArrayList<SUGMAIGPPSTRANS_HDRDto> entry);

    String saveBirdTransOut(ArrayList<SUGMAIGPPSTRANS_HDRDto> entry);

    String saveBirdTransIn(ArrayList<SUGMAIGPPSTRANS_HDRDto> entry);

    /** PHP UpdateLoadDate — marks plan line transferred and sets vehicle loading times when complete. */
    String updateEggLoadDate(EggLoadDateRequest request);

    String saveShedLineTransfer(ShedLineTransferRequest request);

    ArrayList<TransferPlace> getTransferPlanPlace(BranchRequest branchRequest);

    ArrayList<BranchUser> getAllBranch(BranchRequest branchRequest);

    ArrayList<BranchUser.FarmFlockDetails> getFlockDetails(String branchID);

    String saveTransPlan(TransferPlanDto entry);

    ArrayList<TransferPlace.VehicleGateInDetails> getEggGateInDetails(BranchRequest branchRequest);

    ArrayList<TransferPlace.VehicleGateOutDetails> getEggGateOutDetails(BranchRequest branchRequest);

    ArrayList<TransferPlace.HatcheryPlanDetails> getEggHatcheryPlanDetails(BranchRequest branchRequest);

    ArrayList<TransferPlace.TransferPlanDetails> getPlanDetails(BranchRequest branchRequest);

    ArrayList<TransferPlace.EggItemStockDetails> getEggStockDetails(BranchRequest branchRequest);


    String saveGateInDetails(PlanRequest branchRequest, List<MultipartFile> imageFile);

    String saveGateOutDetails(PlanRequest branchRequest, List<MultipartFile> imageFile);

    String changeTransPlan(TransferPlanDto entry);

    VehicleGateInOutDto saveManualGateInDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile);

    String saveManualGateOutDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile);

    ArrayList<SugMaiBreederVehicleGateinout> getManualGateInDetails(BranchRequest branchRequest);

    ArrayList<VehicleGateInOutDto> getManualGateOutDetails(BranchRequest branchRequest);

    ArrayList<VehicleGateInOutDto> getReceivingFarmGateInDetails(BranchRequest branchRequest);

    ArrayList<VehicleGateInOutDto> getToGateOutDetails(BranchRequest branchRequest);

    /** Receiving farm: update TO_GATE_IN_DATE only (use this, not editVehicleGateInOutDetails). */
    VehicleGateInOutDto saveToGateInDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile);

    /** Receiving farm: update TO_GATE_OUT_DATE only. */
    VehicleGateInOutDto saveToGateOutDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile);

    VehicleGateInOutDto saveReceivingFarmGateInDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile);

    ArrayList<VehicleGateInOutDto> getVehicleGateInOutDetails(VehicleGateInOutDto entry);

    String editVehicleGateInOutDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile);

    ArrayList<FromFarmShedTransferDetailsDto> gettranfershedmaster(String branchID);

    String getTransOutPriceCheck(String fromId, String toId, String itemId, String transDate, String flockID);

    ArrayList<TransferPlace.OtherItemDetails> getOtherItemDetails(BranchRequest branchRequest);

    InventoryLocationResponseDto getInventoryLocation(BigDecimal fromBatchId, BigDecimal fromFarmId);

    BranchUser.DailyEntryCompletedDetails getDailyShedEntryDetails(String branchId, String batchId, String flockNo, String shedNo);

    ItemLocationDto getItemLocation(String flockNo, String branchId);
}
