package com.suguna.breeder_revamp.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.suguna.breeder_revamp.dto.*;
import com.suguna.breeder_revamp.model.BranchUser;
import com.suguna.breeder_revamp.service.TransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/transfer/")
public class TransferController {

    @Autowired
    TransferService transferService;
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/getTransferPlace")
    public ResponseDto getTransferPlace(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getTransferPlace(branchRequest));
        return responseDto;
    }

    @PostMapping("/getEggItemMaster")
    public ResponseDto getEggItemMaster(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getEggItemMaster(branchRequest));
        return responseDto;
    }

    @PostMapping("/getFeedItemMaster")
    public ResponseDto getFeedItemMaster(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getFeedItemMaster(branchRequest));
        return responseDto;
    }

    @PostMapping("/getMedicineVaccineMaster")
    public ResponseDto getMedicineVaccineMaster(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getMedicineVaccineMaster(branchRequest));
        return responseDto;
    }

    @PostMapping("/getTransferInHdr")
    public ResponseDto getTransferInHdr(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getTransferInHdr(branchRequest));
        return responseDto;
    }

    @PostMapping("/updateLoadDate")
    public ResponseDto updateLoadDate(@RequestBody EggLoadDateRequest request) {
        ResponseDto responseDto = new ResponseDto();
        try {
            responseDto.setMessage("Updated Successfully.");
            responseDto.setStatusCode(201);
            responseDto.setStatus("Success");
            responseDto.setResult(transferService.updateEggLoadDate(request));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
            responseDto.setResult("400");
        } catch (Exception ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult("500");
        }
        return responseDto;
    }

    @PostMapping("/saveTransOut")
    public ResponseEntity<ResponseDto> saveTransOut(@RequestBody ArrayList<SUGMAIGPPSTRANS_HDRDto> entry) {
        ResponseDto responseDto = new ResponseDto();
        try {
            responseDto.setMessage("Success");
            responseDto.setStatusCode(200);
            responseDto.setStatus("Success");
            responseDto.setResult(transferService.saveTransOut(entry));
            return ResponseEntity.ok(responseDto);
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
            responseDto.setResult("400");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || message.isBlank()) {
                message = "Transfer save failed";
            }
            responseDto.setMessage(message);
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult("500");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseDto);
        }
    }

    @PostMapping({"/saveBirdTransOut"})
    public ResponseEntity<ResponseDto> saveBirdTransOut(@RequestBody ArrayList<SUGMAIGPPSTRANS_HDRDto> entry) {
        ResponseDto responseDto = new ResponseDto();
        try {
            responseDto.setMessage("Success");
            responseDto.setStatusCode(200);
            responseDto.setStatus("Success");
            responseDto.setResult(transferService.saveBirdTransOut(entry));
            return ResponseEntity.ok(responseDto);
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
            responseDto.setResult("400");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || message.isBlank()) {
                message = "Bird transfer out save failed";
            }
            responseDto.setMessage(message);
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult("500");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseDto);
        }
    }

    @PostMapping({"/saveBirdTransIn"})
    public ResponseEntity<ResponseDto> saveBirdTransIn(@RequestBody ArrayList<SUGMAIGPPSTRANS_HDRDto> entry) {
        ResponseDto responseDto = new ResponseDto();
        try {
            responseDto.setMessage("Success");
            responseDto.setStatusCode(200);
            responseDto.setStatus("Success");
            responseDto.setResult(transferService.saveBirdTransIn(entry));
            return ResponseEntity.ok(responseDto);
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
            responseDto.setResult("400");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || message.isBlank()) {
                message = "Bird transfer in save failed";
            }
            responseDto.setMessage(message);
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult("500");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseDto);
        }
    }

    @PostMapping(value = "/saveShedLineTransfer", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseDto saveShedLineTransfer(@RequestBody ShedLineTransferRequest request) {
        ResponseDto responseDto = new ResponseDto();
        try {
            responseDto.setMessage("Shed line transfer saved");
            responseDto.setStatusCode(200);
            responseDto.setStatus("Success");
            responseDto.setResult(transferService.saveShedLineTransfer(request));
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
            responseDto.setResult("400");
        } catch (Exception ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult("500");
        }
        return responseDto;
    }

    @PostMapping("/saveTransPlan")
    public ResponseDto  saveTransPlan(@RequestBody TransferPlanDto entry) throws Exception
    {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        String response = "";
        // if (branchRequest.getActivityName().equalsIgnoreCase("LIVE BIRD OBSERVATION")) {
        responseDto.setResult(transferService.saveTransPlan(entry));
        //}
        return responseDto;
    }

    @PostMapping("/changeTransPlan")
    public ResponseDto  changeTransPlan(@RequestBody TransferPlanDto entry) throws Exception{
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        String response = "";
        // if (branchRequest.getActivityName().equalsIgnoreCase("LIVE BIRD OBSERVATION")) {
        responseDto.setResult(transferService.changeTransPlan(entry));
        //}
        return responseDto;
    }

    @PostMapping("/getTransferPlanPlace")
    public ResponseDto getTransferPlanPlace(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getTransferPlanPlace(branchRequest));
        return responseDto;
    }

    @PostMapping("/getAllBranch")
    public ResponseDto getAllBranch(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getAllBranch(branchRequest));
        return responseDto;
    }

    @PostMapping("/getFlockAndShedLines")
    public ResponseDto getFlockDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getFlockDetails(branchRequest.getBranchID()));
        return responseDto;
    }


    @PostMapping("/getEggGateInDetails")
    public ResponseDto getEggGateInDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getEggGateInDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getEggGateOutDetails")
    public ResponseDto getEggGateOutDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getEggGateOutDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getEggHatcheryPlanDetails")
    public ResponseDto getEggHatcheryPlanDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getEggHatcheryPlanDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getPlanDetails")
    public ResponseDto getPlanDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getPlanDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getEggStockDetails")
    public ResponseDto getEggStockDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getEggStockDetails(branchRequest));
        return responseDto;
    }

    @PostMapping(value = "/saveGateInDetails",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto saveGateInDetails(/*@RequestBody BranchRequest branchRequest*/@RequestParam("entryRequest") String branchRequestJson, @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        PlanRequest branchRequest = null;
        try {
            branchRequest = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, PlanRequest.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        String response = "";
        // if (branchRequest.getActivityName().equalsIgnoreCase("LIVE BIRD OBSERVATION")) {
        responseDto.setResult(transferService.saveGateInDetails(branchRequest,imageFile));
        //}
        return responseDto;
    }

    @PostMapping(value = "/saveGateOutDetails",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto saveGateOutDetails(/*@RequestBody BranchRequest branchRequest*/@RequestParam("entryRequest") String branchRequestJson, @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        PlanRequest branchRequest = null;
        try {
            branchRequest = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, PlanRequest.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        String response = "";
        // if (branchRequest.getActivityName().equalsIgnoreCase("LIVE BIRD OBSERVATION")) {
        responseDto.setResult(transferService.saveGateOutDetails(branchRequest,imageFile));
        //}
        return responseDto;
    }

    @PostMapping("/getManualGateInDetails")
    public ResponseDto getManualGateInDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getManualGateInDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getManualGateOutDetails")
    public ResponseDto getManualGateOutDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getManualGateOutDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getReceivingFarmGateInDetails")
    public ResponseDto getReceivingFarmGateInDetails(@RequestBody BranchRequest branchRequest) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getReceivingFarmGateInDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getToGateOutDetails")
    public ResponseDto getToGateOutDetails(@RequestBody BranchRequest branchRequest) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getToGateOutDetails(branchRequest));
        return responseDto;
    }

    @PostMapping(value = "/saveToGateInDetails", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseDto saveToGateInDetailsJson(@RequestBody VehicleGateInOutDto entry) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        try {
            responseDto.setResult(transferService.saveToGateInDetails(entry, null));
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
        } catch (RuntimeException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
        }
        return responseDto;
    }

    @PostMapping(value = "/saveToGateInDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto saveToGateInDetails(@RequestParam("entryRequest") String branchRequestJson,
                                           @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        VehicleGateInOutDto entry;
        try {
            entry = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, VehicleGateInOutDto.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        try {
            responseDto.setResult(transferService.saveToGateInDetails(entry, imageFile));
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
        }
        return responseDto;
    }

    @PostMapping(value = "/saveToGateOutDetails", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseDto saveToGateOutDetailsJson(@RequestBody VehicleGateInOutDto entry) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        try {
            responseDto.setResult(transferService.saveToGateOutDetails(entry, null));
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
        } catch (RuntimeException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
        }
        return responseDto;
    }

    @PostMapping(value = "/saveToGateOutDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto saveToGateOutDetails(@RequestParam("entryRequest") String branchRequestJson,
                                            @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        VehicleGateInOutDto entry;
        try {
            entry = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, VehicleGateInOutDto.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        try {
            responseDto.setResult(transferService.saveToGateOutDetails(entry, imageFile));
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
        }
        return responseDto;
    }

    @PostMapping(value = "/saveReceivingFarmGateInDetails", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseDto saveReceivingFarmGateInDetailsJson(@RequestBody VehicleGateInOutDto entry) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        try {
            responseDto.setResult(transferService.saveReceivingFarmGateInDetails(entry, null));
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
        } catch (RuntimeException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
        }
        return responseDto;
    }

    @PostMapping(value = "/saveReceivingFarmGateInDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto saveReceivingFarmGateInDetails(@RequestParam("entryRequest") String branchRequestJson,
                                                      @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        VehicleGateInOutDto entry;
        try {
            entry = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, VehicleGateInOutDto.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        try {
            responseDto.setResult(transferService.saveReceivingFarmGateInDetails(entry, imageFile));
        } catch (IllegalArgumentException ex) {
            responseDto.setMessage(ex.getMessage());
            responseDto.setStatusCode(400);
            responseDto.setStatus("Failed");
        }
        return responseDto;
    }

    @PostMapping(value = "/saveManualGateInDetails", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseDto saveManualGateInDetailsJson(@RequestBody VehicleGateInOutDto entry) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.saveManualGateInDetails(entry, null));
        return responseDto;
    }

    @PostMapping(value = "/saveManualGateInDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto saveManualGateInDetails(@RequestParam("entryRequest") String branchRequestJson, @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        VehicleGateInOutDto entry = null;
        try {
            entry = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, VehicleGateInOutDto.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.saveManualGateInDetails(entry, imageFile));
        return responseDto;
    }

    @PostMapping(value = "/saveManualGateOutDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto saveManualGateOutDetails(@RequestParam("entryRequest") String branchRequestJson, @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        VehicleGateInOutDto entry = null;
        try {
            entry = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, VehicleGateInOutDto.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.saveManualGateOutDetails(entry, imageFile));
        return responseDto;
    }

    @PostMapping("/getVehicleGateInOutDetails")
    public ResponseDto getVehicleGateInOutDetails(@RequestBody VehicleGateInOutDto entry)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getVehicleGateInOutDetails(entry));
        return responseDto;
    }

    @PostMapping(value = "/editVehicleGateInOutDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseDto editVehicleGateInOutDetails(@RequestParam("entryRequest") String branchRequestJson, @RequestParam(value = "image", required = false) List<MultipartFile> imageFile) {
        VehicleGateInOutDto entry = null;
        try {
            entry = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(branchRequestJson, VehicleGateInOutDto.class);
        } catch (JsonProcessingException e) {
            System.out.println("Error in parsing " + e.getMessage());
            throw new RuntimeException(e);
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setMessage("Success");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.editVehicleGateInOutDetails(entry, imageFile));
        return responseDto;
    }
    @PostMapping("/gettranfershedmaster")
    public ResponseDto gettranfershedmaster(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.gettranfershedmaster(branchRequest.getBranchID()));
        return responseDto;
    }
    @PostMapping("/getTransOutPriceCheck")
    public ResponseDto getTransOutPriceCheck(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getTransOutPriceCheck(branchRequest.getFromId(),branchRequest.getToId(),branchRequest.getItemId(),branchRequest.getTransDate(),branchRequest.getFlockID()));
        return responseDto;
    }

    @PostMapping("/getOtherItemDetails")
    public ResponseDto getOtherItemDetails(@RequestBody BranchRequest branchRequest)
    {
        ResponseDto responseDto=new ResponseDto();
        responseDto.setMessage("");
        responseDto.setStatusCode(200);
        responseDto.setStatus("Success");
        responseDto.setResult(transferService.getOtherItemDetails(branchRequest));
        return responseDto;
    }

    @PostMapping("/getFromInventoryLocation")
    public ResponseDto getFromInventoryLocation(@RequestBody InventoryLocationRequestDto request) {
        ResponseDto responseDto = new ResponseDto();
        try {
            BigDecimal fromBatchId = request != null ? request.getFromBatchId() : null;
            BigDecimal fromFarmId = request != null ? request.getFromFarmId() : null;
            InventoryLocationResponseDto result = transferService.getInventoryLocation(fromBatchId, fromFarmId);
            if (result != null) {
                responseDto.setMessage("Inventory location fetched successfully");
                responseDto.setStatusCode(200);
                responseDto.setStatus("Success");
                responseDto.setResult(result);
            } else {
                responseDto.setMessage("No inventory location found for specified batch and farm ID");
                responseDto.setStatusCode(404);
                responseDto.setStatus("Failed");
                responseDto.setResult(null);
            }
        } catch (Exception ex) {
            responseDto.setMessage("Error fetching inventory location: " + ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult(null);
        }
        return responseDto;
    }

    @GetMapping("/getFromInventoryLocation")
    public ResponseDto getFromInventoryLocationQuery(
            @RequestParam(value = "fromBatchId", required = false) BigDecimal fromBatchId,
            @RequestParam(value = "fromFarmId", required = false) BigDecimal fromFarmId) {
        InventoryLocationRequestDto request = new InventoryLocationRequestDto(fromBatchId, fromFarmId);
        return getFromInventoryLocation(request);
    }

    @PostMapping("/getDailyShedEntryDetails")
    public ResponseDto getDailyShedEntryDetailsPost(@RequestBody BranchRequest branchRequest) {
        ResponseDto responseDto = new ResponseDto();
        try {
            String branchId = branchRequest != null ? branchRequest.getBranchID() : null;
            String batchId = branchRequest != null ? branchRequest.getBatchID() : null;
            String flockNo = branchRequest != null ? (branchRequest.getFlockNumber() != null ? branchRequest.getFlockNumber() : branchRequest.getFlockID()) : null;
            String shedNo = branchRequest != null ? branchRequest.getShedNo() : null;
            BranchUser.DailyEntryCompletedDetails result = transferService.getDailyShedEntryDetails(branchId, batchId, flockNo, shedNo);
            responseDto.setMessage("Success");
            responseDto.setStatusCode(200);
            responseDto.setStatus("Success");
            responseDto.setResult(result);
        } catch (Exception ex) {
            responseDto.setMessage("Error fetching daily shed entry details: " + ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult(null);
        }
        return responseDto;
    }

    @GetMapping("/getDailyShedEntryDetails")
    public ResponseDto getDailyShedEntryDetails(
            @RequestParam(value = "branchId", required = false) String branchId,
            @RequestParam(value = "batchId", required = false) String batchId,
            @RequestParam(value = "flockNo", required = false) String flockNo,
            @RequestParam(value = "shedNo", required = false) String shedNo)
    {
        ResponseDto responseDto = new ResponseDto();
        try {
            BranchUser.DailyEntryCompletedDetails result = transferService.getDailyShedEntryDetails(branchId, batchId, flockNo, shedNo);
            responseDto.setMessage("Success");
            responseDto.setStatusCode(200);
            responseDto.setStatus("Success");
            responseDto.setResult(result);
        } catch (Exception ex) {
            responseDto.setMessage("Error fetching daily shed entry details: " + ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult(null);
        }
        return responseDto;
    }

    @PostMapping("/getItemLocation")
    public ResponseDto getItemLocationPost(@RequestBody BranchRequest branchRequest) {
        ResponseDto responseDto = new ResponseDto();
        try {
            String branchId = branchRequest != null ? branchRequest.getBranchID() : null;
            String flockNo = branchRequest != null ? (branchRequest.getFlockNumber() != null ? branchRequest.getFlockNumber() : branchRequest.getFlockID()) : null;
            ItemLocationDto result = transferService.getItemLocation(flockNo, branchId);
            if (result != null) {
                responseDto.setMessage("Item location fetched successfully");
                responseDto.setStatusCode(200);
                responseDto.setStatus("Success");
                responseDto.setResult(result);
            } else {
                responseDto.setMessage("No item location found for specified flock and branch ID");
                responseDto.setStatusCode(404);
                responseDto.setStatus("Failed");
                responseDto.setResult(null);
            }
        } catch (Exception ex) {
            responseDto.setMessage("Error fetching item location: " + ex.getMessage());
            responseDto.setStatusCode(500);
            responseDto.setStatus("Failed");
            responseDto.setResult(null);
        }
        return responseDto;
    }


}
