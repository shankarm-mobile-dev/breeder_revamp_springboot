package com.suguna.breeder_revamp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suguna.breeder_revamp.components.FileStorageService;
import com.suguna.breeder_revamp.dto.*;

import com.suguna.breeder_revamp.enums.FileStorageCategory;
import com.suguna.breeder_revamp.model.*;
import com.suguna.breeder_revamp.repositories.*;
import com.suguna.breeder_revamp.utils.ResultSetMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.transaction.Transactional;
import org.hibernate.StaleObjectStateException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Service
public class TransferServiceImpl implements TransferService{
    String fromdateFormat  = "dd-MMM-yyyy HH:mm:ss";
    String fromdateFormat1 = "dd-MMM-yyyy";
    @Autowired
    EntityManager entityManager;

    @Autowired
    FeedInventoryService feedInventoryService;

    @Autowired
    SugMaiGppsTransHdrRepository sugMaiGppsTransHdrRepository;

    @Autowired
    SugMaiGppsTransDtlRepository sugMaiGppsTransDtlRepository;

    @Autowired
    SugMaiGppsTransPlanDtlRepository sugMaiGppsTransPlanDtlRepository;

    @Autowired
    SugMaiGppsTransPlanHdrRepository sugMaiGppsTransPlanHdrRepository;

    @Autowired
    SugEggVehiclePlanDtlRepository sugEggVehiclePlanDtlRepository;

    @Autowired
    BreederVehicleGateInOutRepository breederVehicleGateInOutRepository;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    HousingLineStockService housingLineStockService;

    @Autowired
    SugMaiBreederDailyEntryRepository sugMaiBreederDailyEntryRepository;

    @Autowired
    @Lazy
    private TransferServiceImpl self;

    private static final long DAILY_ENTRY_DEVICE_ID = 123456L;

    @Override
    public ArrayList<TransferPlace> getTransferPlace(BranchRequest branchRequest) {
        ArrayList<TransferPlace> transferPlacesArrayList = new ArrayList<TransferPlace>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getlocmaster");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace transferPlace = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.class);
                transferPlacesArrayList.add(transferPlace);
            }
        } catch (Exception e) {

        }
        return transferPlacesArrayList;

    }

    @Override
    public ArrayList<TransferPlace.EggItemDetails> getEggItemMaster(BranchRequest branchRequest) {
        ArrayList<TransferPlace.EggItemDetails> eggItemDetailsArrayList = new ArrayList<TransferPlace.EggItemDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.geteggitemmaster");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.EggItemDetails eggItemDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.EggItemDetails.class);
                eggItemDetailsArrayList.add(eggItemDetails);
            }
        } catch (Exception e) {

        }
        return eggItemDetailsArrayList;
    }

    @Override
    public ArrayList<TransferPlace.FeedItemDetails> getFeedItemMaster(BranchRequest branchRequest) {
        ArrayList<TransferPlace.FeedItemDetails> feedDetailsArrayList = new ArrayList<TransferPlace.FeedItemDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getFeedItemMaster");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.FeedItemDetails feedDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.FeedItemDetails.class);
                feedDetailsArrayList.add(feedDetails);
            }
        } catch (Exception e) {

        }
        return feedDetailsArrayList;
    }

    @Override
    public ArrayList<TransferPlace.MedicineVaccineDetails> getMedicineVaccineMaster(BranchRequest branchRequest) {
        ArrayList<TransferPlace.MedicineVaccineDetails> medicineVaccineDetailsArrayList = new ArrayList<TransferPlace.MedicineVaccineDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getmedivaccinemaster");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.MedicineVaccineDetails medicineVaccineDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.MedicineVaccineDetails.class);
                medicineVaccineDetailsArrayList.add(medicineVaccineDetails);
            }
        } catch (Exception e) {

        }
        return medicineVaccineDetailsArrayList;
    }

    @Override
    public ArrayList<TransferPlace.TransferInHdr> getTransferInHdr(BranchRequest branchRequest) {
        ArrayList<TransferPlace.TransferInHdr> transferInHdrArrayList = new ArrayList<TransferPlace.TransferInHdr>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getTransferInHdr");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.TransferInHdr transferInHdr = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.TransferInHdr.class);
                transferInHdr.setTransferInDetails(getTransferInDetails(transferInHdr.getFromFarmId(),transferInHdr.getToFarmId(),transferInHdr.getTxnHeaderId()));
                transferInHdrArrayList.add(transferInHdr);
            }
        } catch (Exception e) {

        }
        return transferInHdrArrayList;
    }

    private Date getTxnDateString(String ipdate, String toformate) {
        SimpleDateFormat formatter;
        Date date = null;
        try {
            formatter = new SimpleDateFormat(toformate,Locale.ENGLISH);
            date = formatter.parse(ipdate);

        } catch (ParseException ex) {
            System.out.println(ex.getMessage());

        }
        return date;
    }

    private Object[] getFromInventoryLocation(BigDecimal fromBatchId, BigDecimal fromFarmId) {
        if (fromBatchId == null || fromFarmId == null) {
            return null;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select a.inventory_location_id, a.segment1 as inventory_loc_desc, b.batch_id " +
                                    "  from mtl_item_locations a," +
                                    "       gme_batch_header b," +
                                    "       sug_organization_mv c," +
                                    "       hr_locations_all e" +
                                    " where b.organization_id = a.organization_id" +
                                    "   and nvl(b.attribute4, a.segment1) = a.segment1" +
                                    "   and a.organization_id = c.branch_id" +
                                    "   and b.organization_id = c.branch_id" +
                                    "   and b.attribute_category <> 'None'" +
                                    "   and a.organization_id = e.inventory_organization_id" +
                                    "   and e.location_id = c.hr_location_id" +
                                    "   and not exists (select 1 from fm_form_mst x" +
                                    "                    where x.formula_no like '%CONVERSION%'" +
                                    "                      and x.formula_id = b.formula_id)" +
                                    "   and nvl(a.attribute4, 1) = 1" +
                                    "   and b.batch_id = ?1" +
                                    "   and b.organization_id = ?2" +
                                    "   and rownum = 1")
                    .setParameter(1, fromBatchId)
                    .setParameter(2, fromFarmId)
                    .getResultList();
            if (rows == null || rows.isEmpty()) {
                return null;
            }
            return rows.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public InventoryLocationResponseDto getInventoryLocation(BigDecimal fromBatchId, BigDecimal fromFarmId) {
        Object[] row = getFromInventoryLocation(fromBatchId, fromFarmId);
        if (row == null || row.length < 2) {
            return null;
        }
        BigDecimal invLocId = row[0] != null ? new BigDecimal(row[0].toString()) : null;
        String invLocDesc = row[1] != null ? row[1].toString() : null;
        BigDecimal resBatchId = row.length > 2 && row[2] != null ? new BigDecimal(row[2].toString()) : null;

        return new InventoryLocationResponseDto(invLocId, invLocDesc, resBatchId);
    }

    private BigDecimal parseBigDecimal(String val) {
        if (val == null || val.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(val.trim());
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public String saveTransOut(ArrayList<SUGMAIGPPSTRANS_HDRDto> entry) {
        String fromdateFormat = "DD-MM-YYYY hh:mm:ss";
        String fromdateFormat1 = "dd-MM-yyyy";
        try {
            if (entry == null || entry.isEmpty()) {
                throw new IllegalArgumentException("Transfer payload is empty");
            }
            for (SUGMAIGPPSTRANS_HDRDto FarmDto : entry) {
                if (FarmDto.getDetails() == null || FarmDto.getDetails().isEmpty()) {
                    throw new IllegalArgumentException("Transfer details are required");
                }
                String HDR = "0";//getSUGMAIGPPSTRANS_HDR(FarmDto.DEVICEID, FarmDto.txn_header_id, FarmDto.entry_creation_date);
                if (HDR.equals("0")) {
                    SugMaiGppsTransHdr sugmaigppstransHdrModels = new SugMaiGppsTransHdr();
                    sugmaigppstransHdrModels.setDEVICE_ID(new BigDecimal("123456"));
                    sugmaigppstransHdrModels.setEMPCODE(FarmDto.getEmpcode());
                    sugmaigppstransHdrModels.setFROM_FARM_ID(FarmDto.getFrom_farm_id());
                    sugmaigppstransHdrModels.setFROM_FARM_NAME(FarmDto.getFrom_farm_name());
                    sugmaigppstransHdrModels.setTO_FARM_ID(FarmDto.getTo_farm_id());
                    //sugmaigppstransHdrModels.setTXN_HEADER_ID(new BigDecimal(FarmDto.txn_header_id));
                    sugmaigppstransHdrModels.setTRANS_TYPE(FarmDto.getTransfer_type());
                    /*if(FarmDto.getTransfer_type().equals("IN"))
                    {
                        sugmaigppstransHdrModels.setTXN_HEADER_ID(Long.parseLong((FarmDto.txn_header_id)));
                    }*/
                    sugmaigppstransHdrModels.setTXN_DATE(getTxnDateString(FarmDto.getTxn_date(), fromdateFormat1));
                    sugmaigppstransHdrModels.setVEHICLE_NO(FarmDto.getVehicle_no());
                    sugmaigppstransHdrModels.setOUT_PASS_NO(FarmDto.getOut_pass_no());
                    sugmaigppstransHdrModels.setRECEIVER_NAME(FarmDto.getReceiver_name());
                    sugmaigppstransHdrModels.setTRANS_REASON(resolveHeaderTransferType(FarmDto));
                    sugmaigppstransHdrModels.setENTRY_CREATION_DATE(new Date());
                    sugmaigppstransHdrModels.setCREATED_DATE(new Date());
                    sugmaigppstransHdrModels.setPOSTED_FLAG(FarmDto.getPostedflg());
                    sugmaigppstransHdrModels.setPOST_TO_ERP(FarmDto.getPost_to_ERP());
                    sugmaigppstransHdrModels.setLOCATION_TYPE(FarmDto.getLocation_TYPE());
                    sugmaigppstransHdrModels.setTXN_TIME(FarmDto.getTxn_time());
                    sugmaigppstransHdrModels.setVEHICLE_TYPE(FarmDto.getVehicletype());
                    sugmaigppstransHdrModels.setTRANS_MODE(FarmDto.getTransportmode());
                    sugmaigppstransHdrModels.setTRAY_NOS(FarmDto.getTraynumber());
                    sugmaigppstransHdrModels.setBOX_NOS(FarmDto.getBoxnumber());
                    sugmaigppstransHdrModels.setPACK_MATERIAL(FarmDto.getPackmaterial());
                    sugmaigppstransHdrModels.setPLAN_DTL_ID(Long.parseLong(String.valueOf(FarmDto.getPid())));
                    sugmaigppstransHdrModels.setSOURCE_APP("NEW");
//                    applyPlanDtlIdFromPid(FarmDto, sugmaigppstransHdrModels);
                    if (isBirdTransferOut(FarmDto) || isBirdTransferIn(FarmDto)) {
                        applyBirdTransferHdrFlockAndType(FarmDto, sugmaigppstransHdrModels);
                    }
                    if (isTransferIn(FarmDto.getTransfer_type())) {
                        enrichTransferInHdrFromOut(FarmDto, sugmaigppstransHdrModels);
                        sugmaigppstransHdrModels.setPOST_TO_ERP("N");
                    }
                    assignTxnHeaderId(sugmaigppstransHdrModels, FarmDto);
                    entityManager.persist(sugmaigppstransHdrModels);
                    SugMaiGppsTransHdr sugmaigppstransHdrModels1 = sugmaigppstransHdrModels;
                    long txn_id=0;
                    txn_id=sugmaigppstransHdrModels1.getTXN_HEADER_ID();
                    Set<Long> usedLineIds = new HashSet<>();
                    int detailIndex = 0;
                    for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto FarmDto1 : FarmDto.getDetails()) {
                        String Dtl = "0";//getTransferoutDtl(FarmDto.DEVICEID, FarmDto.txn_header_id, FarmDto.txn_line_id, FarmDto.entry_creation_date);
                        if (Dtl.equals("0")) {
                            SugMaiGppsTransDtl sugMaiGppsTransDtlModels = new SugMaiGppsTransDtl();
                            sugMaiGppsTransDtlModels.setDEVICE_ID(new BigDecimal("123456"));
                            sugMaiGppsTransDtlModels.setTXN_HEADER_ID(txn_id);
                            assignTxnLineId(sugMaiGppsTransDtlModels, FarmDto1, FarmDto.getTransfer_type(), detailIndex, usedLineIds);
                            detailIndex++;
                            sugMaiGppsTransDtlModels.setFROM_FARM_ID(FarmDto1.getFrom_farm_id());
                            sugMaiGppsTransDtlModels.setTO_FARM_ID(FarmDto1.getTo_farm_id());
                            BigDecimal fromFarmId =  FarmDto.getFrom_farm_id();
                            Object[] fromLocation = getFromInventoryLocation(FarmDto1.getFrom_batch_id(), fromFarmId);
                            if("BIRD".equalsIgnoreCase(String.valueOf(FarmDto1.getTxn_type()).trim())) {
                                // Prefer payload/gettranfershedmaster inventory id (attribute4=2).
                                // Do not overwrite with housing attribute4=1 locator when app already sent one.
                                if (FarmDto1.getFrom_inventory_location_id() != null
                                        && FarmDto1.getFrom_inventory_location_id().signum() > 0) {
                                    sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(FarmDto1.getFrom_inventory_location_id());
                                    sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(FarmDto1.getFrom_inventory_loc_desc());
                                } else if (fromLocation != null) {
                                    if (fromLocation[0] instanceof Number) {
                                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(
                                                BigDecimal.valueOf(((Number) fromLocation[0]).longValue()));
                                    }
                                    sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(
                                            fromLocation[1] == null ? null : String.valueOf(fromLocation[1]));
                                } else {
                                    sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(FarmDto1.getFrom_inventory_location_id());
                                    sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(FarmDto1.getFrom_inventory_loc_desc());
                                }
                            }
                            else {
                                sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(FarmDto1.getFrom_inventory_location_id());
                                sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(FarmDto1.getFrom_inventory_loc_desc());
                            }
                            sugMaiGppsTransDtlModels.setFROM_BATCH_ID(normalizeBatchId(FarmDto1.getFrom_batch_id()));
                            sugMaiGppsTransDtlModels.setTO_BATCH_ID(normalizeBatchId(FarmDto1.getTo_batch_id()));
                            sugMaiGppsTransDtlModels.setTXN_TYPE(FarmDto1.getTxn_type());
                            if("BIRD".equalsIgnoreCase(String.valueOf(FarmDto1.getTxn_type()).trim()))
                            {
                                String birdType = FarmDto1.getBird_type() == null ? "F" : FarmDto1.getBird_type().trim();
                                sugMaiGppsTransDtlModels.setBIRD_TYPE(birdType.isEmpty() ? "F" : birdType.substring(0, 1).toUpperCase(Locale.ENGLISH));
                                sugMaiGppsTransDtlModels.setITEM_DESC("NA");
                                sugMaiGppsTransDtlModels.setFLOCK_NO(detailFlockNo(FarmDto1));
                                sugMaiGppsTransDtlModels.setTYPE(clipTransHdrTypeColumn(detailTransReason(FarmDto1)));
                            }
                            else
                            {
                                String birdType = FarmDto1.getBird_type();
                                sugMaiGppsTransDtlModels.setBIRD_TYPE(
                                        birdType == null || birdType.isBlank() ? null : birdType.trim());
                                sugMaiGppsTransDtlModels.setITEM_DESC(FarmDto1.getItem_desc());
                            }

                            sugMaiGppsTransDtlModels.setITEM_ID(FarmDto1.getItem_id());
                            String locType = FarmDto1.getLocation_TYPE();
                            if("HATCHERY".equalsIgnoreCase(String.valueOf(locType).trim())) {
                                sugMaiGppsTransDtlModels.setTO_INVENTORY_LOCATION_ID(Long.valueOf(get_locator_inv_id(String.valueOf(FarmDto1.getTo_farm_id()))));
                            }
                            else if (FarmDto1.getTo_inventory_location_id() != null && FarmDto1.getTo_inventory_location_id() > 0)
                            {
                                sugMaiGppsTransDtlModels.setTO_INVENTORY_LOCATION_ID(FarmDto1.getTo_inventory_location_id());
                            }
                            sugMaiGppsTransDtlModels.setUOM(FarmDto1.getUom());
                            sugMaiGppsTransDtlModels.setSTOCK_QTY(FarmDto1.getStock_qty());
                            sugMaiGppsTransDtlModels.setQTY(FarmDto1.getQty());
                            sugMaiGppsTransDtlModels.setDAYS(FarmDto1.getDays());
                            sugMaiGppsTransDtlModels.setRECEIVING_QTY(FarmDto1.getReceiving_qty());
                            sugMaiGppsTransDtlModels.setDIFF_QTY(FarmDto1.getDiff_qty());
                            sugMaiGppsTransDtlModels.setENTRY_CREATION_DATE(new Date());
                            sugMaiGppsTransDtlModels.setCREATED_DATE(new Date());
                            sugMaiGppsTransDtlModels.setPOSTED_FLAG(FarmDto1.getPostedflg());
                            sugMaiGppsTransDtlModels.setAGE(FarmDto1.getAge());
                            sugMaiGppsTransDtlModels.setPOST_TO_ERP(FarmDto1.getPost_to_ERP());
                            String lot = FarmDto1.getLotnumber();
                            sugMaiGppsTransDtlModels.setLOTNUMBER(lot == null || lot.isBlank() ? null : lot.trim());
                           // sugMaiGppsTransDtlModels.setLOCATION_TYPE(FarmDto1.getLocation_TYPE());
                            if (!Objects.equals(FarmDto1.getLaydate(), "NA")) {
                                sugMaiGppsTransDtlModels.setLAY_DATE(getTxnDateString(FarmDto1.getLaydate(), fromdateFormat1));
                            }
                            if(!"HATCHERY".equalsIgnoreCase(String.valueOf(locType).trim())) {
                                sugMaiGppsTransDtlModels.setLOCATION_TYPE(locType);
                            }
                            sugMaiGppsTransDtlModels.setTXN_TIME(FarmDto1.getTXN_TIME());
                            String breed = FarmDto1.getBreedname();
                            sugMaiGppsTransDtlModels.setBREEDNAME(breed == null || breed.isBlank() ? null : breed.trim());
                            sugMaiGppsTransDtlModels.setFROM_LINE_NAME(FarmDto1.getFromLine());
                            sugMaiGppsTransDtlModels.setTO_LINE_NAME(FarmDto1.getToLine());
                            sugMaiGppsTransDtlModels.setFROM_SIDE_NAME(FarmDto1.getFromSide());
                            sugMaiGppsTransDtlModels.setTO_SIDE_NAME(FarmDto1.getToSide());
                          /*  if(!FarmDto1.getLaydate().isEmpty()) {
                                sugMaiGppsTransDtlModels.setLAY_DATE(getTxnDateString(FarmDto1.getLaydate(), fromdateFormat1));
                            }*/
                            saveTransDtlRecord(sugMaiGppsTransDtlModels);

                            if (!isTransferIn(FarmDto.getTransfer_type()) && "BIRD".equalsIgnoreCase(String.valueOf(FarmDto1.getTxn_type()).trim())
                                    && FarmDto1.getQty() != null && FarmDto1.getQty().doubleValue() > 0) {
                                String fromLine = FarmDto1.getFromLine();
                                String fromSide = FarmDto1.getFromSide();
                                String shedNo = sugMaiGppsTransDtlModels.getFROM_INVENTORY_LOC_DESC();
                                if (shedNo == null || shedNo.isBlank()) {
                                    shedNo = FarmDto1.getFrom_inventory_loc_desc();
                                }
                                String flockId = sugMaiGppsTransDtlModels.getFLOCK_NO();
                                long qty = FarmDto1.getQty().longValue();
                                String sex = sugMaiGppsTransDtlModels.getBIRD_TYPE();

                                if (fromLine != null && !fromLine.isBlank()
                                        && fromSide != null && !fromSide.isBlank()
                                        && shedNo != null && !shedNo.isBlank()
                                        && flockId != null && !flockId.isBlank()) {
                                    String fc = farmCode(String.valueOf(FarmDto.getFrom_farm_id()));
                                    if (fc == null || fc.isBlank()) {
                                        fc = FarmDto.getFrom_farm_name();
                                    }
                                    try {
                                        housingLineStockService.reduceNormalBirds(
                                                flockId,
                                                fc,
                                                shedNo,
                                                fromLine,
                                                fromSide,
                                                sex,
                                                qty,
                                                "BIRD_TRANS_OUT",
                                                sugmaigppstransHdrModels.getTXN_DATE() != null ? sugmaigppstransHdrModels.getTXN_DATE() : new Date(),
                                                FarmDto.getEmpcode(),
                                                txn_id,
                                                sugmaigppstransHdrModels.getTRANS_REASON(),
                                                "NORMAL",
                                                null
                                        );
                                    } catch (Exception lineEx) {
                                        System.err.println("Housing line stock reduction failed for saveTransOut: " + lineEx.getMessage());
                                        lineEx.printStackTrace();
                                    }
                                }
                            }

                        } else {

                        }
                    }
                    entityManager.flush();
                    int detailCount = FarmDto.getDetails().size();
                    System.out.println("saveTransOut OK TXN_HEADER_ID="
                            + sugmaigppstransHdrModels1.getTXN_HEADER_ID()
                            + " TRANS_TYPE=" + FarmDto.getTransfer_type()
                            + " detailLines=" + detailCount);
                    try {
                        self.runVehicleGateSideEffectsAfterTransSave(
                                FarmDto, isTransferIn(FarmDto.getTransfer_type()));
                    } catch (Exception gateEx) {
                        System.err.println("Gate side-effect failed (transfer rows committed): "
                                + gateEx.getMessage());
                        gateEx.printStackTrace();
                    }
                    if (!isTransferIn(FarmDto.getTransfer_type()) && isBirdTransferOut(FarmDto)) {
                        try {
                            postBirdTransferOutDailyEntry(sugmaigppstransHdrModels1, FarmDto);
                        } catch (Exception postEx) {
                            System.err.println("TRANSFER_ALL failed (transfer saved): " + postEx.getMessage());
                            postEx.printStackTrace();
                        }
                        markTransPlanHdrInactiveAfterBirdTransOut(FarmDto, sugmaigppstransHdrModels1);
                    }
                } else {

                }
                applyEggLoadDateAfterTransferOut(FarmDto);
            }
        } catch (Exception e) {
            String msg = rootCauseMessage(e);
            System.out.println("Error in saveTransOut: " + msg);
            e.printStackTrace();
            throw new IllegalStateException("Transfer save failed: " + msg, e);
        }
        return "200";
    }

    /**
     * Gate updates use saveAndFlush; run in a new transaction after HDR/DTL flush so a gate failure
     * cannot mark the main transfer transaction rollback-only (silent lost rows).
     */
    @org.springframework.transaction.annotation.Transactional(propagation = Propagation.REQUIRES_NEW)
    public void runVehicleGateSideEffectsAfterTransSave(SUGMAIGPPSTRANS_HDRDto farmDto, boolean transferIn) {
        if (transferIn) {
            updateVehicleGateInOutInStatusForTransIn(farmDto);
        } else {
            updateVehicleGateInOutForTransOut(farmDto);
        }
    }

    private static String rootCauseMessage(Throwable throwable) {
        if (throwable == null) {
            return "Unknown error";
        }
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        if (root.getMessage() != null && !root.getMessage().isBlank()) {
            return root.getMessage().trim();
        }
        return throwable.getMessage() != null ? throwable.getMessage().trim() : throwable.toString();
    }

    /**
     * Bird transfer OUT from plan: mobile sends plan TXN_HEADER_ID as pid/planId — mark plan header inactive.
     */
    private void markTransPlanHdrInactiveAfterBirdTransOut(SUGMAIGPPSTRANS_HDRDto farmDto,
                                                           SugMaiGppsTransHdr savedTransHdr) {
        if (!isBirdTransferOut(farmDto)) {
            return;
        }
        Long planHdrId = resolveBirdTransferPlanHdrTxnId(farmDto, savedTransHdr);
        if (planHdrId == null || planHdrId <= 0) {
            System.out.println("TRANS_PLAN_HDR STATUS=I skipped: plan header not resolved. pid="
                    + resolvePidForTransOut(farmDto) + " birdPlanTxnHeaderId="
                    + farmDto.getBirdPlanTxnHeaderId() + " planId="
                    + farmDto.getPlanId() + " plan_dtl_id="
                    + (savedTransHdr != null ? savedTransHdr.getPLAN_DTL_ID() : null));
            return;
        }
        if (!sugMaiGppsTransPlanHdrRepository.existsById(planHdrId)) {
            Long fallback = lookupActiveBirdTransPlanHdrByTransfer(farmDto);
            if (fallback != null) {
                System.out.println("TRANS_PLAN_HDR STATUS=I: remapped unknown plan id " + planHdrId + " -> " + fallback);
                planHdrId = fallback;
            }
        }
        if (!sugMaiGppsTransPlanHdrRepository.existsById(planHdrId)) {
            System.out.println("TRANS_PLAN_HDR STATUS=I skipped: no plan header TXN_HEADER_ID=" + planHdrId);
            return;
        }
        try {
            int updatedRows = entityManager.createNativeQuery(
                            "update sug.sug_mai_gpps_trans_plan_hdr h" +
                                    " set h.status = 'I', h.updation_date = sysdate" +
                                    " where h.txn_header_id = ?1" +
                                    " and nvl(upper(trim(h.status)), 'A') <> 'I'")
                    .setParameter(1, planHdrId)
                    .executeUpdate();
            if (updatedRows == 0) {
                updatedRows = sugMaiGppsTransPlanHdrRepository.updateentry(String.valueOf(planHdrId), "I");
            }
            entityManager.flush();
            System.out.println("TRANS_PLAN_HDR STATUS=I TXN_HEADER_ID=" + planHdrId + " updatedRows=" + updatedRows);
        } catch (Exception e) {
            System.out.println("Error in markTransPlanHdrInactiveAfterBirdTransOut: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * pid/planId from mobile is usually SUG_MAI_GPPS_TRANS_PLAN_HDR.TXN_HEADER_ID (txnHeaderId).
     * Fallback: TRANS_HDR.PLAN_DTL_ID or plan line TXN_LINE_ID → parent header.
     */
    private Long resolveBirdTransferPlanHdrTxnId(SUGMAIGPPSTRANS_HDRDto farmDto, SugMaiGppsTransHdr savedTransHdr) {
        for (String candidate : resolveBirdPlanTxnHeaderIdCandidates(farmDto, savedTransHdr)) {
            try {
                long id = parsePayloadId(candidate);
                if (isVehicleGateInId(id) && !sugMaiGppsTransPlanHdrRepository.existsById(id)) {
                    continue;
                }
                if (sugMaiGppsTransPlanHdrRepository.existsById(id)) {
                    return id;
                }
                Long hdrFromLine = lookupBirdTransPlanHdrIdByPlanLineId(id);
                if (hdrFromLine != null && sugMaiGppsTransPlanHdrRepository.existsById(hdrFromLine)) {
                    return hdrFromLine;
                }
            } catch (NumberFormatException ignored) {
                // try next candidate
            }
        }
        Long byFlockRoute = lookupActiveBirdTransPlanHdrByTransfer(farmDto);
        if (byFlockRoute != null) {
            return byFlockRoute;
        }
        return null;
    }

    private boolean isVehicleGateInId(long id) {
        try {
            return breederVehicleGateInOutRepository.existsById(id);
        } catch (Exception e) {
            return false;
        }
    }

    private List<String> resolveBirdPlanTxnHeaderIdCandidates(SUGMAIGPPSTRANS_HDRDto farmDto,
                                                              SugMaiGppsTransHdr savedTransHdr) {
        List<String> candidates = new ArrayList<>();
        if (farmDto.getBirdPlanTxnHeaderId() != null && !farmDto.getBirdPlanTxnHeaderId().isBlank()) {
            candidates.add(farmDto.getBirdPlanTxnHeaderId().trim());
        }
        String pid = resolvePidForTransOut(farmDto);
        if (farmDto.getPlanId() != null && !farmDto.getPlanId().isBlank()) {
            String planId = farmDto.getPlanId().trim();
            if (!candidates.contains(planId) && !(isVehicleGateInIdSafe(planId)
                    && !sugMaiGppsTransPlanHdrExists(planId))) {
                candidates.add(planId);
            }
        }
        if (savedTransHdr != null && savedTransHdr.getPLAN_DTL_ID() != null
                && savedTransHdr.getPLAN_DTL_ID() > 0) {
            String planRef = String.valueOf(savedTransHdr.getPLAN_DTL_ID());
            if (!candidates.contains(planRef)) {
                candidates.add(planRef);
            }
        }
        if (pid != null && !pid.isBlank() && !"1".equals(pid.trim())
                && !(isVehicleGateInIdSafe(pid) && !sugMaiGppsTransPlanHdrExists(pid))) {
            if (!candidates.contains(pid.trim())) {
                candidates.add(pid.trim());
            }
        }
        return candidates;
    }

    private boolean isVehicleGateInIdSafe(String idText) {
        try {
            return isVehicleGateInId(parsePayloadId(idText));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean sugMaiGppsTransPlanHdrExists(String idText) {
        try {
            return sugMaiGppsTransPlanHdrRepository.existsById(parsePayloadId(idText));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private Long lookupActiveBirdTransPlanHdrByTransfer(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto == null || farmDto.getFrom_farm_id() == null) {
            return null;
        }
        String flock = resolveHeaderFlockNo(farmDto);
        if (isUnresolvedFlock(flock)) {
            return null;
        }
        BigDecimal toFarm = farmDto.getTo_farm_id();
        if (toFarm == null && farmDto.getDetails() != null) {
            for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl : farmDto.getDetails()) {
                if (dtl.getTo_farm_id() != null) {
                    toFarm = dtl.getTo_farm_id();
                    break;
                }
            }
        }
        try {
            var query = entityManager.createNativeQuery(
                            "select txn_header_id from (" +
                                    " select h.txn_header_id" +
                                    "   from sug.sug_mai_gpps_trans_plan_hdr h" +
                                    "  where h.from_farm_id = ?1" +
                                    "    and nvl(upper(trim(h.status)), 'A') = 'A'" +
                                    "    and (upper(trim(nvl(h.trans_type, ' '))) = 'BIRD'" +
                                    "         or h.flock_no is not null or h.flock_id is not null)" +
                                    "    and (h.flock_no = ?2 or h.flock_id = ?2)" +
                                    (toFarm != null ? "    and h.to_farm_id = ?3" : "") +
                                    "  order by h.txn_header_id desc)" +
                                    " where rownum = 1")
                    .setParameter(1, farmDto.getFrom_farm_id())
                    .setParameter(2, flock.trim());
            if (toFarm != null) {
                query.setParameter(3, toFarm);
            }
            Object result = query.getSingleResult();
            if (result instanceof Number) {
                return ((Number) result).longValue();
            }
            return result == null ? null : Long.parseLong(String.valueOf(result));
        } catch (Exception e) {
            return null;
        }
    }

    private Long lookupBirdTransPlanHdrIdByPlanLineId(long planLineOrHdrId) {
        try {
            Object hdrId = entityManager.createNativeQuery(
                            "select d.txn_header_id from sug.sug_mai_gpps_trans_plan_dtl d" +
                                    " where d.txn_line_id = ?1 and rownum = 1")
                    .setParameter(1, planLineOrHdrId)
                    .getSingleResult();
            if (hdrId instanceof Number) {
                return ((Number) hdrId).longValue();
            }
            return hdrId == null ? null : Long.parseLong(String.valueOf(hdrId));
        } catch (Exception e) {
            return null;
        }
    }

    private void applyEggLoadDateAfterTransferOut(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getDetails() == null || farmDto.getDetails().isEmpty()) {
            return;
        }
        boolean hasEgg = farmDto.getDetails().stream()
                .anyMatch(d -> d.getTxn_type() != null && "EGG".equalsIgnoreCase(d.getTxn_type().trim()));
        if (!hasEgg) {
            return;
        }
        String transid = farmDto.getTransid();
        if (transid == null || transid.isBlank()) {
            System.out.println("Egg transfer out: transid missing — plan TRANSFER_ENTRY_FLAG not updated");
            return;
        }
        EggLoadDateRequest request = new EggLoadDateRequest();
        request.setTransid(transid.trim());
        request.setId(resolvePidForTransOut(farmDto));
        request.setLoadstartdate(farmDto.getLoadstartdate());
        request.setLoadenddate(farmDto.getLoadenddate());
        try {
            updateEggLoadDate(request);
        } catch (Exception e) {
            // Transfer header/lines must still commit; mobile also calls POST /updateLoadDate (PHP flow).
            System.out.println("applyEggLoadDateAfterTransferOut: " + e.getMessage());
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public String updateEggLoadDate(EggLoadDateRequest request) {
        if (request == null || request.getTransid() == null || request.getTransid().isBlank()) {
            throw new IllegalArgumentException("transid (TRANS_LINE_ID) is required");
        }
        Long transLineId = parsePayloadId(request.getTransid().trim());

        int lineRows = executePlanLineFlagUpdate(transLineId);
        System.out.println("updateEggLoadDate TRANS_LINE_ID=" + transLineId + " rowsUpdated=" + lineRows);
        if (lineRows == 0) {
            throw new IllegalStateException(
                    "No SUG_EGG_COLL_PLAN_LINES row updated for TRANS_LINE_ID=" + transLineId);
        }

        Long planDtlId = resolvePlanDtlIdForLoadDate(request.getId(), transLineId);
        if (planDtlId == null) {
            System.out.println("updateEggLoadDate: PLAN_DTL_ID not resolved — loading dates skipped");
            entityManager.flush();
            return "200";
        }

        long pendingCount = countPendingTransferEntryForPlanDtl(planDtlId);
        System.out.println("updateEggLoadDate PLAN_DTL_ID=" + planDtlId + " pendingTransferLines=" + pendingCount);

        if (pendingCount == 0
                && request.getLoadstartdate() != null && !request.getLoadstartdate().isBlank()
                && request.getLoadenddate() != null && !request.getLoadenddate().isBlank()) {
            Date loadingStart = parseGateDate(request.getLoadstartdate().trim());
            Date loadingEnd = parseGateDate(request.getLoadenddate().trim());
            if (loadingStart == null || loadingEnd == null) {
                throw new IllegalArgumentException("Invalid loading start or end date/time");
            }
            if (loadingEnd.before(loadingStart)) {
                throw new IllegalArgumentException("Loading end time cannot be earlier than loading start time");
            }
            int vehicleRows = executeVehiclePlanLoadingDateUpdate(planDtlId, loadingStart, loadingEnd);
            System.out.println("updateEggLoadDate vehicle plan rowsUpdated=" + vehicleRows);
        }

        entityManager.flush();
        return "200";
    }

    private int executePlanLineFlagUpdate(Long transLineId) {
        String[] tables = {"SUG_EGG_COLL_PLAN_LINES", "SUG.SUG_EGG_COLL_PLAN_LINES"};
        for (String table : tables) {
            int rows = entityManager.createNativeQuery(
                            "UPDATE " + table + " SET TRANSFER_ENTRY_FLAG = 'A' WHERE TRANS_LINE_ID = :transLineId")
                    .setParameter("transLineId", transLineId)
                    .executeUpdate();
            if (rows > 0) {
                return rows;
            }
        }
        return 0;
    }

    private int executeVehiclePlanLoadingDateUpdate(Long planDtlId, Date loadingStart, Date loadingEnd) {
        java.sql.Timestamp startTs = new java.sql.Timestamp(loadingStart.getTime());
        java.sql.Timestamp endTs = new java.sql.Timestamp(loadingEnd.getTime());
        String[] tables = {"SUG_EGG_VEHICLE_PLAN_DTL", "SUG.SUG_EGG_VEHICLE_PLAN_DTL"};
        for (String table : tables) {
            int rows = entityManager.createNativeQuery(
                            "UPDATE " + table + """
                                     SET ACTUAL_LOADING_START_DATE = :startDate,
                                         ACTUAL_LOADING_END_DATE = :endDate
                                   WHERE PLAN_DTL_ID = :planDtlId""")
                    .setParameter("startDate", startTs)
                    .setParameter("endDate", endTs)
                    .setParameter("planDtlId", planDtlId)
                    .executeUpdate();
            if (rows > 0) {
                return rows;
            }
        }
        return 0;
    }

    private long countPendingTransferEntryForPlanDtl(Long planDtlId) {
        String sql = """
                SELECT COUNT(1)
                  FROM SUG_EGG_VEHICLE_PLAN_HDR a,
                       SUG_EGG_VEHICLE_PLAN_DTL b,
                       SUG_EGG_COLL_PLAN_HDR c,
                       SUG_EGG_COLL_PLAN_LINES d,
                       SUG_EGG_COLL_PLAN_LINE_DTL e
                 WHERE a.TRANS_ID = b.TRANS_ID
                   AND b.TRANS_ID = c.TRANS_ID
                   AND e.TRANS_LINE_ID = d.TRANS_LINE_ID
                   AND e.TRANS_ID = b.TRANS_ID
                   AND d.TRANSFER_ENTRY_FLAG = 'P'
                   AND b.PLAN_DTL_ID = :planDtlId
                """;
        Object count = entityManager.createNativeQuery(sql)
                .setParameter("planDtlId", planDtlId)
                .getSingleResult();
        if (count instanceof Number) {
            return ((Number) count).longValue();
        }
        return Long.parseLong(String.valueOf(count));
    }

    private Long resolvePlanDtlIdForLoadDate(String planDtlIdFromPayload, Long transLineId) {
        if (planDtlIdFromPayload != null && !planDtlIdFromPayload.isBlank() && !"1".equals(planDtlIdFromPayload.trim())) {
            try {
                return parsePayloadId(planDtlIdFromPayload.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        try {
            Object result = entityManager.createNativeQuery(
                            "SELECT PLAN_DTL_ID FROM SUG_EGG_VEHICLE_PLAN_DTL WHERE TRANS_LINE_ID = :transLineId AND ROWNUM = 1")
                    .setParameter("transLineId", transLineId)
                    .getSingleResult();
            if (result instanceof Number) {
                return ((Number) result).longValue();
            }
            return Long.parseLong(String.valueOf(result));
        } catch (Exception e) {
            try {
                Object result = entityManager.createNativeQuery(
                                "SELECT PLAN_DTL_ID FROM SUG.SUG_EGG_VEHICLE_PLAN_DTL WHERE TRANS_LINE_ID = :transLineId AND ROWNUM = 1")
                        .setParameter("transLineId", transLineId)
                        .getSingleResult();
                if (result instanceof Number) {
                    return ((Number) result).longValue();
                }
                return Long.parseLong(String.valueOf(result));
            } catch (Exception ex) {
                return null;
            }
        }
    }

    @Override
    @Transactional
    public String saveShedLineTransfer(ShedLineTransferRequest request) {
        if (request == null || request.getLines() == null || request.getLines().isEmpty()) {
            throw new IllegalArgumentException("Transfer lines are required");
        }
        String farmCode = farmCode(request.getBranchID());
        Date txnDate = parseTransferDate(request.getTxnDate());
        long pairSeed = System.currentTimeMillis();
        int index = 0;
        for (ShedLineTransferRequest.LineMove line : request.getLines()) {
            long qty = housingLineStockService.parseQty(line.getQty());
            Long batchId = line.getBatchId() == null || line.getBatchId().isBlank() ? null : Long.valueOf(line.getBatchId().trim());
            Long age = line.getAge() == null || line.getAge().isBlank() ? null : Long.valueOf(line.getAge().trim());
            Long branchId = request.getBranchID() == null || request.getBranchID().isBlank() ? null : Long.valueOf(request.getBranchID().trim());
            housingLineStockService.transferShedLine(
                    line.getFlockId(),
                    farmCode,
                    line.getFromShed(),
                    line.getFromLine(),
                    line.getFromSide(),
                    line.getToShed(),
                    line.getToLine(),
                    line.getToSide(),
                    line.getSex(),
                    qty,
                    txnDate,
                    request.getUserCode(),
                    branchId,
                    batchId,
                    age,
                    pairSeed + "-" + index);
            index++;
        }

        if (skipGppsTransHdrOnShedLineSave(request)) {
            System.out.println("saveShedLineTransfer: placement-only / transfer IN — stock moves only, skipping GPPS OUT hdr");
            return "200";
        }

        SugMaiGppsTransHdr header = new SugMaiGppsTransHdr();
        header.setDEVICE_ID(new BigDecimal("123456"));
        header.setEMPCODE(request.getUserCode());
        header.setFROM_FARM_ID(new BigDecimal(request.getFromFarmId() == null ? request.getBranchID() : request.getFromFarmId()));
        header.setFROM_FARM_NAME(farmName(request.getBranchID()));
        header.setTO_FARM_ID(header.getFROM_FARM_ID());
        header.setTRANS_TYPE("OUT");
        header.setTXN_DATE(txnDate);
        header.setTRANS_REASON(request.getTransferReason());
        header.setENTRY_CREATION_DATE(new Date());
        header.setCREATED_DATE(new Date());
        header.setPOSTED_FLAG("N");
        header.setPOST_TO_ERP("N");
        header.setLOCATION_TYPE("SHED");
        header.setSOURCE_APP("NEW");
        if (request.getLines() != null && !request.getLines().isEmpty()) {
            ShedLineTransferRequest.LineMove first = request.getLines().get(0);
            if (first.getFlockId() != null && !first.getFlockId().isBlank()) {
                header.setFLOCK_NO(first.getFlockId().trim());
            }
        }
        String shedReason = request.getTransferReason();
        if (shedReason != null && !shedReason.isBlank()) {
            header.setTYPE(clipTransHdrTypeColumn(shedReason));
            header.setTRANS_REASON(shedReason.trim());
        }
        header.setTXN_HEADER_ID(getNextTransHeaderSeq());
        header = sugMaiGppsTransHdrRepository.save(header);

        for (ShedLineTransferRequest.LineMove line : request.getLines()) {
            SugMaiGppsTransDtl detail = new SugMaiGppsTransDtl();
            detail.setDEVICE_ID(new BigDecimal("123456"));
            detail.setTXN_HEADER_ID(header.getTXN_HEADER_ID());
            detail.setTXN_LINE_ID(getNextTransDtlSeq());
            detail.setFROM_FARM_ID(header.getFROM_FARM_ID());
            detail.setTO_FARM_ID(header.getTO_FARM_ID());
            detail.setFROM_INVENTORY_LOC_DESC(line.getFromShed());
            if (line.getBatchId() != null && !line.getBatchId().isBlank()) {
                detail.setFROM_BATCH_ID(new BigDecimal(line.getBatchId().trim()));
            }
            detail.setTXN_TYPE("BIRD");
            detail.setBIRD_TYPE(housingLineStockService.normalizeSex(line.getSex()));
            detail.setITEM_DESC("NA");
            detail.setUOM("EA");
            detail.setQTY(new BigDecimal(line.getQty()));
            detail.setENTRY_CREATION_DATE(new Date());
            detail.setCREATED_DATE(new Date());
            detail.setPOSTED_FLAG("N");
            detail.setPOST_TO_ERP("N");
            detail.setLOCATION_TYPE("SHED");
            detail.setFROM_LINE_NAME(line.getFromLine());
            detail.setTO_LINE_NAME(line.getToLine());
            detail.setFROM_SIDE_NAME(line.getFromSide());
            detail.setTO_SIDE_NAME(line.getToSide());
            if (line.getAge() != null && !line.getAge().isBlank()) {
                detail.setAGE(new BigDecimal(line.getAge().trim()));
            }
            if (line.getFlockId() != null && !line.getFlockId().isBlank()) {
                detail.setFLOCK_NO(line.getFlockId().trim());
            }
            if (request.getTransferReason() != null && !request.getTransferReason().isBlank()) {
                detail.setTYPE(clipTransHdrTypeColumn(request.getTransferReason()));
            }
            saveTransDtlRecord(detail);
        }
        postShedLineBirdTransferOutDailyEntry(header, request);
        return "200";
    }

    /**
     * Transfer IN merge calls this for shed/line placement only (no from-shed on lines).
     * Bird transfer OUT shed moves always send fromShed — those still get GPPS OUT hdr + daily.
     */
    private boolean skipGppsTransHdrOnShedLineSave(ShedLineTransferRequest request) {
        if (request.isForTransferIn()) {
            return true;
        }
        if (request.getLines() == null || request.getLines().isEmpty()) {
            return false;
        }
        boolean receivingPlacementOnly = request.getLines().stream()
                .allMatch(TransferServiceImpl::isReceivingShedPlacementLine);
        if (!receivingPlacementOnly) {
            return false;
        }
        boolean hasToPlacement = request.getLines().stream()
                .anyMatch(line -> line.getToShed() != null && !line.getToShed().isBlank());
        return hasToPlacement;
    }

    private static boolean isReceivingShedPlacementLine(ShedLineTransferRequest.LineMove line) {
        if (line == null) {
            return false;
        }
        return isBlankLineLoc(line.getFromShed())
                && isBlankLineLoc(line.getFromLine())
                && isBlankLineLoc(line.getFromSide());
    }

    private static boolean isBlankLineLoc(String value) {
        return value == null || value.isBlank();
    }

    private void postBirdTransferOutDailyEntry(SugMaiGppsTransHdr header, SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (!isBirdTransferOut(farmDto)) {
            System.out.println("TRANSFER_ALL: skipped (not bird transfer OUT)");
            return;
        }
        if (header == null || farmDto == null || farmDto.getDetails() == null || farmDto.getDetails().isEmpty()) {
            System.out.println("TRANSFER_ALL: skipped (header/details null)");
            return;
        }
        System.out.println("TRANSFER_ALL post start txn_header_id=" + header.getTXN_HEADER_ID()
                + " details=" + farmDto.getDetails().size());
        Map<String, BirdTransferBatchAggregate> groups = aggregateBirdTransferBatches(
                farmDto.getDetails(), farmDto.getFrom_farm_id());
        if (groups.isEmpty()) {
            System.out.println("TRANSFER_ALL: no BIRD groups — check txn_type, from_batch_id, flockNo");
            return;
        }
        Date txnDate = header.getTXN_DATE() != null ? header.getTXN_DATE()
                : getTxnDateString(farmDto.getTxn_date(), "dd-MM-yyyy");
        if (txnDate == null) {
            txnDate = new Date();
        }
        long txnHeaderId = header.getTXN_HEADER_ID();
        String branchCodeHeader = farmDto.getFrom_farm_name();
        for (BirdTransferBatchAggregate group : groups.values()) {
            insertTransferAllDailyEntryNative(txnHeaderId, txnDate, farmDto.getEmpcode(), group, branchCodeHeader);
        }
    }

    private void postShedLineBirdTransferOutDailyEntry(SugMaiGppsTransHdr header, ShedLineTransferRequest request) {
        if (header == null || request == null || request.getLines() == null || request.getLines().isEmpty()) {
            return;
        }
        Map<String, BirdTransferBatchAggregate> groups = new LinkedHashMap<>();
        BigDecimal fromFarmId = header.getFROM_FARM_ID();
        for (ShedLineTransferRequest.LineMove line : request.getLines()) {
            BigDecimal batchId = parseBatchId(line.getBatchId());
            String shed = line.getFromShed();
            String flockNo = line.getFlockId();
            if (batchId == null && (shed == null || shed.isBlank()) && (flockNo == null || flockNo.isBlank())) {
                continue;
            }
            String key = batchKey(batchId) + "|" + normalizeKey(shed) + "|" + normalizeKey(flockNo);
            BirdTransferBatchAggregate agg = groups.computeIfAbsent(
                    key, k -> new BirdTransferBatchAggregate(batchId, fromFarmId, shed, flockNo, null));
            long qty = housingLineStockService.parseQty(line.getQty());
            String sex = housingLineStockService.normalizeSex(line.getSex());
            if ("M".equals(sex)) {
                agg.transferMale += qty;
            } else if ("F".equals(sex)) {
                agg.transferFemale += qty;
            }
            if (line.getAge() != null && !line.getAge().isBlank()) {
                try {
                    long age = Long.parseLong(line.getAge().trim());
                    if (age > agg.age) {
                        agg.age = age;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (groups.isEmpty()) {
            return;
        }
        Date txnDate = header.getTXN_DATE() != null ? header.getTXN_DATE() : new Date();
        long txnHeaderId = header.getTXN_HEADER_ID();
        for (BirdTransferBatchAggregate group : groups.values()) {
            insertTransferAllDailyEntryNative(txnHeaderId, txnDate, request.getUserCode(), group, null);
        }
    }

    private Map<String, BirdTransferBatchAggregate> aggregateBirdTransferBatches(
            List<SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto> details,
            BigDecimal defaultFromFarmId) {
        Map<String, BirdTransferBatchAggregate> groups = new LinkedHashMap<>();
        for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl : details) {
            if (dtl.getTxn_type() == null || !"BIRD".equalsIgnoreCase(dtl.getTxn_type().trim())) {
                continue;
            }
            BigDecimal fromFarm = dtl.getFrom_farm_id() != null ? dtl.getFrom_farm_id() : defaultFromFarmId;
            if (fromFarm == null) {
                continue;
            }
            BigDecimal batchId = normalizeBatchId(dtl.getFrom_batch_id());
            String flockNo = detailFlockNo(dtl);
            String shed = dtl.getFrom_inventory_loc_desc();
            BigDecimal invLoc = positiveId(dtl.getFrom_inventory_location_id());
            final BigDecimal batchIdFinal = batchId;
            final BigDecimal fromFarmId = fromFarm;
            final String shedCode = shed;
            final String flockFinal = flockNo;
            final BigDecimal invLocFinal = invLoc;
            String key = batchKey(batchIdFinal) + "|" + normalizeKey(shedCode) + "|" + normalizeKey(flockFinal)
                    + "|" + batchKey(invLocFinal);
            BirdTransferBatchAggregate agg = groups.computeIfAbsent(
                    key, k -> new BirdTransferBatchAggregate(batchIdFinal, fromFarmId, shedCode, flockFinal, invLocFinal));
            long qty = dtl.getQty() == null ? 0L : dtl.getQty().longValue();
            String bird = dtl.getBird_type() == null ? "" : dtl.getBird_type().trim().toUpperCase(Locale.ENGLISH);
            if (bird.startsWith("M")) {
                agg.transferMale += qty;
            } else if (bird.startsWith("F")) {
                agg.transferFemale += qty;
            }
            if (dtl.getAge() != null && dtl.getAge().longValue() > agg.age) {
                agg.age = dtl.getAge().longValue();
            }
        }
        return groups;
    }

    /**
     * Insert TRANSFER_ALL with native SQL (same pattern as post_day_close_daily_entry for
     * location_code / inventory_location_id — housing locator nvl(attribute4,1)=1, not transfer shed master).
     */
    private void insertTransferAllDailyEntryNative(long txnHeaderId,
                                                   Date txnDate,
                                                   String empCode,
                                                   BirdTransferBatchAggregate group,
                                                   String branchCodeFromHeader) {
        if (group == null || group.fromFarmId == null) {
            System.out.println("TRANSFER_ALL skipped: fromFarmId null");
            return;
        }

        String flockNo = !isUnresolvedFlock(group.flockNo) ? group.flockNo.trim() : null;
        if (isUnresolvedFlock(flockNo)) {
            BatchDailyEntryContext shedCtx = resolveDailyEntryForTransfer(group);
            if (shedCtx != null && !isUnresolvedFlock(shedCtx.flockNo)) {
                flockNo = shedCtx.flockNo.trim();
            }
            if (isUnresolvedFlock(flockNo)) {
                flockNo = lookupFlockFromHousing(group.fromFarmId, group.shedCode);
            }
        }
        if (isUnresolvedFlock(flockNo)) {
            System.out.println("TRANSFER_ALL skipped: flock missing. payloadFlock=" + group.flockNo);
            return;
        }

        long entryBatchId = group.batchId != null ? group.batchId.longValue() : 0L;
        if (entryBatchId <= 0) {
            entryBatchId = resolveBatchIdForTransfer(
                    group.fromFarmId, flockNo, group.inventoryLocationId, group.shedCode);
        }
        if (entryBatchId <= 0) {
            System.out.println("TRANSFER_ALL skipped: batch_id unresolved for flock=" + flockNo
                    + " branch=" + group.fromFarmId + " invLoc=" + group.inventoryLocationId
                    + " shed=" + group.shedCode + " (payload from_batch_id was 0)");
            return;
        }

        if (transferAllDailyEntryExists(txnHeaderId, entryBatchId)) {
            System.out.println("TRANSFER_ALL already exists mtl_report_id=" + txnHeaderId + " batch_id=" + entryBatchId);
            return;
        }

        String batchNo = lookupBatchNo(entryBatchId);
        long branchId = group.fromFarmId.longValue();
        String shedCode = group.shedCode != null ? group.shedCode.trim() : null;

        String shedFromBatch = lookupShedNoFromBatchHeader(entryBatchId, group.fromFarmId, flockNo);
        String locationCode = firstNonBlank(shedFromBatch, shedCode);

        BatchDailyEntryContext dayCloseLoc =
                lookupDayCloseStyleLocationForDailyEntry(group.fromFarmId, flockNo, locationCode, entryBatchId);
        String branchCode = firstNonBlank(branchCodeFromHeader, lookupBranchName(group.fromFarmId));
        Long invLocId = null;
        if (dayCloseLoc != null) {
            if (shedFromBatch == null || shedFromBatch.isBlank()) {
                if (dayCloseLoc.locationCode != null && !dayCloseLoc.locationCode.isBlank()) {
                    locationCode = dayCloseLoc.locationCode.trim();
                }
            }
            if (dayCloseLoc.inventoryLocationId != null && dayCloseLoc.inventoryLocationId > 0) {
                invLocId = dayCloseLoc.inventoryLocationId;
            }
            if (dayCloseLoc.batchNo != null && !dayCloseLoc.batchNo.isBlank()) {
                batchNo = dayCloseLoc.batchNo;
            }
            if (dayCloseLoc.branchCode != null && !dayCloseLoc.branchCode.isBlank()) {
                branchCode = dayCloseLoc.branchCode.trim();
            }
        }
        if (invLocId == null || invLocId <= 0) {
            Object[] housingLoc = getFromInventoryLocation(BigDecimal.valueOf(entryBatchId), group.fromFarmId);
            if (housingLoc != null) {
                if (housingLoc[0] instanceof Number) {
                    invLocId = ((Number) housingLoc[0]).longValue();
                }
                if ((locationCode == null || locationCode.isBlank()) && housingLoc[1] != null) {
                    locationCode = String.valueOf(housingLoc[1]).trim();
                }
            }
        }
        if (locationCode == null || locationCode.isBlank()) {
            locationCode = shedCode;
        }
        if (invLocId == null || invLocId <= 0) {
            invLocId = lookupInventoryLocationByShedAndBranch(branchId, locationCode);
        }

        Long dailyTxnId = findDailyHeaderTxnId(flockNo, txnDate, entryBatchId);
        if (dailyTxnId != null) {
            markDailyHeaderUnposted(dailyTxnId, txnDate);
        } else {
            dailyTxnId = txnHeaderId;
        }

        Number nextReportId = sugMaiBreederDailyEntryRepository.getNextReportId();
        long reportId = nextReportId.longValue();

        try {
            int rows = entityManager.createNativeQuery(
                            "insert into sug.sug_mai_breeder_daily_entry (" +
                                    " txn_id, report_id, device_id, branch_id, branch_code, location_code," +
                                    " inventory_location_id, emp_code, txn_type, txn_date, batch_no, batch_id," +
                                    " flock_no, age, transfer_male, transfer_female, mtl_report_id," +
                                    " flock_liquid, posted_flag, entry_creation_date)" +
                                    " values (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8, 'TRANSFER_ALL', ?9, ?10, ?11," +
                                    " ?12, ?13, ?14, ?15, ?16, 'N', 'N', sysdate)")
                    .setParameter(1, dailyTxnId)
                    .setParameter(2, reportId)
                    .setParameter(3, DAILY_ENTRY_DEVICE_ID)
                    .setParameter(4, branchId)
                    .setParameter(5, branchCode)
                    .setParameter(6, locationCode)
                    .setParameter(7, invLocId)
                    .setParameter(8, empCode)
                    .setParameter(9, txnDate)
                    .setParameter(10, batchNo)
                    .setParameter(11, entryBatchId)
                    .setParameter(12, flockNo)
                    .setParameter(13, group.age)
                    .setParameter(14, group.transferMale)
                    .setParameter(15, group.transferFemale)
                    .setParameter(16, txnHeaderId)
                    .executeUpdate();
            entityManager.flush();
            System.out.println("TRANSFER_ALL inserted rows=" + rows + " report_id=" + reportId
                    + " batch_id=" + entryBatchId + " flock=" + flockNo + " branch_id=" + branchId
                    + " loc=" + locationCode + " inv_loc=" + invLocId);
        } catch (Exception e) {
            System.out.println("TRANSFER_ALL SQL insert failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean transferAllDailyEntryExists(long txnHeaderId, long batchId) {
        try {
            Number count = (Number) entityManager.createNativeQuery(
                            "select count(1) from sug.sug_mai_breeder_daily_entry a " +
                                    "where a.txn_type = 'TRANSFER_ALL' " +
                                    "and a.mtl_report_id = ?1 and a.batch_id = ?2")
                    .setParameter(1, txnHeaderId)
                    .setParameter(2, batchId)
                    .getSingleResult();
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private Long findDailyHeaderTxnId(String flockNo, Date txnDate, long batchId) {
        if (flockNo == null || txnDate == null) {
            return null;
        }
        try {
            Object result = entityManager.createNativeQuery(
                            "select txn_id from (" +
                                    "select a.txn_id from sug.sug_mai_breeder_daily_entry a " +
                                    "where a.txn_type = 'HEADER' " +
                                    "and a.flock_no = ?1 " +
                                    "and trunc(a.txn_date) = trunc(?2) " +
                                    "and a.batch_id = ?3 " +
                                    "order by a.report_id desc) where rownum = 1")
                    .setParameter(1, flockNo)
                    .setParameter(2, txnDate)
                    .setParameter(3, batchId)
                    .getSingleResult();
            if (result instanceof Number) {
                return ((Number) result).longValue();
            }
            return Long.parseLong(String.valueOf(result));
        } catch (Exception e) {
            return null;
        }
    }

    private void markDailyHeaderUnposted(long dailyTxnId, Date txnDate) {
        try {
            entityManager.createNativeQuery(
                            "update sug.sug_mai_breeder_daily_entry a " +
                                    "set a.posted_flag = 'N' " +
                                    "where a.txn_id = ?1 and trunc(a.txn_date) = trunc(?2)")
                    .setParameter(1, dailyTxnId)
                    .setParameter(2, txnDate)
                    .executeUpdate();
        } catch (Exception e) {
            System.out.println("markDailyHeaderUnposted: " + e.getMessage());
        }
    }

    private static final String TRANSFER_SHED_MASTER_SELECT =
            " select a.inventory_location_id," +
                    "        a.organization_id," +
                    "        a.segment1," +
                    "        nvl(decode(b.attribute2, null, b.attribute1, b.attribute1 || '-' || b.attribute2), 'none') flock_no," +
                    "        b.batch_id," +
                    "        b.batch_no," +
                    "        c.branch_name";

    private static final String TRANSFER_SHED_MASTER_FROM =
            "   from mtl_item_locations a" +
                    "   left join gme_batch_header b" +
                    "     on b.organization_id = a.organization_id" +
                    "    and b.attribute4 = a.segment1" +
                    "    and b.batch_status = 2" +
                    "   left join sug_organization_mv c" +
                    "     on c.branch_id = a.organization_id" +
                    "  where a.disable_date is null" +
                    "    and a.organization_id = ?1" +
                    "    and a.segment1 not like '%:TL%'" +
                    "    and nvl(a.attribute4, 2) = 2" +
                    "    and upper(a.description) not like '%TRANS%LOSS%'";

    /**
     * Resolve daily-entry header fields using gettranfershedmaster rules, with batch/flock fallbacks.
     */
    private BatchDailyEntryContext resolveDailyEntryForTransfer(BirdTransferBatchAggregate group) {
        if (group == null || group.fromFarmId == null) {
            return null;
        }
        BatchDailyEntryContext ctx = null;
        if (group.inventoryLocationId != null) {
            ctx = lookupTransferShedMaster(group.fromFarmId, null, group.batchId, group.inventoryLocationId);
        }
        if (ctx == null && group.shedCode != null && !group.shedCode.isBlank()) {
            ctx = lookupTransferShedMaster(group.fromFarmId, group.shedCode, group.batchId, null);
            if (ctx == null) {
                ctx = lookupTransferShedMaster(group.fromFarmId, group.shedCode, null, null);
            }
        }
        if (ctx == null && group.batchId != null) {
            ctx = lookupBatchDailyEntryContext(group.fromFarmId, group.batchId);
        }
        if (ctx == null && group.flockNo != null && !group.flockNo.isBlank()) {
            ctx = lookupBatchDailyEntryByFlock(group.fromFarmId, group.flockNo.trim());
        }
        if (ctx != null && isUnresolvedFlock(ctx.flockNo) && group.flockNo != null && !group.flockNo.isBlank()) {
            ctx.flockNo = group.flockNo.trim();
        }
        if ((ctx == null || ctx.branchCode == null || ctx.branchCode.isBlank()) && group.fromFarmId != null) {
            if (ctx == null) {
                ctx = new BatchDailyEntryContext();
                ctx.branchId = group.fromFarmId.longValue();
                ctx.locationCode = group.shedCode;
            }
            ctx.branchCode = lookupBranchName(group.fromFarmId);
        }
        return ctx;
    }

    private BatchDailyEntryContext lookupTransferShedMaster(BigDecimal fromFarmId,
                                                            String shedCode,
                                                            BigDecimal preferredBatchId,
                                                            BigDecimal inventoryLocationId) {
        if (fromFarmId == null) {
            return null;
        }
        String segment1 = shedCode;
        if ((segment1 == null || segment1.isBlank()) && preferredBatchId != null) {
            Object[] loc = getFromInventoryLocation(preferredBatchId, fromFarmId);
            if (loc != null && loc[1] != null) {
                segment1 = String.valueOf(loc[1]);
            }
        }
        if ((segment1 == null || segment1.isBlank())
                && (inventoryLocationId == null || inventoryLocationId.signum() <= 0)) {
            return null;
        }
        try {
            StringBuilder sql = new StringBuilder(
                    "select inventory_location_id, organization_id, segment1, flock_no, batch_id, batch_no, branch_name from (" +
                            TRANSFER_SHED_MASTER_SELECT +
                            ", case when ?3 is not null and b.batch_id = ?3 then 0 else 1 end batch_rank" +
                            TRANSFER_SHED_MASTER_FROM);
            if (inventoryLocationId != null && inventoryLocationId.signum() > 0) {
                sql.append(" and a.inventory_location_id = ?2");
            } else {
                sql.append(" and (a.segment1 = ?2 or upper(trim(a.segment1)) = upper(trim(?2)))");
            }
            sql.append(" and (?3 is null or b.batch_id is null or b.batch_id = ?3)");
            sql.append(" order by batch_rank) where rownum = 1");

            var query = entityManager.createNativeQuery(sql.toString())
                    .setParameter(1, fromFarmId);
            if (inventoryLocationId != null && inventoryLocationId.signum() > 0) {
                query.setParameter(2, inventoryLocationId);
            } else {
                query.setParameter(2, segment1);
            }
            query.setParameter(3, preferredBatchId != null && preferredBatchId.signum() > 0 ? preferredBatchId : null);

            @SuppressWarnings("unchecked")
            List<Object[]> rows = query.getResultList();
            if (rows != null && !rows.isEmpty()) {
                return mapTransferShedMasterRow(rows.get(0));
            }
        } catch (Exception e) {
            System.out.println("lookupTransferShedMaster: " + e.getMessage());
        }
        return null;
    }

    private BatchDailyEntryContext lookupBatchDailyEntryContext(BigDecimal fromFarmId, BigDecimal batchId) {
        if (fromFarmId == null || batchId == null || batchId.signum() <= 0) {
            return null;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select a.inventory_location_id, b.organization_id, a.segment1," +
                                    " decode(b.attribute2, null, b.attribute1, b.attribute1 || '-' || b.attribute2)," +
                                    " b.batch_id, b.batch_no, c.branch_name" +
                                    " from gme_batch_header b" +
                                    " left join mtl_item_locations a" +
                                    "   on a.organization_id = b.organization_id" +
                                    "  and (b.attribute4 = a.segment1 or nvl(b.attribute4, a.segment1) = a.segment1)" +
                                    "  and a.disable_date is null" +
                                    "  and nvl(a.attribute4, 2) = 2" +
                                    " left join sug_organization_mv c on c.branch_id = b.organization_id" +
                                    " where b.batch_id = ?1 and b.organization_id = ?2 and b.batch_status = 2" +
                                    " and rownum = 1")
                    .setParameter(1, batchId)
                    .setParameter(2, fromFarmId)
                    .getResultList();
            if (rows != null && !rows.isEmpty()) {
                return mapTransferShedMasterRow(rows.get(0));
            }
        } catch (Exception e) {
            System.out.println("lookupBatchDailyEntryContext: " + e.getMessage());
        }
        return null;
    }

    private BatchDailyEntryContext lookupBatchDailyEntryByFlock(BigDecimal fromFarmId, String flockNo) {
        if (fromFarmId == null || flockNo == null || flockNo.isBlank()) {
            return null;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select a.inventory_location_id, b.organization_id, a.segment1," +
                                    " decode(b.attribute2, null, b.attribute1, b.attribute1 || '-' || b.attribute2)," +
                                    " b.batch_id, b.batch_no, c.branch_name" +
                                    " from gme_batch_header b" +
                                    " left join mtl_item_locations a" +
                                    "   on a.organization_id = b.organization_id" +
                                    "  and b.attribute4 = a.segment1" +
                                    "  and a.disable_date is null" +
                                    "  and nvl(a.attribute4, 2) = 2" +
                                    " left join sug_organization_mv c on c.branch_id = b.organization_id" +
                                    " where b.organization_id = ?1" +
                                    " and b.batch_status = 2" +
                                    " and decode(b.attribute2, null, b.attribute1, b.attribute1 || '-' || b.attribute2) = ?2" +
                                    " and rownum = 1")
                    .setParameter(1, fromFarmId)
                    .setParameter(2, flockNo)
                    .getResultList();
            if (rows != null && !rows.isEmpty()) {
                return mapTransferShedMasterRow(rows.get(0));
            }
        } catch (Exception e) {
            System.out.println("lookupBatchDailyEntryByFlock: " + e.getMessage());
        }
        return null;
    }

    /**
     * When mobile sends from_batch_id = 0 (plan transfer), resolve batch from flock + shed master / inv loc.
     */
    private long resolveBatchIdForTransfer(BigDecimal farmId,
                                         String flockNo,
                                         BigDecimal inventoryLocationId,
                                         String shedCode) {
        if (farmId == null) {
            return 0L;
        }
        if (!isUnresolvedFlock(flockNo)) {
            BatchDailyEntryContext byFlock = lookupBatchDailyEntryByFlock(farmId, flockNo);
            if (byFlock != null && byFlock.batchId != null && byFlock.batchId > 0) {
                return byFlock.batchId;
            }
        }
        if (inventoryLocationId != null && inventoryLocationId.signum() > 0) {
            Long byInv = lookupBatchIdByInventoryLocation(farmId, inventoryLocationId, flockNo);
            if (byInv != null && byInv > 0) {
                return byInv;
            }
        }
        BatchDailyEntryContext byShed = lookupTransferShedMaster(
                farmId, shedCode, null, inventoryLocationId);
        if (byShed != null && byShed.batchId != null && byShed.batchId > 0) {
            return byShed.batchId;
        }
        return 0L;
    }

    private Long lookupBatchIdByInventoryLocation(BigDecimal farmId,
                                                  BigDecimal inventoryLocationId,
                                                  String flockNo) {
        try {
            String sql = "select batch_id from (" +
                    " select b.batch_id" +
                    "   from mtl_item_locations a" +
                    "   join gme_batch_header b" +
                    "     on b.organization_id = a.organization_id" +
                    "    and b.attribute4 = a.segment1" +
                    "    and b.batch_status = 2" +
                    "  where a.organization_id = ?1" +
                    "    and a.inventory_location_id = ?2" +
                    "    and a.disable_date is null" +
                    "    and nvl(a.attribute4, 2) = 2";
            if (!isUnresolvedFlock(flockNo)) {
                sql += "    and decode(b.attribute2, null, b.attribute1, b.attribute1 || '-' || b.attribute2) = ?3";
            }
            sql += "  order by b.batch_id desc) where rownum = 1";

            var query = entityManager.createNativeQuery(sql)
                    .setParameter(1, farmId)
                    .setParameter(2, inventoryLocationId);
            if (!isUnresolvedFlock(flockNo)) {
                query.setParameter(3, flockNo.trim());
            }
            Object result = query.getSingleResult();
            if (result instanceof Number) {
                return ((Number) result).longValue();
            }
            return result == null ? null : Long.parseLong(String.valueOf(result));
        } catch (Exception e) {
            return null;
        }
    }

    private String lookupBranchName(BigDecimal branchId) {
        if (branchId == null) {
            return null;
        }
        try {
            Object name = entityManager.createNativeQuery(
                            "select branch_name from sug_organization_mv where branch_id = ?1 and rownum = 1")
                    .setParameter(1, branchId)
                    .getSingleResult();
            return name == null ? null : String.valueOf(name);
        } catch (Exception e) {
            return null;
        }
    }

    private String lookupFlockFromHousing(BigDecimal branchId, String shedCode) {
        if (branchId == null || shedCode == null || shedCode.isBlank()) {
            return null;
        }
        try {
            Object flock = entityManager.createNativeQuery(
                            "select flock_id from (" +
                                    " select h.flock_id from sug.sug_mai_gpps_housing_shed h," +
                                    "        sug_organization_mv o" +
                                    "  where o.branch_id = ?1" +
                                    "    and (h.farm_code = o.branch_code or h.farm_code = o.branch_name)" +
                                    "    and h.shed_no = ?2" +
                                    "  order by h.txn_date desc) where rownum = 1")
                    .setParameter(1, branchId)
                    .setParameter(2, shedCode.trim())
                    .getSingleResult();
            return flock == null ? null : String.valueOf(flock);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Shed for daily entry: GME_BATCH_HEADER.ATTRIBUTE4 for batch + flock (+ org).
     * Example: batch 9283318, flock 12155GHA1126237 → BI5:SHED 02.
     */
    private String lookupShedNoFromBatchHeader(long batchId, BigDecimal organizationId, String flockNo) {
        if (batchId <= 0 || organizationId == null || isUnresolvedFlock(flockNo)) {
            return null;
        }
        try {
            Object shed = entityManager.createNativeQuery(
                            "select a.attribute4 from gme_batch_header a" +
                                    " where a.batch_id = ?1" +
                                    " and a.organization_id = ?2" +
                                    " and a.batch_status = 2" +
                                    " and decode(a.attribute2, null, a.attribute1, a.attribute1 || '-' || a.attribute2) = ?3" +
                                    " and rownum = 1")
                    .setParameter(1, batchId)
                    .setParameter(2, organizationId)
                    .setParameter(3, flockNo.trim())
                    .getSingleResult();
            if (shed == null) {
                return null;
            }
            String text = String.valueOf(shed).trim();
            return text.isEmpty() ? null : text;
        } catch (Exception e) {
            try {
                Object shed = entityManager.createNativeQuery(
                                "select a.attribute4 from gme_batch_header a" +
                                        " where a.batch_id = ?1" +
                                        " and a.organization_id = ?2" +
                                        " and a.attribute1 = ?3" +
                                        " and rownum = 1")
                        .setParameter(1, batchId)
                        .setParameter(2, organizationId)
                        .setParameter(3, flockNo.trim())
                        .getSingleResult();
                return shed == null ? null : String.valueOf(shed).trim();
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    /**
     * Same as post_day_close_daily_entry fn_inventory_loc — segment1 + organization_id only.
     */
    private Long lookupInventoryLocationByShedAndBranch(long branchId, String shedSegment) {
        if (shedSegment == null || shedSegment.isBlank() || branchId <= 0) {
            return null;
        }
        try {
            Object id = entityManager.createNativeQuery(
                            "select inventory_location_id from (" +
                                    " select t.inventory_location_id" +
                                    "   from mtl_item_locations t" +
                                    "  where t.segment1 = ?1" +
                                    "    and t.organization_id = ?2" +
                                    "    and t.disable_date is null" +
                                    "  order by t.inventory_location_id) where rownum = 1")
                    .setParameter(1, shedSegment.trim())
                    .setParameter(2, branchId)
                    .getSingleResult();
            if (id instanceof Number) {
                return ((Number) id).longValue();
            }
            return id == null ? null : Long.parseLong(String.valueOf(id));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Resolves branch_code (branch_name), segment1 location_code, inventory_location_id, batch_no
     * using the same join/filters as post_day_close_daily_entry / post_culling_daily_entry.
     */
    private BatchDailyEntryContext lookupDayCloseStyleLocationForDailyEntry(BigDecimal branchId,
                                                                            String flockNo,
                                                                            String shedCode,
                                                                            long batchId) {
        if (branchId == null || isUnresolvedFlock(flockNo)) {
            return null;
        }
        String shed = shedCode == null ? null : shedCode.trim();
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select branch_name, segment1, inventory_location_id, batch_no from (" +
                                    " select c.branch_name," +
                                    "        a.segment1," +
                                    "        a.inventory_location_id," +
                                    "        b.batch_no," +
                                    "        case when ?4 > 0 and b.batch_id = ?4 then 0 when ?4 > 0 then 1 else 0 end batch_rank," +
                                    "        case when ?3 is not null and a.segment1 = ?3 then 0 else 1 end shed_rank" +
                                    "   from mtl_item_locations  a," +
                                    "        gme_batch_header    b," +
                                    "        sug_organization_mv c," +
                                    "        hr_locations_all    e" +
                                    "  where b.organization_id = a.organization_id" +
                                    "    and nvl(b.attribute4, a.segment1) = a.segment1" +
                                    "    and b.batch_status = 2" +
                                    "    and a.organization_id = c.branch_id" +
                                    "    and b.organization_id = c.branch_id" +
                                    "    and b.attribute_category <> 'None'" +
                                    "    and a.organization_id = e.inventory_organization_id" +
                                    "    and e.location_id = c.hr_location_id" +
                                    "    and not exists (select 1 from fm_form_mst x" +
                                    "                     where x.formula_no like '%CONVERSION%'" +
                                    "                       and x.formula_id = b.formula_id)" +
                                    "    and b.batch_id not in (select aa.batch_id from sug.sug_mai_breeder_daily_entry aa" +
                                    "                            where aa.txn_type = 'WBC')" +
                                    "    and nvl(a.attribute4, 1) = 1" +
                                    "    and decode(b.attribute2, null, b.attribute1, b.attribute1 || '-' || b.attribute2) = ?1" +
                                    "    and b.organization_id = ?2" +
                                    "  order by batch_rank, shed_rank)" +
                                    " where rownum = 1")
                    .setParameter(1, flockNo.trim())
                    .setParameter(2, branchId)
                    .setParameter(3, shed)
                    .setParameter(4, batchId)
                    .getResultList();
            if (rows == null || rows.isEmpty()) {
                return null;
            }
            Object[] row = rows.get(0);
            BatchDailyEntryContext ctx = new BatchDailyEntryContext();
            ctx.branchCode = row[0] == null ? null : String.valueOf(row[0]);
            ctx.locationCode = row[1] == null ? null : String.valueOf(row[1]);
            if (row[2] instanceof Number) {
                ctx.inventoryLocationId = ((Number) row[2]).longValue();
            }
            ctx.batchNo = row[3] == null ? null : String.valueOf(row[3]);
            ctx.branchId = branchId.longValue();
            ctx.flockNo = flockNo.trim();
            return ctx;
        } catch (Exception e) {
            System.out.println("lookupDayCloseStyleLocationForDailyEntry: " + e.getMessage());
            return null;
        }
    }

    private static void mergeContext(BatchDailyEntryContext target, BatchDailyEntryContext source) {
        if (target == null || source == null) {
            return;
        }
        if ((target.batchNo == null || target.batchNo.isBlank()) && source.batchNo != null) {
            target.batchNo = source.batchNo;
        }
        if ((target.inventoryLocationId == null || target.inventoryLocationId <= 0)
                && source.inventoryLocationId != null) {
            target.inventoryLocationId = source.inventoryLocationId;
        }
        if ((target.locationCode == null || target.locationCode.isBlank()) && source.locationCode != null) {
            target.locationCode = source.locationCode;
        }
        if ((target.branchCode == null || target.branchCode.isBlank()) && source.branchCode != null) {
            target.branchCode = source.branchCode;
        }
        if (target.branchId <= 0 && source.branchId > 0) {
            target.branchId = source.branchId;
        }
        if (target.batchId == null && source.batchId != null) {
            target.batchId = source.batchId;
        }
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private static BigDecimal normalizeBatchId(BigDecimal batchId) {
        return positiveId(batchId);
    }

    private static BigDecimal positiveId(BigDecimal id) {
        if (id == null || id.signum() <= 0) {
            return null;
        }
        return id;
    }

    private static BigDecimal parseBatchId(String batchId) {
        if (batchId == null || batchId.isBlank()) {
            return null;
        }
        try {
            return normalizeBatchId(new BigDecimal(batchId.trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String detailFlockNo(SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl) {
        if (dtl == null) {
            return null;
        }
        String flock = dtl.resolvedFlockNo();
        if (flock != null) {
            return flock;
        }
        if (dtl.flockNo != null && !dtl.flockNo.isBlank()) {
            return dtl.flockNo.trim();
        }
        return null;
    }

    private static String detailTransReason(SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl) {
        if (dtl == null) {
            return null;
        }
        if (dtl.getTransReason() != null && !dtl.getTransReason().isBlank()) {
            return dtl.getTransReason().trim();
        }
        if (dtl.transReason != null && !dtl.transReason.isBlank()) {
            return dtl.transReason.trim();
        }
        return null;
    }

    private void applyBirdTransferHdrFlockAndType(SUGMAIGPPSTRANS_HDRDto farmDto, SugMaiGppsTransHdr header) {
        if (farmDto == null || header == null
                || (!isBirdTransferOut(farmDto) && !isBirdTransferIn(farmDto))) {
            return;
        }
        String flock = resolveHeaderFlockNo(farmDto);
        if (!isUnresolvedFlock(flock)) {
            header.setFLOCK_NO(flock);
        }
        String transferType = resolveHeaderTransferType(farmDto);
        if (transferType != null && !transferType.isBlank()) {
            header.setTYPE(clipTransHdrTypeColumn(transferType));
            if (header.getTRANS_REASON() == null || header.getTRANS_REASON().isBlank()) {
                header.setTRANS_REASON(transferType.trim());
            }
        }
    }

    private static boolean hasBirdTransferDetail(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getDetails() == null || farmDto.getDetails().isEmpty()) {
            return false;
        }
        return farmDto.getDetails().stream()
                .anyMatch(d -> d.getTxn_type() != null && "BIRD".equalsIgnoreCase(d.getTxn_type().trim()));
    }

    /** Oracle SUG_MAI_GPPS_TRANS_HDR.TYPE / DTL.TYPE is VARCHAR2(10). */
    private static String clipTransHdrTypeColumn(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() <= 10) {
            return trimmed;
        }
        return trimmed.substring(0, 10);
    }

    private String resolveHeaderFlockNo(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getFlockNo() != null && !farmDto.getFlockNo().isBlank()) {
            return farmDto.getFlockNo().trim();
        }
        if (farmDto.getDetails() == null) {
            return null;
        }
        for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl : farmDto.getDetails()) {
            String flock = detailFlockNo(dtl);
            if (!isUnresolvedFlock(flock)) {
                return flock;
            }
        }
        return null;
    }

    private String resolveHeaderTransferType(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getTransReason() != null && !farmDto.getTransReason().isBlank()) {
            return farmDto.getTransReason().trim();
        }
        if (farmDto.getTransfer_rsn() != null && !farmDto.getTransfer_rsn().isBlank()) {
            return farmDto.getTransfer_rsn().trim();
        }
        if (farmDto.getDetails() == null) {
            return null;
        }
        for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl : farmDto.getDetails()) {
            String reason = detailTransReason(dtl);
            if (reason != null && !reason.isBlank()) {
                return reason;
            }
        }
        return null;
    }

    private static boolean isUnresolvedFlock(String flockNo) {
        return flockNo == null || flockNo.isBlank() || "none".equalsIgnoreCase(flockNo.trim());
    }

    private static String batchKey(BigDecimal batchId) {
        return batchId == null ? "0" : batchId.toPlainString();
    }

    private static String normalizeKey(String value) {
        return value == null ? "" : value.trim();
    }

    private String lookupBatchNo(long batchId) {
        try {
            Object batchNo = entityManager.createNativeQuery(
                            "select batch_no from gme_batch_header where batch_id = ?1 and rownum = 1")
                    .setParameter(1, batchId)
                    .getSingleResult();
            return batchNo == null ? null : String.valueOf(batchNo);
        } catch (Exception e) {
            return null;
        }
    }

    private static BatchDailyEntryContext mapTransferShedMasterRow(Object[] row) {
        BatchDailyEntryContext ctx = new BatchDailyEntryContext();
        if (row[0] instanceof Number) {
            ctx.inventoryLocationId = ((Number) row[0]).longValue();
        }
        if (row[1] instanceof Number) {
            ctx.branchId = ((Number) row[1]).longValue();
        }
        ctx.locationCode = row[2] == null ? null : String.valueOf(row[2]);
        ctx.flockNo = row[3] == null ? null : String.valueOf(row[3]);
        if (row[4] instanceof Number) {
            ctx.batchId = ((Number) row[4]).longValue();
        }
        ctx.batchNo = row[5] == null ? null : String.valueOf(row[5]);
        ctx.branchCode = row[6] == null ? null : String.valueOf(row[6]);
        return ctx;
    }

    private static final class BirdTransferBatchAggregate {
        final BigDecimal batchId;
        final BigDecimal fromFarmId;
        final String shedCode;
        final String flockNo;
        final BigDecimal inventoryLocationId;
        long transferMale;
        long transferFemale;
        long age;

        BirdTransferBatchAggregate(BigDecimal batchId,
                                   BigDecimal fromFarmId,
                                   String shedCode,
                                   String flockNo,
                                   BigDecimal inventoryLocationId) {
            this.batchId = batchId;
            this.fromFarmId = fromFarmId;
            this.shedCode = shedCode;
            this.flockNo = flockNo;
            this.inventoryLocationId = inventoryLocationId;
        }
    }

    private static final class BatchDailyEntryContext {
        String flockNo;
        String batchNo;
        String branchCode;
        String locationCode;
        Long inventoryLocationId;
        Long batchId;
        long branchId;
    }

    private String farmCode(String branchId) {
        Object result = entityManager.createNativeQuery("select a.branch_code from sug_organization_mv a where a.branch_id = :id")
                .setParameter("id", branchId)
                .getSingleResult();
        return result == null ? "" : result.toString();
    }

    private String farmName(String branchId) {
        try {
            Object result = entityManager.createNativeQuery("select a.branch_name from sug_organization_mv a where a.branch_id = :id")
                    .setParameter("id", branchId)
                    .getSingleResult();
            return result == null ? "" : result.toString();
        } catch (Exception ex) {
            return "";
        }
    }

    private Date parseTransferDate(String value) {
        if (value == null || value.isBlank()) {
            return new Date();
        }
        String[] patterns = {"dd-MM-yyyy", "dd-MMM-yyyy", "yyyy-MM-dd"};
        for (String pattern : patterns) {
            try {
                return new SimpleDateFormat(pattern, Locale.ENGLISH).parse(value);
            } catch (ParseException ignored) {
            }
        }
        return new Date();
    }

    public String get_locator_inv_id(String branchid) {
        try {
            Object result = entityManager
                    .createNativeQuery("SELECT SUG_MAI_GPPS_MOB_PKG.get_locator_inv_id(:branchid) FROM dual")
                    .setParameter("branchid", branchid)
                    .getSingleResult();
            return result != null ? result.toString() : "0";
        } catch (Exception e) {
            e.printStackTrace();
            return "0";
        }
    }
    @Override
    public ArrayList<TransferPlace> getTransferPlanPlace(BranchRequest branchRequest) {
        ArrayList<TransferPlace> transferPlacesArrayList = new ArrayList<TransferPlace>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getlocmaster");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace transferPlace = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.class);
                if(transferPlace.getOpmDivision().equalsIgnoreCase("1")) {
//                    transferPlace.setShedInfoLineDetails(getShedDetailsReport(String.valueOf(transferPlace.getBranchId())));
                    transferPlacesArrayList.add(transferPlace);
                }
            }
        } catch (Exception e) {

        }
        return transferPlacesArrayList;

    }
    public ArrayList<TransferPlace.ShedDetailsReport> getShedDetailsReport(String branchID) {
        ArrayList<TransferPlace.ShedDetailsReport> shedDetailsArrayList = new ArrayList<TransferPlace.ShedDetailsReport>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getsheddetails_rpt");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.ShedDetailsReport shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.ShedDetailsReport.class);
                shedDetails.setPlacementInfoLineDetails(getplacementlineinfo(branchID,shedDetails.getShedName()));
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }
    public ArrayList<TransferPlace.PlacementInfoLineDetails> getplacementlineinfo(String branchID,String shedNo) {
        ArrayList<TransferPlace.PlacementInfoLineDetails> shedDetailsArrayList = new ArrayList<TransferPlace.PlacementInfoLineDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getplacementlineinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                TransferPlace.PlacementInfoLineDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.PlacementInfoLineDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }
    public ArrayList<TransferPlace.TransferInDetails> getTransferInDetails(String fromId,String toId,String txnId) {
        ArrayList<TransferPlace.TransferInDetails> transferInDetailsArrayList = new ArrayList<TransferPlace.TransferInDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.gettransferindetails");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, fromId);
            storedProcedureQuery.setParameter(2, toId);
            storedProcedureQuery.setParameter(3, txnId);

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

            while (resultSet.next()) {
                TransferPlace.TransferInDetails transferInDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.TransferInDetails.class);
                transferInDetailsArrayList.add(transferInDetails);
            }
        } catch (Exception e) {

        }
        return transferInDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser> getAllBranch(BranchRequest branchRequest) {
        ArrayList<BranchUser> branchUserArrayList = new ArrayList<BranchUser>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getmanager_child_branch_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
           // storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            //storedProcedureQuery.setParameter(2, branchRequest.getUserType());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser branchUser = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.class);
               // branchUser.setUserDetails(getRegisteredBranchUsers(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType(), branchUser.getBranchName()));
               // branchUser.setBranchUserDetails(getSupervisorNewDetails(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType()));
                branchUser.setFlockDetails(getFlockDetails(String.valueOf(branchUser.getBranchID())));
                branchUserArrayList.add(branchUser);
            }
        } catch (Exception e) {

        }
        return branchUserArrayList;
    }

    @Override
    public String saveTransPlan(TransferPlanDto entry) {
        String fromdateFormat = "DD-MM-yyyy hh:mm:ss";
        String fromdateFormat1 = "DD-MMM-yyyy";
        try {
            SugMaiGppsTransPlanHdr sugMaiGppsTransPlanHdr=new SugMaiGppsTransPlanHdr();
            sugMaiGppsTransPlanHdr.setFROM_FARM_ID(BigDecimal.valueOf(entry.getFromOrgId()));
            sugMaiGppsTransPlanHdr.setFROM_FARM_NAME(entry.getFromFarmName());
            sugMaiGppsTransPlanHdr.setTO_FARM_ID(BigDecimal.valueOf(entry.getToOrgId()));
            sugMaiGppsTransPlanHdr.setEMPCODE(entry.getUserCode());
            sugMaiGppsTransPlanHdr.setTRANS_TYPE(entry.getTransType());
            sugMaiGppsTransPlanHdr.setTRANS_REASON(entry.getTransReason());
            sugMaiGppsTransPlanHdr.setFLOCK_ID(entry.flockId);
            sugMaiGppsTransPlanHdr.setFLOCK_NO(entry.flockNo);
            sugMaiGppsTransPlanHdr.setFARM_TYPE(entry.farmType);
            sugMaiGppsTransPlanHdr.setLINE_TYPE(entry.lineType);
            sugMaiGppsTransPlanHdr.setTXN_DATE(getTxnDateString(entry.getTransDate(),fromdateFormat1));
            SugMaiGppsTransPlanHdr sugMaiGppsTransPlanHdr1=sugMaiGppsTransPlanHdrRepository.save(sugMaiGppsTransPlanHdr);
            for(TransferPlanDto.TransferPlanDtlsDto transferPlanDtlsDto:entry.getTransferPlanDtls())
            {
                SugMaiGppsTransPlanDtl sugMaiGppsTransPlanDtl=new SugMaiGppsTransPlanDtl();
                sugMaiGppsTransPlanDtl.setTXN_HEADER_ID(sugMaiGppsTransPlanHdr1.getTXN_HEADER_ID());
                sugMaiGppsTransPlanDtl.setTXN_TYPE(entry.getTransType());
                sugMaiGppsTransPlanDtl.setBIRD_TYPE(transferPlanDtlsDto.itemType);
                sugMaiGppsTransPlanDtl.setQTY(transferPlanDtlsDto.quantity);
                sugMaiGppsTransPlanDtl.setFROM_INVENTORY_LOC_DESC(transferPlanDtlsDto.fromFarmLocation);
                sugMaiGppsTransPlanDtl.setTO_INVENTORY_LOC_DESC(transferPlanDtlsDto.toFarmLocation);
                sugMaiGppsTransPlanDtl.setFROM_LINE_NAME(transferPlanDtlsDto.fromLine);
                sugMaiGppsTransPlanDtl.setTO_LINE_NAME(transferPlanDtlsDto.toLine);
                sugMaiGppsTransPlanDtl.setFROM_SIDE_NAME(transferPlanDtlsDto.fromSide);
                sugMaiGppsTransPlanDtl.setTO_SIDE_NAME(transferPlanDtlsDto.toSide);

                String invLocDesc = transferPlanDtlsDto.getInventoryLocationDesc() != null && !transferPlanDtlsDto.getInventoryLocationDesc().isBlank()
                        ? transferPlanDtlsDto.getInventoryLocationDesc()
                        : transferPlanDtlsDto.getInventoryLocDesc();
                sugMaiGppsTransPlanDtl.setERP_INVENTORY_DESC(invLocDesc);

                if (transferPlanDtlsDto.getInventoryLocationId() != null && !transferPlanDtlsDto.getInventoryLocationId().isBlank()) {
                    try {
                        sugMaiGppsTransPlanDtl.setERP_INVENTORY_ID(new BigDecimal(transferPlanDtlsDto.getInventoryLocationId().trim()));
                    } catch (Exception e) {
                        // ignore parsing error
                    }
                }
                sugMaiGppsTransPlanDtlRepository.save(sugMaiGppsTransPlanDtl);
            }
        } catch (Exception e) {

        }
        return "200";
    }

    @Override
    public ArrayList<TransferPlace.VehicleGateInDetails> getEggGateInDetails(BranchRequest branchRequest) {
        ArrayList<TransferPlace.VehicleGateInDetails> transferInDetailsArrayList = new ArrayList<TransferPlace.VehicleGateInDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getegggate_in_details");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);


            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());


            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.VehicleGateInDetails transferInDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.VehicleGateInDetails.class);
                transferInDetailsArrayList.add(transferInDetails);
            }
        } catch (Exception e) {

        }
        return transferInDetailsArrayList;
    }

    @Override
    public ArrayList<TransferPlace.VehicleGateOutDetails> getEggGateOutDetails(BranchRequest branchRequest) {
        ArrayList<TransferPlace.VehicleGateOutDetails> transferInDetailsArrayList = new ArrayList<TransferPlace.VehicleGateOutDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getegggate_out_details");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);


            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());


            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.VehicleGateOutDetails transferInDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.VehicleGateOutDetails.class);
                transferInDetailsArrayList.add(transferInDetails);
            }
        } catch (Exception e) {

        }
        return transferInDetailsArrayList;
    }

    @Override
    public ArrayList<TransferPlace.HatcheryPlanDetails> getEggHatcheryPlanDetails(BranchRequest branchRequest) {
        ArrayList<TransferPlace.HatcheryPlanDetails> transferInDetailsArrayList = new ArrayList<TransferPlace.HatcheryPlanDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.geteggplan_hatchery_details");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            //storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            //storedProcedureQuery.setParameter(2, branchRequest.getHatcheryID());


            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.HatcheryPlanDetails transferInDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.HatcheryPlanDetails.class);

                transferInDetailsArrayList.add(transferInDetails);
            }
        } catch (Exception e) {

        }
        return transferInDetailsArrayList;
    }

    @Override
    public ArrayList<TransferPlace.TransferPlanDetails> getPlanDetails(BranchRequest branchRequest) {
        ArrayList<TransferPlace.TransferPlanDetails> transferInDetailsArrayList = new ArrayList<TransferPlace.TransferPlanDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.gettransplan_hdr");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);


            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getUserType());



            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                TransferPlace.TransferPlanDetails transferInDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.TransferPlanDetails.class);
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                // Parse the string into LocalDateTime
                LocalDateTime dateTime = LocalDateTime.parse(transferInDetails.getTXN_DATE(), inputFormatter);

                // Example: Convert to another format (ISO or custom)
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
                String formattedDate = dateTime.format(outputFormatter);
                transferInDetails.setTXN_DATE(formattedDate);
                transferInDetails.setTRANS_LINES(getPlanLineDetails(transferInDetails.getTXN_HEADER_ID()));
                transferInDetailsArrayList.add(transferInDetails);
            }
        } catch (Exception e) {
              System.out.println("error:"+ e.getMessage());
        }
        return transferInDetailsArrayList;
    }

    @Override
    public ArrayList<TransferPlace.EggItemStockDetails> getEggStockDetails(BranchRequest branchRequest) {
        ArrayList<TransferPlace.EggItemStockDetails> transferInDetailsArrayList = new ArrayList<TransferPlace.EggItemStockDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.geteggitemstocks");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);


            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());



            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.EggItemStockDetails transferInDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.EggItemStockDetails.class);
                //transferInDetails.setTRANS_LINES(getPlanLineDetails(transferInDetails.getTXN_HEADER_ID()));
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                // Parse the string into LocalDateTime
                LocalDateTime dateTime = LocalDateTime.parse(transferInDetails.getLay_DATE(), inputFormatter);

                // Example: Convert to another format (ISO or custom)
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
                String formattedDate = dateTime.format(outputFormatter);
                transferInDetails.setLay_DATE(formattedDate);
                transferInDetailsArrayList.add(transferInDetails);
            }
        } catch (Exception e) {

        }
        return transferInDetailsArrayList;
    }

    public ArrayList<TransferPlace.TransferPlanLineDetails> getPlanLineDetails(String header_id) {
        ArrayList<TransferPlace.TransferPlanLineDetails> transferInDetailsArrayList = new ArrayList<TransferPlace.TransferPlanLineDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.gettransplan_details");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);


            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, header_id);



            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.TransferPlanLineDetails transferInDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.TransferPlanLineDetails.class);

                transferInDetailsArrayList.add(transferInDetails);
            }
        } catch (Exception e) {

        }
        return transferInDetailsArrayList;
    }


    public ArrayList<BranchUser.FarmFlockDetails> getFlockDetails(String branchID) {
       // BranchUser.FeedAllocationDetails details = new BranchUser.FeedAllocationDetails();
        ArrayList<BranchUser.FarmFlockDetails> shedDetailsArrayList = new ArrayList<BranchUser.FarmFlockDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getfarmflockddtls");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.FarmFlockDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FarmFlockDetails.class);
                String Standard=getFeedStandard(branchID,shedDetails.getAge());
                System.out.println("age : "+shedDetails.getAge());
                try {
                    String[] parts = Standard.split("~");
                    shedDetails.setOpFemaleWeightStandard(parts[0]);
                    shedDetails.setOpMaleWeightStandard(parts[1]);
                    shedDetails.setOpFemaleFeedStandard(parts[2]);
                    shedDetails.setOpMaleFeedStandard(parts[3]);
                } catch (Exception e) {
                    // throw new RuntimeException(e);
                }
                shedDetails.setFarmShedDetails(getshedwise_birdsdtls(branchID,shedDetails.getFlock()));
               // shedDetails.setFarmFlockDetails(getFeedAllocationPreviousDetails(branchID,shedDetails.getFlock()));
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
      //  details.setFarmFlockDetails(shedDetailsArrayList);
      //  details.setGardeMstDetails(getgrademst(branchID));
        return shedDetailsArrayList;
    }
    public String getFeedStandard(String branchID,String age) {
        ArrayList<BranchUser.StandardDetails> standardDetailsArrayList = new ArrayList<BranchUser.StandardDetails>();
        String Standard="";
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getfeedstandard");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, age);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.StandardDetails standardDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.StandardDetails.class);
                standardDetailsArrayList.add(standardDetails);
                Standard=standardDetails.getFemaleWeight()+"~"+standardDetails.getMaleWeight()+"~"+standardDetails.getFemaleFeedPerWeek()+"~"+standardDetails.getMaleFeedPerWeek();
                if(!standardDetails.getBirdType().equalsIgnoreCase("PS_FM"))
                {
                    return Standard;
                }
            }
        } catch (Exception e) {

        }
        return Standard;
    }

    public ArrayList<BranchUser.ShedBirdsDetails> getshedwise_birdsdtls(String branchID,String flockID) {
        ArrayList<BranchUser.ShedBirdsDetails> shedDetailsArrayList = new ArrayList<BranchUser.ShedBirdsDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.gettransplan_shed");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, flockID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.ShedBirdsDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedBirdsDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Transactional
    public String saveGateInDetails(PlanRequest branchRequest, List<MultipartFile> imageFile) {


            try {String mortalityImage = null;
                if (imageFile != null && !imageFile.isEmpty()) {
                    for (MultipartFile data : imageFile) {
                        mortalityImage = fileStorageService.saveImage(data, "", Long.valueOf(branchRequest.getPLAN_DTL_ID()), FileStorageCategory.FEED);
                    }
                }

                sugEggVehiclePlanDtlRepository.updateActualArrival(branchRequest.getPLAN_DTL_ID(),getTxnDateString(branchRequest.getACTUAL_ARRIVAL_DATE(),fromdateFormat),mortalityImage);
            } catch (IOException | IllegalArgumentException ex) {
                //  return Response.buildSingleResponse("Failed", HttpStatus.BAD_REQUEST, ex.getMessage(), null);
            }
        return "200";
    }
    @Transactional
    public String saveGateOutDetails(PlanRequest branchRequest, List<MultipartFile> imageFile) {


        try {
            String mortalityImage = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                for (MultipartFile data : imageFile) {
                    mortalityImage = fileStorageService.saveImage(data, "", Long.valueOf(branchRequest.getPLAN_DTL_ID()), FileStorageCategory.FEED);
                }
            }

           int updatedRows= sugEggVehiclePlanDtlRepository.updateActualDeparture(branchRequest.getPLAN_DTL_ID(),getTxnDateString(branchRequest.getACTUAL_DEPATURE_DATE(),fromdateFormat),mortalityImage);

            if (updatedRows > 0) {
                sugEggVehiclePlanDtlRepository.updateTransferEntryFlag(branchRequest.getPLAN_DTL_ID());
            }
        } catch (IOException | IllegalArgumentException ex) {
            //  return Response.buildSingleResponse("Failed", HttpStatus.BAD_REQUEST, ex.getMessage(), null);
        }
        return "200";
    }
    @Override
    public String changeTransPlan(TransferPlanDto entry) {
        String fromdateFormat = "dd-MM-yyyy hh:mm:ss";
        String fromdateFormat1 = "dd-MMM-yyyy";
        try {
            SugMaiGppsTransPlanHdr sugMaiGppsTransPlanHdr=new SugMaiGppsTransPlanHdr();
            sugMaiGppsTransPlanHdr.setFROM_FARM_ID(BigDecimal.valueOf(entry.getFromOrgId()));
            sugMaiGppsTransPlanHdr.setFROM_FARM_NAME(entry.getFromFarmName());
            sugMaiGppsTransPlanHdr.setTO_FARM_ID(BigDecimal.valueOf(entry.getToOrgId()));
            sugMaiGppsTransPlanHdr.setEMPCODE(entry.getUserCode());
            sugMaiGppsTransPlanHdr.setTRANS_TYPE(entry.getTransType());
            sugMaiGppsTransPlanHdr.setTRANS_REASON(entry.getTransReason());
            sugMaiGppsTransPlanHdr.setFLOCK_ID(entry.flockId);
            sugMaiGppsTransPlanHdr.setFLOCK_NO(entry.flockNo);
            sugMaiGppsTransPlanHdr.setTXN_DATE(getTxnDateString(entry.getTransDate(),fromdateFormat1));
            SugMaiGppsTransPlanHdr sugMaiGppsTransPlanHdr1=sugMaiGppsTransPlanHdrRepository.save(sugMaiGppsTransPlanHdr);
            sugMaiGppsTransPlanHdrRepository.updateentry(String.valueOf(entry.getTxnHeaderId()),"I");
            for(TransferPlanDto.TransferPlanDtlsDto transferPlanDtlsDto:entry.getTransferPlanDtls())
            {
                SugMaiGppsTransPlanDtl sugMaiGppsTransPlanDtl=new SugMaiGppsTransPlanDtl();
                sugMaiGppsTransPlanDtl.setTXN_HEADER_ID(sugMaiGppsTransPlanHdr1.getTXN_HEADER_ID());
                sugMaiGppsTransPlanDtl.setTXN_TYPE(entry.getTransType());
                sugMaiGppsTransPlanDtl.setBIRD_TYPE(transferPlanDtlsDto.itemType);
                sugMaiGppsTransPlanDtl.setQTY(transferPlanDtlsDto.quantity);
                sugMaiGppsTransPlanDtl.setFROM_INVENTORY_LOC_DESC(transferPlanDtlsDto.fromFarmLocation);
                sugMaiGppsTransPlanDtl.setTO_INVENTORY_LOC_DESC(transferPlanDtlsDto.toFarmLocation);
                sugMaiGppsTransPlanDtl.setFROM_LINE_NAME(transferPlanDtlsDto.fromLine);
                sugMaiGppsTransPlanDtl.setTO_LINE_NAME(transferPlanDtlsDto.toLine);
                sugMaiGppsTransPlanDtl.setFROM_SIDE_NAME(transferPlanDtlsDto.fromSide);
                sugMaiGppsTransPlanDtl.setTO_SIDE_NAME(transferPlanDtlsDto.toSide);

                String invLocDesc = transferPlanDtlsDto.getInventoryLocationDesc() != null && !transferPlanDtlsDto.getInventoryLocationDesc().isBlank()
                        ? transferPlanDtlsDto.getInventoryLocationDesc()
                        : transferPlanDtlsDto.getInventoryLocDesc();
                sugMaiGppsTransPlanDtl.setERP_INVENTORY_DESC(invLocDesc);

                if (transferPlanDtlsDto.getInventoryLocationId() != null && !transferPlanDtlsDto.getInventoryLocationId().isBlank()) {
                    try {
                        sugMaiGppsTransPlanDtl.setERP_INVENTORY_ID(new BigDecimal(transferPlanDtlsDto.getInventoryLocationId().trim()));
                    } catch (Exception e) {
                        // ignore parsing error
                    }
                }
                sugMaiGppsTransPlanDtlRepository.save(sugMaiGppsTransPlanDtl);
            }
        } catch (Exception e) {

        }
        return "200";
    }

    @Override
    @Transactional
    public VehicleGateInOutDto saveManualGateInDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile) {
        SugMaiBreederVehicleGateinout saved = null;
        try {
            if (resolveFromBranchId(entry) == null) {
                throw new IllegalArgumentException("FROM_BRANCH_ID is required");
            }
            if (entry.getVEHICLE_NO() == null || entry.getVEHICLE_NO().isBlank()) {
                throw new IllegalArgumentException("VEHICLE_NO is required");
            }
            SugMaiBreederVehicleGateinout gateInOut = new SugMaiBreederVehicleGateinout();
            gateInOut.setFromBranchId(resolveFromBranchId(entry));
            gateInOut.setVehicleNo(entry.getVEHICLE_NO());
            gateInOut.setDriverName(entry.getDRIVER_NAME());
            gateInOut.setDriverMobileNo(entry.getDRIVER_MOBILE_NO());
            gateInOut.setPurpose(entry.getPURPOSE());
            Date fromGateInDate = parseGateDate(entry.getFROM_GATE_IN_DATE());
            gateInOut.setFromGateInDate(fromGateInDate != null ? fromGateInDate : new Date());
            gateInOut.setFromCreatedBy(entry.getFROM_CREATED_BY());
            gateInOut.setFromCreatedDate(new Date());
            gateInOut.setToBranchId(entry.getTO_BRANCH_ID());
            gateInOut.setShipmentNo(entry.getSHIPMENT_NO());
            gateInOut.setOrderNo(entry.getORDER_NO());

            saved = breederVehicleGateInOutRepository.save(gateInOut);
        } catch (Exception e) {
            System.out.println("Error in saveManualGateInDetails: " + e.getMessage());
            throw new RuntimeException(e.getMessage(), e);
        }

        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                for (MultipartFile data1 : imageFile) {
                    if (data1 != null && !data1.isEmpty()) {
                        Long branchId = resolveFromBranchId(entry);
                        fileStorageService.saveImage(data1, entry.getVEHICLE_NO(), branchId != null ? branchId : 0L, FileStorageCategory.GATE_IN_OUT);
                    }
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Error in saveManualGateInDetails image: " + ex.getMessage());
        }
        return mapToVehicleGateInOutDto(saved);
    }

    @Override
    @Transactional
    public String saveManualGateOutDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile) {
        try {
            if (entry.getGATE_IN_ID() == null) {
                return "GATE_IN_ID is required";
            }
            SugMaiBreederVehicleGateinout gateInOut = breederVehicleGateInOutRepository.findById(entry.getGATE_IN_ID()).orElse(null);
            if (gateInOut == null) {
                return "Gate in record not found";
            }
            Date fromGateOutDate = parseGateDate(entry.getFROM_GATE_OUT_DATE());
            gateInOut.setFromGateOutDate(fromGateOutDate != null ? fromGateOutDate : new Date());
            gateInOut.setFromUpdatedBy(entry.getFROM_UPDATED_BY());
            gateInOut.setFromUpdatedDate(new Date());
            breederVehicleGateInOutRepository.save(gateInOut);
        } catch (Exception e) {
            System.out.println("Error in saveManualGateOutDetails: " + e.getMessage());
        }
        try {String mortalityImage = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                for (MultipartFile data1 : imageFile) {
                    Long branchId = resolveFromBranchId(entry);
                    mortalityImage = fileStorageService.saveImage(data1, entry.getVEHICLE_NO(), branchId != null ? branchId : 0L, FileStorageCategory.GATE_IN_OUT);
                    /*DailyEntryLines dailyEntryLines = DailyEntryLines.builder()
                            .transId(saveResult.getTransId())
                            .hdrType("MORTALITY")
                            .imagePath(mortalityImage)
                            .build();*/
                    /**
                     * AI Mortality Count
                     */



                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            //  return Response.buildSingleResponse("Failed", HttpStatus.BAD_REQUEST, ex.getMessage(), null);
        }
        return "200";
    }

    @Override
    public ArrayList<SugMaiBreederVehicleGateinout> getManualGateInDetails(BranchRequest branchRequest) {
        ArrayList<SugMaiBreederVehicleGateinout> result = new ArrayList<>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getVehicleToGateIN");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, Long.valueOf(branchRequest.getBranchID()));
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                SugMaiBreederVehicleGateinout sugMaiBreederVehicleGateinout = ResultSetMapper.mapResultSetToObject(resultSet, SugMaiBreederVehicleGateinout.class);
//                result.add(sugMaiBreederVehicleGateinout);
                result.add(sugMaiBreederVehicleGateinout);

            }
        } catch (Exception e) {

        }
        return result;
    }

    @Override
    public ArrayList<VehicleGateInOutDto> getManualGateOutDetails(BranchRequest branchRequest) {
        ArrayList<VehicleGateInOutDto> result = new ArrayList<>();
        try {
            Long branchId = Long.valueOf(branchRequest.getBranchID());
            List<SugMaiBreederVehicleGateinout> records = breederVehicleGateInOutRepository.findByFromBranchIdAndFromGateOutDateIsNullOrderByFromGateInDateDesc(branchId);
            for (SugMaiBreederVehicleGateinout record : records) {
                result.add(mapToVehicleGateInOutDto(record));
            }
        } catch (Exception e) {
            System.out.println("Error in getManualGateOutDetails: " + e.getMessage());
        }
        return result;
    }

    @Override
    public ArrayList<VehicleGateInOutDto> getReceivingFarmGateInDetails(BranchRequest branchRequest) {
        ArrayList<VehicleGateInOutDto> result = new ArrayList<>();
        try {
            Long branchId = resolveBranchIdFromRequest(branchRequest);
            if (branchId == null) {
                System.out.println("branchID missing in getReceivingFarmGateInDetails payload");
                return result;
            }
            List<SugMaiBreederVehicleGateinout> records =
                    breederVehicleGateInOutRepository.findPendingReceivingFarmGateIn(branchId);
            for (SugMaiBreederVehicleGateinout record : records) {
                result.add(mapToVehicleGateInOutDto(record));
            }
        } catch (Exception e) {
            System.out.println("Error in getReceivingFarmGateInDetails: " + e.getMessage());
        }
        return result;
    }

    @Override
    public ArrayList<VehicleGateInOutDto> getToGateOutDetails(BranchRequest branchRequest) {
        ArrayList<VehicleGateInOutDto> result = new ArrayList<>();
        try {
            Long branchId = resolveBranchIdFromRequest(branchRequest);
            if (branchId == null) {
                System.out.println("branchID missing in getToGateOutDetails payload");
                return result;
            }
            List<SugMaiBreederVehicleGateinout> records =
                    breederVehicleGateInOutRepository.findPendingToGateOut(branchId);
            for (SugMaiBreederVehicleGateinout record : records) {
                result.add(mapToVehicleGateInOutDto(record));
            }
        } catch (Exception e) {
            System.out.println("Error in getToGateOutDetails: " + e.getMessage());
        }
        return result;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public VehicleGateInOutDto saveToGateInDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile) {
        if (entry.getGATE_IN_ID() == null) {
            throw new IllegalArgumentException("GATE_IN_ID is required");
        }
        if (entry.getTO_GATE_IN_DATE() == null || entry.getTO_GATE_IN_DATE().isBlank()) {
            throw new IllegalArgumentException("TO_GATE_IN_DATE is required");
        }
        Long gateInId = entry.getGATE_IN_ID();
        SugMaiBreederVehicleGateinout existing = breederVehicleGateInOutRepository.findById(gateInId)
                .orElseThrow(() -> new IllegalArgumentException("Gate in record not found for GATE_IN_ID: " + gateInId));
        if (existing.getFromGateOutDate() == null) {
            throw new IllegalArgumentException("Sending farm gate-out must be completed before TO gate-in");
        }
        if (existing.getToGateInDate() != null) {
            throw new IllegalArgumentException("TO_GATE_IN_DATE is already set for GATE_IN_ID: " + gateInId);
        }

        Date toGateInDate = parseGateDate(entry.getTO_GATE_IN_DATE());
        if (toGateInDate == null) {
            throw new IllegalArgumentException("Invalid TO_GATE_IN_DATE format");
        }
        Date toFarmCreatedDate = parseGateDate(entry.getTO_FARM_CREATED_DATE());
        if (toFarmCreatedDate == null) {
            toFarmCreatedDate = new Date();
        }
        String toFarmCreatedBy = entry.getTO_FARM_CREATED_BY();
        Long toBranchId = entry.getTO_BRANCH_ID() != null ? entry.getTO_BRANCH_ID() : existing.getToBranchId();

        int updatedRows = updateToGateInDateNative(gateInId, toGateInDate, toFarmCreatedBy, toFarmCreatedDate, toBranchId);
        System.out.println("saveToGateInDetails native updatedRows=" + updatedRows + " GATE_IN_ID=" + gateInId);

        if (updatedRows == 0) {
            existing.setToGateInDate(toGateInDate);
            existing.setToFarmCreatedBy(toFarmCreatedBy);
            existing.setToFarmCreatedDate(toFarmCreatedDate);
            if (toBranchId != null) {
                existing.setToBranchId(toBranchId);
            }
            breederVehicleGateInOutRepository.saveAndFlush(existing);
            System.out.println("saveToGateInDetails JPA fallback GATE_IN_ID=" + gateInId);
        }

        entityManager.flush();
        entityManager.clear();
        SugMaiBreederVehicleGateinout saved = breederVehicleGateInOutRepository.findById(gateInId)
                .orElseThrow(() -> new IllegalArgumentException("Gate in record not found after update"));

        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                for (MultipartFile data1 : imageFile) {
                    if (data1 != null && !data1.isEmpty()) {
                        Long branchId = toBranchId != null ? toBranchId : saved.getToBranchId();
                        fileStorageService.saveImage(data1,
                                entry.getVEHICLE_NO() != null ? entry.getVEHICLE_NO() : saved.getVehicleNo(),
                                branchId != null ? branchId : 0L, FileStorageCategory.GATE_IN_OUT);
                    }
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Error in saveToGateInDetails image: " + ex.getMessage());
        }
        return mapToVehicleGateInOutDto(saved);
    }

    @Override
    @Transactional
    public VehicleGateInOutDto saveReceivingFarmGateInDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile) {
        return saveToGateInDetails(entry, imageFile);
    }

    private int updateToGateInDateNative(
            Long gateInId,
            Date toGateInDate,
            String toFarmCreatedBy,
            Date toFarmCreatedDate,
            Long toBranchId) {
        return entityManager.createNativeQuery("""
                        UPDATE SUG.SUG_MAI_BREEDER_VEHICLE_GATEINOUT
                           SET TO_GATE_IN_DATE = :toGateInDate,
                               TO_FARM_CREATED_BY = :toFarmCreatedBy,
                               TO_FARM_CREATED_DATE = :toFarmCreatedDate,
                               TO_BRANCH_ID = :toBranchId
                         WHERE GATE_IN_ID = :gateInId
                        """)
                .setParameter("toGateInDate", new java.sql.Timestamp(toGateInDate.getTime()))
                .setParameter("toFarmCreatedBy", toFarmCreatedBy)
                .setParameter("toFarmCreatedDate", new java.sql.Timestamp(toFarmCreatedDate.getTime()))
                .setParameter("toBranchId", toBranchId)
                .setParameter("gateInId", gateInId)
                .executeUpdate();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public VehicleGateInOutDto saveToGateOutDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile) {
        if (entry.getGATE_IN_ID() == null) {
            throw new IllegalArgumentException("GATE_IN_ID is required");
        }
        if (entry.getTO_GATE_OUT_DATE() == null || entry.getTO_GATE_OUT_DATE().isBlank()) {
            throw new IllegalArgumentException("TO_GATE_OUT_DATE is required");
        }
        Long gateInId = entry.getGATE_IN_ID();
        SugMaiBreederVehicleGateinout existing = breederVehicleGateInOutRepository.findById(gateInId)
                .orElseThrow(() -> new IllegalArgumentException("Gate in record not found for GATE_IN_ID: " + gateInId));
        if (existing.getToGateInDate() == null) {
            throw new IllegalArgumentException("TO gate-in must be completed before TO gate-out");
        }
        if (existing.getToGateOutDate() != null) {
            throw new IllegalArgumentException("TO_GATE_OUT_DATE is already set for GATE_IN_ID: " + gateInId);
        }
        if (!isInStatusY(existing.getInStatus())) {
            throw new IllegalArgumentException("IN_STATUS must be Y before TO gate-out");
        }
        if (entry.getTO_BRANCH_ID() != null && existing.getToBranchId() != null
                && !entry.getTO_BRANCH_ID().equals(existing.getToBranchId())) {
            throw new IllegalArgumentException("TO_BRANCH_ID does not match gate record");
        }

        Date toGateOutDate = parseGateDate(entry.getTO_GATE_OUT_DATE());
        if (toGateOutDate == null) {
            throw new IllegalArgumentException("Invalid TO_GATE_OUT_DATE format");
        }
        Date toFarmUpdatedDate = parseGateDate(entry.getTO_FARM_UPDATED_DATE());
        if (toFarmUpdatedDate == null) {
            toFarmUpdatedDate = new Date();
        }
        String toFarmUpdatedBy = entry.getTO_FARM_UPDATED_BY();
        if (toFarmUpdatedBy == null || toFarmUpdatedBy.isBlank()) {
            toFarmUpdatedBy = entry.getTO_FARM_CREATED_BY();
        }

        int updatedRows = updateToGateOutDateNative(gateInId, toGateOutDate, toFarmUpdatedBy, toFarmUpdatedDate);
        System.out.println("saveToGateOutDetails native updatedRows=" + updatedRows + " GATE_IN_ID=" + gateInId);

        if (updatedRows == 0) {
            existing.setToGateOutDate(toGateOutDate);
            existing.setToFarmUpdatedBy(toFarmUpdatedBy);
            existing.setToFarmUpdatedDate(toFarmUpdatedDate);
            breederVehicleGateInOutRepository.saveAndFlush(existing);
            System.out.println("saveToGateOutDetails JPA fallback GATE_IN_ID=" + gateInId);
        }

        entityManager.flush();
        entityManager.clear();
        SugMaiBreederVehicleGateinout saved = breederVehicleGateInOutRepository.findById(gateInId)
                .orElseThrow(() -> new IllegalArgumentException("Gate in record not found after update"));

        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                for (MultipartFile data1 : imageFile) {
                    if (data1 != null && !data1.isEmpty()) {
                        Long branchId = entry.getTO_BRANCH_ID() != null ? entry.getTO_BRANCH_ID() : saved.getToBranchId();
                        fileStorageService.saveImage(data1,
                                entry.getVEHICLE_NO() != null ? entry.getVEHICLE_NO() : saved.getVehicleNo(),
                                branchId != null ? branchId : 0L, FileStorageCategory.GATE_IN_OUT);
                    }
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Error in saveToGateOutDetails image: " + ex.getMessage());
        }
        return mapToVehicleGateInOutDto(saved);
    }

    private boolean isInStatusY(String inStatus) {
        return inStatus != null && "Y".equalsIgnoreCase(inStatus.trim());
    }

    private int updateToGateOutDateNative(
            Long gateInId,
            Date toGateOutDate,
            String toFarmUpdatedBy,
            Date toFarmUpdatedDate) {
        return entityManager.createNativeQuery("""
                        UPDATE SUG.SUG_MAI_BREEDER_VEHICLE_GATEINOUT
                           SET TO_GATE_OUT_DATE = :toGateOutDate,
                               TO_FARM_UPDATED_BY = :toFarmUpdatedBy,
                               TO_FARM_UPDATED_DATE = :toFarmUpdatedDate
                         WHERE GATE_IN_ID = :gateInId
                        """)
                .setParameter("toGateOutDate", new java.sql.Timestamp(toGateOutDate.getTime()))
                .setParameter("toFarmUpdatedBy", toFarmUpdatedBy)
                .setParameter("toFarmUpdatedDate", new java.sql.Timestamp(toFarmUpdatedDate.getTime()))
                .setParameter("gateInId", gateInId)
                .executeUpdate();
    }

    private Long resolveBranchIdFromRequest(BranchRequest branchRequest) {
        if (branchRequest.getBranchID() != null && !branchRequest.getBranchID().isBlank()) {
            return Long.valueOf(branchRequest.getBranchID().trim());
        }
        return null;
    }

    @Override
    public ArrayList<VehicleGateInOutDto> getVehicleGateInOutDetails(VehicleGateInOutDto entry) {
        ArrayList<VehicleGateInOutDto> result = new ArrayList<>();
        try {
            if (entry.getGATE_IN_ID() != null) {
                SugMaiBreederVehicleGateinout record = breederVehicleGateInOutRepository.findById(entry.getGATE_IN_ID()).orElse(null);
                if (record != null) {
                    result.add(mapToVehicleGateInOutDto(record));
                }
                return result;
            }
            Long fromBranchId = resolveFromBranchId(entry);
            if (fromBranchId != null) {
                List<SugMaiBreederVehicleGateinout> records = breederVehicleGateInOutRepository.findByFromBranchIdOrderByFromGateInDateDesc(fromBranchId);
                for (SugMaiBreederVehicleGateinout record : records) {
                    result.add(mapToVehicleGateInOutDto(record));
                }
            } else if (entry.getTO_BRANCH_ID() != null) {
                List<SugMaiBreederVehicleGateinout> records = breederVehicleGateInOutRepository.findByToBranchIdOrderByToGateInDateDesc(entry.getTO_BRANCH_ID());
                for (SugMaiBreederVehicleGateinout record : records) {
                    result.add(mapToVehicleGateInOutDto(record));
                }
            }
        } catch (Exception e) {
            System.out.println("Error in getVehicleGateInOutDetails: " + e.getMessage());
        }
        return result;
    }

    @Override
    @Transactional
    public String editVehicleGateInOutDetails(VehicleGateInOutDto entry, List<MultipartFile> imageFile) {
        try {
            if (entry.getGATE_IN_ID() == null) {
                return "GATE_IN_ID is required";
            }
            SugMaiBreederVehicleGateinout gateInOut = breederVehicleGateInOutRepository.findById(entry.getGATE_IN_ID()).orElse(null);
            if (gateInOut == null) {
                return "Gate in record not found";
            }
            applyEditVehicleGateInOutFields(gateInOut, entry);
            breederVehicleGateInOutRepository.save(gateInOut);

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            System.out.println("Error in editVehicleGateInOutDetails: " + e.getMessage());
            return e.getMessage();
        }
        try {String mortalityImage = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                for (MultipartFile data1 : imageFile) {
                    Long branchId = resolveFromBranchId(entry);
                    mortalityImage = fileStorageService.saveImage(data1, entry.getVEHICLE_NO(), branchId != null ? branchId : 0L, FileStorageCategory.GATE_IN_OUT);
                    /*DailyEntryLines dailyEntryLines = DailyEntryLines.builder()
                            .transId(saveResult.getTransId())
                            .hdrType("MORTALITY")
                            .imagePath(mortalityImage)
                            .build();*/
                    /**
                     * AI Mortality Count
                     */



                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            //  return Response.buildSingleResponse("Failed", HttpStatus.BAD_REQUEST, ex.getMessage(), null);
        }
        return "200";
    }

    private boolean isTransferIn(String transferType) {
        return transferType != null && "IN".equalsIgnoreCase(transferType.trim());
    }

    private boolean isBirdTransferIn(SUGMAIGPPSTRANS_HDRDto farmDto) {
        return farmDto != null
                && isTransferIn(farmDto.getTransfer_type())
                && hasBirdTransferDetail(farmDto);
    }

    /**
     * Copy header fields from the matching transfer OUT row when mobile transfer IN payload is sparse.
     */
    private void enrichTransferInHdrFromOut(SUGMAIGPPSTRANS_HDRDto farmDto, SugMaiGppsTransHdr header) {
        if (farmDto == null || header == null) {
            return;
        }
        findSourceTransferOutHdr(farmDto).ifPresent(out -> copyMissingTransferInHdrFieldsFromOut(header, out));
    }

    private Optional<SugMaiGppsTransHdr> findSourceTransferOutHdr(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto == null || !isTransferIn(farmDto.getTransfer_type())) {
            return Optional.empty();
        }
        if (farmDto.getTxn_header_id() != null && !farmDto.getTxn_header_id().isBlank()) {
            try {
                long outHdrId = Long.parseLong(farmDto.getTxn_header_id().trim());
                return sugMaiGppsTransHdrRepository.findById(new com.suguna.breeder_revamp.dto.SugMaiGppsTransHdrID(outHdrId, "OUT"))
                        .filter(h -> h.getTRANS_TYPE() != null
                                && "OUT".equalsIgnoreCase(h.getTRANS_TYPE().trim()));
            } catch (NumberFormatException ignored) {
                // fall through to key-based lookup
            }
        }
        if (farmDto.getFrom_farm_id() == null
                || farmDto.getTo_farm_id() == null
                || farmDto.getOut_pass_no() == null
                || farmDto.getOut_pass_no().isBlank()) {
            return Optional.empty();
        }
        try {
            @SuppressWarnings("unchecked")
            List<SugMaiGppsTransHdr> rows = entityManager.createQuery(
                            "select h from SugMaiGppsTransHdr h where h.TRANS_TYPE = 'OUT' "
                                    + "and h.FROM_FARM_ID = :fromFarm and h.TO_FARM_ID = :toFarm "
                                    + "and h.OUT_PASS_NO = :outPass "
                                    + "and (:vehicleNo is null or h.VEHICLE_NO = :vehicleNo) "
                                    + "order by h.TXN_HEADER_ID desc",
                            SugMaiGppsTransHdr.class)
                    .setParameter("fromFarm", farmDto.getFrom_farm_id())
                    .setParameter("toFarm", farmDto.getTo_farm_id())
                    .setParameter("outPass", farmDto.getOut_pass_no().trim())
                    .setParameter("vehicleNo", blankToNull(farmDto.getVehicle_no()))
                    .setMaxResults(1)
                    .getResultList();
            return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
        } catch (Exception e) {
            System.out.println("findSourceTransferOutHdr: " + e.getMessage());
            return Optional.empty();
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static boolean isUnsetHdrText(String value) {
        if (value == null || value.isBlank()) {
            return true;
        }
        String normalized = value.trim().toUpperCase(Locale.ENGLISH);
        return "NA".equals(normalized) || "N/A".equals(normalized);
    }

    private void copyMissingTransferInHdrFieldsFromOut(SugMaiGppsTransHdr inHdr, SugMaiGppsTransHdr outHdr) {
        if (outHdr.getTYPE() != null && !outHdr.getTYPE().isBlank()) {
            inHdr.setTYPE(outHdr.getTYPE());
        }
        if (outHdr.getTRANS_REASON() != null && !outHdr.getTRANS_REASON().isBlank()) {
            inHdr.setTRANS_REASON(outHdr.getTRANS_REASON());
        }
        if (isUnsetHdrText(inHdr.getVEHICLE_TYPE())) {
            inHdr.setVEHICLE_TYPE(outHdr.getVEHICLE_TYPE());
        }
        if (isUnsetHdrText(inHdr.getTRANS_MODE())) {
            inHdr.setTRANS_MODE(outHdr.getTRANS_MODE());
        }
        if (isUnsetHdrText(inHdr.getPACK_MATERIAL())) {
            inHdr.setPACK_MATERIAL(outHdr.getPACK_MATERIAL());
        }
        if ((inHdr.getTRAY_NOS() == null || inHdr.getTRAY_NOS().signum() == 0)
                && outHdr.getTRAY_NOS() != null && outHdr.getTRAY_NOS().signum() > 0) {
            inHdr.setTRAY_NOS(outHdr.getTRAY_NOS());
        }
        if ((inHdr.getBOX_NOS() == null || inHdr.getBOX_NOS().signum() == 0)
                && outHdr.getBOX_NOS() != null && outHdr.getBOX_NOS().signum() > 0) {
            inHdr.setBOX_NOS(outHdr.getBOX_NOS());
        }
        if (inHdr.getPLAN_DTL_ID() == null && outHdr.getPLAN_DTL_ID() != null && outHdr.getPLAN_DTL_ID() > 0) {
            inHdr.setPLAN_DTL_ID(outHdr.getPLAN_DTL_ID());
        }
        if ((isUnresolvedFlock(inHdr.getFLOCK_NO()) || inHdr.getFLOCK_NO() == null) && !isUnresolvedFlock(outHdr.getFLOCK_NO())) {
            inHdr.setFLOCK_NO(outHdr.getFLOCK_NO());
        }
    }

    private void applyPlanDtlIdForTransferIn(SUGMAIGPPSTRANS_HDRDto farmDto, SugMaiGppsTransHdr header) {
        Long planDtlId = resolveMaterialTransferPlanDtlId(farmDto);
        if (planDtlId != null && planDtlId > 0) {
            header.setPLAN_DTL_ID(planDtlId);
            return;
        }
        findSourceTransferOutHdr(farmDto).ifPresent(out -> {
            if (out.getPLAN_DTL_ID() != null && out.getPLAN_DTL_ID() > 0) {
                header.setPLAN_DTL_ID(out.getPLAN_DTL_ID());
            }
        });
    }

    /**
     * Bird farm transfer OUT via saveTransOut only (at least one BIRD line, transfer_type OUT).
     * Does not apply to transfer IN, feed/medicine/egg-only payloads, or saveShedLineTransfer.
     */
    private boolean isBirdTransferOut(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto == null || isTransferIn(farmDto.getTransfer_type())) {
            return false;
        }
        String transType = farmDto.getTransfer_type();
        if (transType == null || transType.isBlank()
                || !"OUT".equalsIgnoreCase(transType.trim())) {
            return false;
        }
        return hasBirdTransferDetail(farmDto);
    }

    /**
     * transfer_type IN: planId/pid = GATE_IN_ID → set IN_STATUS = Y on receiving transfer post.
     */
    private void updateVehicleGateInOutInStatusForTransIn(SUGMAIGPPSTRANS_HDRDto farmDto) {
        String planId = resolvePidForTransOut(farmDto);
        if (planId == null || planId.isBlank()) {
            System.out.println("planId/pid missing in saveTransOut (transfer IN) for IN_STATUS update");
            return;
        }
        try {
            Long gateInId = parsePayloadId(planId);
            int updatedRows = entityManager.createNativeQuery("""
                            UPDATE SUG.SUG_MAI_BREEDER_VEHICLE_GATEINOUT
                               SET IN_STATUS = 'Y'
                             WHERE GATE_IN_ID = :gateInId
                            """)
                    .setParameter("gateInId", gateInId)
                    .executeUpdate();
            if (updatedRows == 0) {
                breederVehicleGateInOutRepository.findById(gateInId).ifPresent(gateRow -> {
                    gateRow.setInStatus("Y");
                    breederVehicleGateInOutRepository.save(gateRow);
                });
            }
            System.out.println("Gate IN_STATUS=Y GATE_IN_ID=" + gateInId + " updatedRows=" + updatedRows);
        } catch (NumberFormatException e) {
            System.out.println("Invalid planId/pid for IN_STATUS update: " + planId);
        } catch (Exception e) {
            System.out.println("Error in updateVehicleGateInOutInStatusForTransIn: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * pid = PLAN_DTL_ID. Gate row: GATE_IN_ID = pid and FROM_GATE_OUT_DATE is null → set TO_BRANCH_ID from to_farm_id.
     */
    private void updateVehicleGateInOutForTransOut(SUGMAIGPPSTRANS_HDRDto farmDto) {
        String pid = resolvePidForTransOut(farmDto);
        if (pid == null || pid.isBlank()) {
            System.out.println("pid (plan_dtl_id) missing in saveTransOut payload for gate update");
            return;
        }
        Long toBranchId = resolveToBranchIdForTransOut(farmDto);
        if (toBranchId == null) {
            System.out.println("to_farm_id missing in saveTransOut payload for gate TO_BRANCH_ID update");
            return;
        }
        try {
            Long gateInId = parsePayloadId(pid);
            SugMaiBreederVehicleGateinout gateInOut = breederVehicleGateInOutRepository
                    .findByGateInIdAndFromGateOutDateIsNull(gateInId)
                    .orElse(null);
            if (gateInOut == null) {
                System.out.println("No open gate row (FROM_GATE_OUT_DATE null) for GATE_IN_ID=PLAN_DTL_ID: " + gateInId);
                return;
            }
            gateInOut.setToBranchId(toBranchId);
            breederVehicleGateInOutRepository.save(gateInOut);
            System.out.println("Gate update: GATE_IN_ID=" + gateInId + " TO_BRANCH_ID=" + toBranchId);
        } catch (NumberFormatException e) {
            System.out.println("Invalid pid for gate update: " + pid);
        } catch (Exception e) {
            System.out.println("Error in updateVehicleGateInOutForTransOut: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void applyPlanDtlIdFromPid(SUGMAIGPPSTRANS_HDRDto farmDto, SugMaiGppsTransHdr header) {
        if (farmDto == null || header == null) {
            return;
        }
        if (isTransferIn(farmDto.getTransfer_type())) {
            applyPlanDtlIdForTransferIn(farmDto, header);
            return;
        }
        if (isBirdTransferOut(farmDto)) {
            Long planHdrId = resolveBirdTransferPlanHdrTxnId(farmDto, null);
            if (planHdrId != null && planHdrId > 0) {
                header.setPLAN_DTL_ID(planHdrId);
            }
            return;
        }
        if (hasMaterialTransferDetail(farmDto)) {
            Long planDtlId = resolveMaterialTransferPlanDtlId(farmDto);
            if (planDtlId != null && planDtlId > 0) {
                header.setPLAN_DTL_ID(planDtlId);
                System.out.println("TRANS_HDR PLAN_DTL_ID=" + planDtlId + " (material transfer OUT)");
            }
        }
    }

    private static final Set<String> MATERIAL_TRANSFER_TXN_TYPES = Set.of(
            "FEED", "MEDICINE", "VACCINE", "OTHERS", "OTHER");

    private static boolean hasMaterialTransferDetail(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getDetails() == null || farmDto.getDetails().isEmpty()) {
            return false;
        }
        return farmDto.getDetails().stream().anyMatch(TransferServiceImpl::isMaterialTransferTxnType);
    }

    private static boolean isMaterialTransferTxnType(SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl) {
        if (dtl == null || dtl.getTxn_type() == null) {
            return false;
        }
        return MATERIAL_TRANSFER_TXN_TYPES.contains(dtl.getTxn_type().trim().toUpperCase(Locale.ENGLISH));
    }

    /**
     * Feed / medicine / vaccine / others: mobile sends {@code planId} / {@code pid} (vehicle plan / gate id).
     */
    private Long resolveMaterialTransferPlanDtlId(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getPlanId() != null && !farmDto.getPlanId().isBlank() && !"1".equals(farmDto.getPlanId().trim())) {
            try {
                return parsePayloadId(farmDto.getPlanId().trim());
            } catch (NumberFormatException ignored) {
                // try pid
            }
        }
        String pid = resolvePidForTransOut(farmDto);
        if (pid != null && !pid.isBlank() && !"1".equals(pid.trim())) {
            try {
                return parsePayloadId(pid);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private String resolvePidForTransOut(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getPid() != null && !farmDto.getPid().isBlank()) {
            return farmDto.getPid().trim();
        }
        if (farmDto.getId() != null && !farmDto.getId().isBlank()) {
            return farmDto.getId().trim();
        }
        return null;
    }

    private Long parsePayloadId(String idValue) {
        return new BigDecimal(idValue.trim()).longValue();
    }

    private Date parseTransferTxnDate(String txnDate, String txnTime) {
        if (txnDate == null || txnDate.isBlank()) {
            return null;
        }
        String datePart = txnDate.trim();
        boolean hasTime = txnTime != null && !txnTime.isBlank();
        String valueToParse = hasTime ? datePart + " " + txnTime.trim() : datePart;
        String[] patterns = hasTime
                ? new String[]{
                "dd-MM-yyyy hh:mm a",
                "dd-MM-yyyy h:mm a",
                "dd-MM-yyyy HH:mm",
                "dd-MMM-yyyy hh:mm a",
                "dd-MMM-yyyy HH:mm:ss",
                "dd/MM/yyyy hh:mm a"
        }
                : new String[]{
                "dd-MM-yyyy",
                "dd-MMM-yyyy",
                "dd/MM/yyyy",
                "yyyy-MM-dd"
        };
        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.ENGLISH);
                sdf.setLenient(false);
                return sdf.parse(valueToParse);
            } catch (ParseException ignored) {
            }
        }
        if (hasTime) {
            return parseTransferTxnDate(datePart, null);
        }
        return null;
    }

    private Long resolveToBranchIdForTransOut(SUGMAIGPPSTRANS_HDRDto farmDto) {
        if (farmDto.getTo_branch_id() != null) {
            return farmDto.getTo_branch_id().longValue();
        }
        if (farmDto.getTo_farm_id() != null) {
            return farmDto.getTo_farm_id().longValue();
        }
        if (farmDto.getDetails() != null) {
            for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto detail : farmDto.getDetails()) {
                if (detail.getTo_farm_id() != null) {
                    return detail.getTo_farm_id().longValue();
                }
            }
        }
        return null;
    }

    private Long resolveFromBranchId(VehicleGateInOutDto entry) {
        return entry.getFROM_BRANCH_ID();
    }

    private VehicleGateInOutDto mapToVehicleGateInOutDto(SugMaiBreederVehicleGateinout record) {
        VehicleGateInOutDto dto = new VehicleGateInOutDto();
        dto.setGATE_IN_ID(record.getGateInId());
        dto.setFROM_BRANCH_ID(record.getFromBranchId());
        dto.setVEHICLE_NO(record.getVehicleNo());
        dto.setDRIVER_NAME(record.getDriverName());
        dto.setDRIVER_MOBILE_NO(record.getDriverMobileNo());
        dto.setPURPOSE(record.getPurpose());
        dto.setFROM_GATE_IN_DATE(formatDate(record.getFromGateInDate()));
        dto.setFROM_GATE_OUT_DATE(formatDate(record.getFromGateOutDate()));
        dto.setFROM_CREATED_BY(record.getFromCreatedBy());
        dto.setFROM_CREATED_DATE(formatDate(record.getFromCreatedDate()));
        dto.setFROM_UPDATED_BY(record.getFromUpdatedBy());
        dto.setFROM_UPDATED_DATE(formatDate(record.getFromUpdatedDate()));
        dto.setTO_GATE_IN_DATE(formatDate(record.getToGateInDate()));
        dto.setTO_GATE_OUT_DATE(formatDate(record.getToGateOutDate()));
        dto.setTO_BRANCH_ID(record.getToBranchId());
        dto.setTO_FARM_CREATED_BY(record.getToFarmCreatedBy());
        dto.setTO_FARM_CREATED_DATE(formatDate(record.getToFarmCreatedDate()));
        dto.setTO_FARM_UPDATED_BY(record.getToFarmUpdatedBy());
        dto.setTO_FARM_UPDATED_DATE(formatDate(record.getToFarmUpdatedDate()));
        dto.setSHIPMENT_NO(record.getShipmentNo());
        dto.setORDER_NO(record.getOrderNo());
        dto.setIN_STATUS(record.getInStatus());
        return dto;
    }

    private void applyEditVehicleGateInOutFields(SugMaiBreederVehicleGateinout gateInOut, VehicleGateInOutDto entry) {
        if (entry.getVEHICLE_NO() != null && !entry.getVEHICLE_NO().isBlank()) {
            gateInOut.setVehicleNo(entry.getVEHICLE_NO());
        }
        if (entry.getDRIVER_NAME() != null) {
            gateInOut.setDriverName(entry.getDRIVER_NAME());
        }
        if (entry.getDRIVER_MOBILE_NO() != null) {
            gateInOut.setDriverMobileNo(entry.getDRIVER_MOBILE_NO());
        }
        if (entry.getPURPOSE() != null) {
            gateInOut.setPurpose(entry.getPURPOSE());
        }
        if (entry.getFROM_GATE_IN_DATE() != null && !entry.getFROM_GATE_IN_DATE().isBlank()) {
            Date fromGateInDate = parseGateDate(entry.getFROM_GATE_IN_DATE());
            if (fromGateInDate == null) {
                throw new IllegalArgumentException("Invalid GATE_IN_DATE / FROM_GATE_IN_DATE format");
            }
            gateInOut.setFromGateInDate(fromGateInDate);
        }
        if (entry.getFROM_GATE_OUT_DATE() != null && !entry.getFROM_GATE_OUT_DATE().isBlank()) {
            Date fromGateOutDate = parseGateDate(entry.getFROM_GATE_OUT_DATE());
            if (fromGateOutDate == null) {
                throw new IllegalArgumentException("Invalid GATE_OUT_DATE / FROM_GATE_OUT_DATE format");
            }
            gateInOut.setFromGateOutDate(fromGateOutDate);
        }
        if (entry.getFROM_UPDATED_BY() != null) {
            gateInOut.setFromUpdatedBy(entry.getFROM_UPDATED_BY());
        }
        gateInOut.setFromUpdatedDate(new Date());
    }

    private Date parseGateDate(String dateValue) {
        if (dateValue == null || dateValue.isBlank()) {
            return null;
        }
        String trimmed = dateValue.trim();
        String[] dateTimePatterns = {
                fromdateFormat,
                "dd-MMM-yyyy HH:mm:ss",
                "dd-MMM-yyyy HH:mm",
                "dd-MM-yyyy HH:mm:ss",
                "dd-MM-yyyy HH:mm",
                "dd-MMM-yyyy hh:mm a",
                "dd-MM-yyyy hh:mm a",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss"
        };
        for (String pattern : dateTimePatterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.ENGLISH);
                sdf.setLenient(false);
                return sdf.parse(trimmed);
            } catch (ParseException ignored) {
            }
        }
        Date parsedDate = parseTransferTxnDate(trimmed, null);
        if (parsedDate == null) {
            parsedDate = getTxnDateString(trimmed, fromdateFormat);
        }
        if (parsedDate == null) {
            parsedDate = getTxnDateString(trimmed, fromdateFormat1);
        }
        return parsedDate;
    }

    private String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(fromdateFormat).format(date);
    }

    @Override
    public ArrayList<FromFarmShedTransferDetailsDto> gettranfershedmaster(String branchID) {
        // BranchUser.FeedAllocationDetails details = new BranchUser.FeedAllocationDetails();
        ArrayList<FromFarmShedTransferDetailsDto> shedDetailsArrayList = new ArrayList<FromFarmShedTransferDetailsDto>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.gettranfershedmaster");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                FromFarmShedTransferDetailsDto shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, FromFarmShedTransferDetailsDto.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        //  details.setFarmFlockDetails(shedDetailsArrayList);
        //  details.setGardeMstDetails(getgrademst(branchID));
        return shedDetailsArrayList;
    }
    @Override
    public String getTransOutPriceCheck(String fromId, String toId, String itemId, String transDate, String flockID) {
        try {
            if(itemId.equalsIgnoreCase("Female") || itemId.equalsIgnoreCase("Male") )
            {
                itemId=itemId.substring(0, 1);
            }
            Object result = entityManager
                    .createNativeQuery("SELECT sug_mai_gpps_mob_pkg.gettransout_price_check(:fromId,:toId,:itemId,:transDate,:flockID) FROM dual")
                    .setParameter("fromId", fromId)
                    .setParameter("toId", toId)
                    .setParameter("itemId", itemId)
                    .setParameter("transDate", transDate)
                    .setParameter("flockID", flockID)
                    .getSingleResult();
            return result != null ? result.toString() : "Error is Transfer Item1";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error is Transfer Item2";
        }
    }

    @Override
    public ArrayList<TransferPlace.OtherItemDetails> getOtherItemDetails(BranchRequest branchRequest) {
        ArrayList<TransferPlace.OtherItemDetails> shedDetailsArrayList = new ArrayList<TransferPlace.OtherItemDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getotheritem_transfer");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                TransferPlace.OtherItemDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.OtherItemDetails.class);
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        //  details.setFarmFlockDetails(shedDetailsArrayList);
        //  details.setGardeMstDetails(getgrademst(branchID));
        return shedDetailsArrayList;
    }
    @Override
    public BranchUser.DailyEntryCompletedDetails getDailyShedEntryDetails(String branchID, String batchID, String flock, String shedNo) {
        BranchUser.DailyEntryCompletedDetails standardDetailsArrayList = new BranchUser.DailyEntryCompletedDetails();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshedentry_details");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, batchID);
            storedProcedureQuery.setParameter(3, flock);
            storedProcedureQuery.setParameter(4, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.DailyEntryCompletedDetails standardDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.DailyEntryCompletedDetails.class);
                return standardDetails;
            }
        } catch (Exception e) {
            System.err.println("Error in getDailyShedEntryDetails: " + e.getMessage());
            e.printStackTrace();
        }
        return standardDetailsArrayList;
    }

    @Override
    public ItemLocationDto getItemLocation(String flockNo, String branchId) {
        ItemLocationDto itemLocationDto = null;
        try {
            StoredProcedureQuery storedProcedureQuery;
            try {
                storedProcedureQuery = entityManager.createStoredProcedureQuery("get_item_location");
                storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
                storedProcedureQuery.registerStoredProcedureParameter(2, Object.class, ParameterMode.IN);
                storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
                storedProcedureQuery.setParameter(1, flockNo);
                storedProcedureQuery.setParameter(2, branchId != null && !branchId.isEmpty() ? new BigDecimal(branchId) : null);
                storedProcedureQuery.execute();
            } catch (Exception ex) {
                storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.get_item_location");
                storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
                storedProcedureQuery.registerStoredProcedureParameter(2, Object.class, ParameterMode.IN);
                storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
                storedProcedureQuery.setParameter(1, flockNo);
                storedProcedureQuery.setParameter(2, branchId != null && !branchId.isEmpty() ? new BigDecimal(branchId) : null);
                storedProcedureQuery.execute();
            }

            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            if (resultSet != null && resultSet.next()) {
                itemLocationDto = ResultSetMapper.mapResultSetToObject(resultSet, ItemLocationDto.class);
                if (itemLocationDto != null) {
                    if (itemLocationDto.getInventoryLocationId() == null) {
                        Object locIdObj = resultSet.getObject("inventory_location_id");
                        if (locIdObj != null) {
                            itemLocationDto.setInventoryLocationId(new BigDecimal(locIdObj.toString()));
                        }
                    }
                    if (itemLocationDto.getSegment1() == null) {
                        itemLocationDto.setSegment1(resultSet.getString("segment1"));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error in getItemLocation: " + e.getMessage());
            e.printStackTrace();
        }
        return itemLocationDto;
    }

    private void prepareBirdTransferPayload(ArrayList<SUGMAIGPPSTRANS_HDRDto> entry, String transferType) {
        if (entry == null || entry.isEmpty()) {
            return;
        }
        for (SUGMAIGPPSTRANS_HDRDto farmDto : entry) {
            if (farmDto == null) {
                continue;
            }
            if (farmDto.transfer_type == null || farmDto.transfer_type.isBlank()) {
                farmDto.transfer_type = transferType;
            }
            if (farmDto.to_farm_id == null && farmDto.to_branch_id != null) {
                farmDto.to_farm_id = farmDto.to_branch_id;
            }

            String headerFlock = farmDto.flockNo;
            if ((headerFlock == null || headerFlock.isBlank()) && farmDto.getDetails() != null) {
                for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl : farmDto.getDetails()) {
                    if (dtl != null && dtl.resolvedFlockNo() != null) {
                        headerFlock = dtl.resolvedFlockNo();
                        break;
                    }
                }
            }
            if (headerFlock != null && !headerFlock.isBlank()) {
                farmDto.flockNo = headerFlock;
            }

            String reason = farmDto.transReason != null && !farmDto.transReason.isBlank() ? farmDto.transReason : farmDto.transfer_rsn;
            if ((reason == null || reason.isBlank()) && farmDto.getDetails() != null) {
                for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl : farmDto.getDetails()) {
                    if (dtl != null && dtl.transReason != null && !dtl.transReason.isBlank()) {
                        reason = dtl.transReason;
                        break;
                    }
                }
            }
            if (reason != null && !reason.isBlank()) {
                farmDto.transReason = reason;
                farmDto.transfer_rsn = reason;
            }

            if (farmDto.getDetails() != null) {
                for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto dtl : farmDto.getDetails()) {
                    if (dtl == null) {
                        continue;
                    }
                    if (dtl.txn_type == null || dtl.txn_type.isBlank()) {
                        dtl.txn_type = "BIRD";
                    }
                    if (dtl.from_farm_id == null) {
                        dtl.from_farm_id = farmDto.from_farm_id;
                    }
                    if (dtl.to_farm_id == null) {
                        dtl.to_farm_id = farmDto.to_farm_id;
                    }
                    if (dtl.flockNo == null || dtl.flockNo.isBlank()) {
                        dtl.flockNo = headerFlock;
                    }
                    if (dtl.transReason == null || dtl.transReason.isBlank()) {
                        dtl.transReason = reason;
                    }
                    if (dtl.transfer_type == null || dtl.transfer_type.isBlank()) {
                        dtl.transfer_type = transferType;
                    }
                    if (dtl.location_TYPE == null || dtl.location_TYPE.isBlank()) {
                        dtl.location_TYPE = farmDto.location_TYPE;
                    }
                    if (dtl.TXN_TIME == null || dtl.TXN_TIME.isBlank()) {
                        dtl.TXN_TIME = farmDto.txn_time;
                    }
                    if (dtl.postedflg == null || dtl.postedflg.isBlank()) {
                        dtl.postedflg = farmDto.postedflg;
                    }
                    if (dtl.post_to_ERP == null || dtl.post_to_ERP.isBlank()) {
                        dtl.post_to_ERP = farmDto.post_to_ERP;
                    }
                    if (dtl.DEVICEID == null || dtl.DEVICEID.isBlank()) {
                        dtl.DEVICEID = farmDto.DEVICEID;
                    }
                }
            }
        }
    }

    private long getNextTransHeaderSeq() {
        Object singleResult = entityManager
                .createNativeQuery("SELECT SUG_MAI_GPPS_TRANS_HDR_S.NEXTVAL FROM DUAL")
                .getSingleResult();
        return ((Number) singleResult).longValue();
    }

    private void assignTxnHeaderId(SugMaiGppsTransHdr header, SUGMAIGPPSTRANS_HDRDto farmDto) {
        String transType = farmDto != null ? farmDto.getTransfer_type() : null;
        if (transType != null && "IN".equalsIgnoreCase(transType.trim())) {
            if (farmDto.getTxn_header_id() != null && !farmDto.getTxn_header_id().isBlank()) {
                try {
                    long headerIdFromPayload = Long.parseLong(farmDto.getTxn_header_id().trim());
                    header.setTXN_HEADER_ID(headerIdFromPayload);
                    return;
                } catch (NumberFormatException ignored) {}
            }
        }
        header.setTXN_HEADER_ID(getNextTransHeaderSeq());
    }

    private long getNextTransDtlSeq() {
        Object singleResult = entityManager
                .createNativeQuery("SELECT SUG_MAI_GPPS_TRANS_DTL_S.NEXTVAL FROM DUAL")
                .getSingleResult();
        return ((Number) singleResult).longValue();
    }

    private Optional<SugMaiGppsTransDtl> findSourceTransferOutDtl(long txnHeaderId, SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto detailDto, int detailIndex, Set<Long> usedLineIds) {
        try {
            @SuppressWarnings("unchecked")
            List<SugMaiGppsTransDtl> rows = entityManager.createQuery(
                            "select d from SugMaiGppsTransDtl d where d.TXN_HEADER_ID = :hdrId "
                                    + "order by d.TXN_LINE_ID asc",
                            SugMaiGppsTransDtl.class)
                    .setParameter("hdrId", txnHeaderId)
                    .getResultList();
            if (rows.isEmpty()) {
                return Optional.empty();
            }

            // 1. Try payload line id if specified
            if (detailDto != null && detailDto.getTxn_line_id() != null && !detailDto.getTxn_line_id().isBlank()) {
                try {
                    long targetLineId = Long.parseLong(detailDto.getTxn_line_id().trim());
                    for (SugMaiGppsTransDtl d : rows) {
                        if (d.getTXN_LINE_ID() == targetLineId && (usedLineIds == null || !usedLineIds.contains(d.getTXN_LINE_ID()))) {
                            return Optional.of(d);
                        }
                    }
                } catch (NumberFormatException ignored) {}
            }

            String targetBirdType = detailDto != null && detailDto.getBird_type() != null ? detailDto.getBird_type().trim() : null;
            BigDecimal targetQty = detailDto != null ? (detailDto.getQty() != null ? detailDto.getQty() : detailDto.getReceiving_qty()) : null;

            // 2. Best match: BIRD_TYPE + QTY + Line/Side
            if (targetBirdType != null && targetQty != null) {
                for (SugMaiGppsTransDtl d : rows) {
                    if (usedLineIds != null && usedLineIds.contains(d.getTXN_LINE_ID())) {
                        continue;
                    }
                    if (targetBirdType.equalsIgnoreCase(d.getBIRD_TYPE())
                            && d.getQTY() != null && d.getQTY().compareTo(targetQty) == 0) {
                        boolean lineMatch = (detailDto.getFromLine() == null || detailDto.getFromLine().isBlank() || Objects.equals(detailDto.getFromLine().trim(), d.getFROM_LINE_NAME()));
                        boolean sideMatch = (detailDto.getFromSide() == null || detailDto.getFromSide().isBlank() || Objects.equals(detailDto.getFromSide().trim(), d.getFROM_SIDE_NAME()));
                        if (lineMatch && sideMatch) {
                            return Optional.of(d);
                        }
                    }
                }

                // 3. Match: BIRD_TYPE + QTY
                for (SugMaiGppsTransDtl d : rows) {
                    if (usedLineIds != null && usedLineIds.contains(d.getTXN_LINE_ID())) {
                        continue;
                    }
                    if (targetBirdType.equalsIgnoreCase(d.getBIRD_TYPE())
                            && d.getQTY() != null && d.getQTY().compareTo(targetQty) == 0) {
                        return Optional.of(d);
                    }
                }
            }

            // 4. Match: BIRD_TYPE alone
            if (targetBirdType != null) {
                for (SugMaiGppsTransDtl d : rows) {
                    if (usedLineIds != null && usedLineIds.contains(d.getTXN_LINE_ID())) {
                        continue;
                    }
                    if (targetBirdType.equalsIgnoreCase(d.getBIRD_TYPE())) {
                        return Optional.of(d);
                    }
                }
            }

            // 5. Index-based match
            if (detailIndex >= 0 && detailIndex < rows.size()) {
                SugMaiGppsTransDtl candidate = rows.get(detailIndex);
                if (usedLineIds == null || !usedLineIds.contains(candidate.getTXN_LINE_ID())) {
                    return Optional.of(candidate);
                }
            }

            // 6. Fallback: find any unused row
            for (SugMaiGppsTransDtl d : rows) {
                if (usedLineIds == null || !usedLineIds.contains(d.getTXN_LINE_ID())) {
                    return Optional.of(d);
                }
            }

            return Optional.empty();
        } catch (Exception e) {
            System.err.println("findSourceTransferOutDtl: " + e.getMessage());
            return Optional.empty();
        }
    }

    private void enrichTransferInDtlFromOut(SugMaiGppsTransDtl inDtl, SugMaiGppsTransDtl outDtl) {
        if (inDtl == null || outDtl == null) {
            return;
        }
        if (inDtl.getTXN_LINE_ID() == 0 && outDtl.getTXN_LINE_ID() > 0) {
            inDtl.setTXN_LINE_ID(outDtl.getTXN_LINE_ID());
        }
        if (outDtl.getTYPE() != null && !outDtl.getTYPE().isBlank()) {
            inDtl.setTYPE(outDtl.getTYPE());
        }
        if ((inDtl.getFLOCK_NO() == null || inDtl.getFLOCK_NO().isBlank() || isUnresolvedFlock(inDtl.getFLOCK_NO()))
                && outDtl.getFLOCK_NO() != null && !outDtl.getFLOCK_NO().isBlank()) {
            inDtl.setFLOCK_NO(outDtl.getFLOCK_NO());
        }
        if ((inDtl.getFROM_LINE_NAME() == null || inDtl.getFROM_LINE_NAME().isBlank()) && outDtl.getFROM_LINE_NAME() != null) {
            inDtl.setFROM_LINE_NAME(outDtl.getFROM_LINE_NAME());
        }
        if ((inDtl.getTO_LINE_NAME() == null || inDtl.getTO_LINE_NAME().isBlank()) && outDtl.getTO_LINE_NAME() != null) {
            inDtl.setTO_LINE_NAME(outDtl.getTO_LINE_NAME());
        }
        if ((inDtl.getFROM_SIDE_NAME() == null || inDtl.getFROM_SIDE_NAME().isBlank()) && outDtl.getFROM_SIDE_NAME() != null) {
            inDtl.setFROM_SIDE_NAME(outDtl.getFROM_SIDE_NAME());
        }
        if ((inDtl.getTO_SIDE_NAME() == null || inDtl.getTO_SIDE_NAME().isBlank()) && outDtl.getTO_SIDE_NAME() != null) {
            inDtl.setTO_SIDE_NAME(outDtl.getTO_SIDE_NAME());
        }
        if ((inDtl.getBREEDNAME() == null || inDtl.getBREEDNAME().isBlank()) && outDtl.getBREEDNAME() != null) {
            inDtl.setBREEDNAME(outDtl.getBREEDNAME());
        }
        if ((inDtl.getAGE() == null || inDtl.getAGE().signum() == 0) && outDtl.getAGE() != null) {
            inDtl.setAGE(outDtl.getAGE());
        }
        if (inDtl.getFROM_BATCH_ID() == null && outDtl.getFROM_BATCH_ID() != null) {
            inDtl.setFROM_BATCH_ID(outDtl.getFROM_BATCH_ID());
        }
    }

    private void assignTxnLineId(SugMaiGppsTransDtl dtl, SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto detailDto, String transferType, int detailIndex, Set<Long> usedLineIds) {
        if ("IN".equalsIgnoreCase(transferType)) {
            Optional<SugMaiGppsTransDtl> sourceOutOpt = findSourceTransferOutDtl(dtl.getTXN_HEADER_ID(), detailDto, detailIndex, usedLineIds);
            if (sourceOutOpt.isPresent()) {
                SugMaiGppsTransDtl outDtl = sourceOutOpt.get();
                enrichTransferInDtlFromOut(dtl, outDtl);
                if (dtl.getTXN_LINE_ID() > 0) {
                    if (usedLineIds != null) {
                        usedLineIds.add(dtl.getTXN_LINE_ID());
                    }
                    return;
                }
            }
        }
        dtl.setTXN_LINE_ID(getNextTransDtlSeq());
    }

    private void saveTransDtlRecord(SugMaiGppsTransDtl dtl) {
        entityManager.createNativeQuery("""
            INSERT INTO SUG.SUG_MAI_GPPS_TRANS_DTL (
                DEVICE_ID, TXN_HEADER_ID, TXN_LINE_ID, FROM_FARM_ID, TO_FARM_ID,
                FROM_INVENTORY_LOCATION_ID, FROM_INVENTORY_LOC_DESC, FROM_BATCH_ID,
                TO_INVENTORY_LOCATION_ID, TO_BATCH_ID, TXN_TYPE, BIRD_TYPE,
                ITEM_ID, ITEM_DESC, UOM, STOCK_QTY, QTY, DAYS, RECEIVING_QTY,
                DIFF_QTY, ENTRY_CREATION_DATE, CREATED_DATE, POSTED_FLAG, AGE,
                ERROR_MSG, POST_TO_ERP, LOTNUMBER, LAY_DATE, LOCATION_TYPE,
                TXN_TIME, BREEDNAME, TYPE, FLOCK_NO, FROM_LINE_NAME, TO_LINE_NAME,
                FROM_SIDE_NAME, TO_SIDE_NAME
            ) VALUES (
                :deviceId, :txnHeaderId, :txnLineId, :fromFarmId, :toFarmId,
                :fromInvLocId, :fromInvLocDesc, :fromBatchId,
                :toInvLocId, :toBatchId, :txnType, :birdType,
                :itemId, :itemDesc, :uom, :stockQty, :qty, :days, :receivingQty,
                :diffQty, :entryCreationDate, :createdDate, :postedFlag, :age,
                :errorMsg, :postToErp, :lotNumber, :layDate, :locationType,
                :txnTime, :breedName, :type, :flockNo, :fromLine, :toLine,
                :fromSide, :toSide
            )
            """)
                .setParameter("deviceId", dtl.getDEVICE_ID())
                .setParameter("txnHeaderId", dtl.getTXN_HEADER_ID())
                .setParameter("txnLineId", dtl.getTXN_LINE_ID())
                .setParameter("fromFarmId", dtl.getFROM_FARM_ID())
                .setParameter("toFarmId", dtl.getTO_FARM_ID())
                .setParameter("fromInvLocId", dtl.getFROM_INVENTORY_LOCATION_ID())
                .setParameter("fromInvLocDesc", dtl.getFROM_INVENTORY_LOC_DESC())
                .setParameter("fromBatchId", dtl.getFROM_BATCH_ID())
                .setParameter("toInvLocId", dtl.getTO_INVENTORY_LOCATION_ID())
                .setParameter("toBatchId", dtl.getTO_BATCH_ID())
                .setParameter("txnType", dtl.getTXN_TYPE())
                .setParameter("birdType", dtl.getBIRD_TYPE())
                .setParameter("itemId", dtl.getITEM_ID())
                .setParameter("itemDesc", dtl.getITEM_DESC())
                .setParameter("uom", dtl.getUOM())
                .setParameter("stockQty", dtl.getSTOCK_QTY())
                .setParameter("qty", dtl.getQTY())
                .setParameter("days", dtl.getDAYS())
                .setParameter("receivingQty", dtl.getRECEIVING_QTY())
                .setParameter("diffQty", dtl.getDIFF_QTY())
                .setParameter("entryCreationDate", dtl.getENTRY_CREATION_DATE() != null ? dtl.getENTRY_CREATION_DATE() : new Date())
                .setParameter("createdDate", dtl.getCREATED_DATE() != null ? dtl.getCREATED_DATE() : new Date())
                .setParameter("postedFlag", dtl.getPOSTED_FLAG())
                .setParameter("age", dtl.getAGE())
                .setParameter("errorMsg", dtl.getERROR_MSG())
                .setParameter("postToErp", dtl.getPOST_TO_ERP())
                .setParameter("lotNumber", dtl.getLOTNUMBER())
                .setParameter("layDate", dtl.getLAY_DATE())
                .setParameter("locationType", dtl.getLOCATION_TYPE())
                .setParameter("txnTime", dtl.getTXN_TIME())
                .setParameter("breedName", dtl.getBREEDNAME())
                .setParameter("type", dtl.getTYPE())
                .setParameter("flockNo", dtl.getFLOCK_NO())
                .setParameter("fromLine", dtl.getFROM_LINE_NAME())
                .setParameter("toLine", dtl.getTO_LINE_NAME())
                .setParameter("fromSide", dtl.getFROM_SIDE_NAME())
                .setParameter("toSide", dtl.getTO_SIDE_NAME())
                .executeUpdate();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public String saveBirdTransOut(ArrayList<SUGMAIGPPSTRANS_HDRDto> entry) {
        String fromdateFormat1 = "dd-MM-yyyy";
        try {
            if (entry == null || entry.isEmpty()) {
                throw new IllegalArgumentException("Bird transfer out payload is empty");
            }
            prepareBirdTransferPayload(entry, "OUT");
            for (SUGMAIGPPSTRANS_HDRDto FarmDto : entry) {
                if (FarmDto.getDetails() == null || FarmDto.getDetails().isEmpty()) {
                    throw new IllegalArgumentException("Transfer details are required");
                }
                SugMaiGppsTransHdr sugmaigppstransHdrModels = new SugMaiGppsTransHdr();
                sugmaigppstransHdrModels.setDEVICE_ID( new BigDecimal("123456"));
//                if (sugmaigppstransHdrModels.getDEVICE_ID() == null) {
//                    sugmaigppstransHdrModels.setDEVICE_ID(new BigDecimal("123456"));
//                }
                sugmaigppstransHdrModels.setEMPCODE(FarmDto.getEmpcode());
                sugmaigppstransHdrModels.setFROM_FARM_ID(FarmDto.getFrom_farm_id());
                sugmaigppstransHdrModels.setFROM_FARM_NAME(FarmDto.getFrom_farm_name());
                sugmaigppstransHdrModels.setTO_FARM_ID(FarmDto.getTo_farm_id() != null ? FarmDto.getTo_farm_id() : FarmDto.getTo_branch_id());
                sugmaigppstransHdrModels.setTRANS_TYPE("OUT");
                sugmaigppstransHdrModels.setTXN_DATE(getTxnDateString(FarmDto.getTxn_date(), fromdateFormat1));
                sugmaigppstransHdrModels.setVEHICLE_NO(FarmDto.getVehicle_no());
                sugmaigppstransHdrModels.setOUT_PASS_NO(FarmDto.getOut_pass_no());
                sugmaigppstransHdrModels.setRECEIVER_NAME(FarmDto.getReceiver_name());
                sugmaigppstransHdrModels.setTRANS_REASON(resolveHeaderTransferType(FarmDto));
                sugmaigppstransHdrModels.setENTRY_CREATION_DATE(new Date());
                sugmaigppstransHdrModels.setCREATED_DATE(new Date());
                sugmaigppstransHdrModels.setPOSTED_FLAG(FarmDto.getPostedflg());
                sugmaigppstransHdrModels.setPOST_TO_ERP(FarmDto.getPost_to_ERP());
                sugmaigppstransHdrModels.setLOCATION_TYPE(FarmDto.getLocation_TYPE());
                sugmaigppstransHdrModels.setTXN_TIME(FarmDto.getTxn_time());
                sugmaigppstransHdrModels.setVEHICLE_TYPE(FarmDto.getVehicletype());
                sugmaigppstransHdrModels.setTRANS_MODE(FarmDto.getTransportmode());
                sugmaigppstransHdrModels.setTRAY_NOS(FarmDto.getTraynumber());
                sugmaigppstransHdrModels.setBOX_NOS(FarmDto.getBoxnumber());
                sugmaigppstransHdrModels.setPACK_MATERIAL(FarmDto.getPackmaterial());
                sugmaigppstransHdrModels.setSOURCE_APP("NEW");
                if (FarmDto.getPid() != null && !FarmDto.getPid().isBlank()) {
                    try {
                        sugmaigppstransHdrModels.setPLAN_DTL_ID(Long.parseLong(String.valueOf(FarmDto.getPid())));
                    } catch (Exception ignored) {}
                }

                applyBirdTransferHdrFlockAndType(FarmDto, sugmaigppstransHdrModels);
                assignTxnHeaderId(sugmaigppstransHdrModels, FarmDto);

                entityManager.persist(sugmaigppstransHdrModels);
                SugMaiGppsTransHdr sugmaigppstransHdrModels1 = sugmaigppstransHdrModels;
                long txn_id = sugmaigppstransHdrModels1.getTXN_HEADER_ID();
                Set<Long> usedLineIds = new HashSet<>();
                int detailIndex = 0;

                for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto FarmDto1 : FarmDto.getDetails()) {
                    SugMaiGppsTransDtl sugMaiGppsTransDtlModels = new SugMaiGppsTransDtl();
                    sugMaiGppsTransDtlModels.setDEVICE_ID(new BigDecimal("123456"));
                    sugMaiGppsTransDtlModels.setTXN_HEADER_ID(txn_id);
                    assignTxnLineId(sugMaiGppsTransDtlModels, FarmDto1, "OUT", detailIndex, usedLineIds);
                    detailIndex++;
                    sugMaiGppsTransDtlModels.setFROM_FARM_ID(FarmDto1.getFrom_farm_id() != null ? FarmDto1.getFrom_farm_id() : FarmDto.getFrom_farm_id());
                    sugMaiGppsTransDtlModels.setTO_FARM_ID(FarmDto1.getTo_farm_id() != null ? FarmDto1.getTo_farm_id() : FarmDto.getTo_farm_id());

                    BigDecimal fromFarmId = FarmDto.getFrom_farm_id();
                    Object[] fromLocation = getFromInventoryLocation(FarmDto1.getFrom_batch_id(), fromFarmId);

                    if (FarmDto1.getFrom_inventory_location_id() != null && FarmDto1.getFrom_inventory_location_id().signum() > 0) {
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(FarmDto1.getFrom_inventory_location_id());
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(FarmDto1.getFrom_inventory_loc_desc());
                    } else if (fromLocation != null) {
                        if (fromLocation[0] instanceof Number) {
                            sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(BigDecimal.valueOf(((Number) fromLocation[0]).longValue()));
                        }
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(fromLocation[1] == null ? null : String.valueOf(fromLocation[1]));
                    } else {
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(FarmDto1.getFrom_inventory_location_id());
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(FarmDto1.getFrom_inventory_loc_desc());
                    }

                    sugMaiGppsTransDtlModels.setFROM_BATCH_ID(normalizeBatchId(FarmDto1.getFrom_batch_id()));
                    sugMaiGppsTransDtlModels.setTO_BATCH_ID(normalizeBatchId(FarmDto1.getTo_batch_id()));
                    sugMaiGppsTransDtlModels.setTXN_TYPE("BIRD");

                    String birdType = FarmDto1.getBird_type() == null ? "F" : FarmDto1.getBird_type().trim();
                    sugMaiGppsTransDtlModels.setBIRD_TYPE(birdType.isEmpty() ? "F" : birdType.substring(0, 1).toUpperCase(Locale.ENGLISH));
                    sugMaiGppsTransDtlModels.setITEM_DESC(FarmDto1.getItem_desc() != null && !FarmDto1.getItem_desc().isBlank() ? FarmDto1.getItem_desc() : "NA");
                    sugMaiGppsTransDtlModels.setFLOCK_NO(detailFlockNo(FarmDto1) != null ? detailFlockNo(FarmDto1) : sugmaigppstransHdrModels.getFLOCK_NO());
                    sugMaiGppsTransDtlModels.setTYPE(clipTransHdrTypeColumn(detailTransReason(FarmDto1) != null ? detailTransReason(FarmDto1) : sugmaigppstransHdrModels.getTRANS_REASON()));

                    sugMaiGppsTransDtlModels.setITEM_ID(FarmDto1.getItem_id());
                    String locType = FarmDto1.getLocation_TYPE() != null ? FarmDto1.getLocation_TYPE() : FarmDto.getLocation_TYPE();
                    if ("HATCHERY".equalsIgnoreCase(String.valueOf(locType).trim())) {
                        sugMaiGppsTransDtlModels.setTO_INVENTORY_LOCATION_ID(Long.valueOf(get_locator_inv_id(String.valueOf(sugMaiGppsTransDtlModels.getTO_FARM_ID()))));
                    } else if (FarmDto1.getTo_inventory_location_id() != null && FarmDto1.getTo_inventory_location_id() > 0) {
                        sugMaiGppsTransDtlModels.setTO_INVENTORY_LOCATION_ID(FarmDto1.getTo_inventory_location_id());
                    }

                    sugMaiGppsTransDtlModels.setUOM(FarmDto1.getUom());
                    sugMaiGppsTransDtlModels.setSTOCK_QTY(FarmDto1.getStock_qty());
                    sugMaiGppsTransDtlModels.setQTY(FarmDto1.getQty());
                    sugMaiGppsTransDtlModels.setDAYS(FarmDto1.getDays());
                    sugMaiGppsTransDtlModels.setRECEIVING_QTY(FarmDto1.getReceiving_qty());
                    sugMaiGppsTransDtlModels.setDIFF_QTY(FarmDto1.getDiff_qty());
                    sugMaiGppsTransDtlModels.setENTRY_CREATION_DATE(new Date());
                    sugMaiGppsTransDtlModels.setCREATED_DATE(new Date());
                    sugMaiGppsTransDtlModels.setPOSTED_FLAG(FarmDto1.getPostedflg() != null ? FarmDto1.getPostedflg() : FarmDto.getPostedflg());
                    sugMaiGppsTransDtlModels.setAGE(FarmDto1.getAge());
                    sugMaiGppsTransDtlModels.setPOST_TO_ERP(FarmDto1.getPost_to_ERP() != null ? FarmDto1.getPost_to_ERP() : FarmDto.getPost_to_ERP());

                    String lot = FarmDto1.getLotnumber();
                    sugMaiGppsTransDtlModels.setLOTNUMBER(lot == null || lot.isBlank() ? null : lot.trim());
                    if (FarmDto1.getLaydate() != null && !Objects.equals(FarmDto1.getLaydate(), "NA") && !FarmDto1.getLaydate().isBlank()) {
                        sugMaiGppsTransDtlModels.setLAY_DATE(getTxnDateString(FarmDto1.getLaydate(), fromdateFormat1));
                    }
                    if (!"HATCHERY".equalsIgnoreCase(String.valueOf(locType).trim())) {
                        sugMaiGppsTransDtlModels.setLOCATION_TYPE(locType);
                    }
                    sugMaiGppsTransDtlModels.setTXN_TIME(FarmDto1.getTXN_TIME() != null ? FarmDto1.getTXN_TIME() : FarmDto.getTxn_time());
                    String breed = FarmDto1.getBreedname();
                    sugMaiGppsTransDtlModels.setBREEDNAME(breed == null || breed.isBlank() ? null : breed.trim());
                    sugMaiGppsTransDtlModels.setFROM_LINE_NAME(FarmDto1.getFromLine());
                    sugMaiGppsTransDtlModels.setTO_LINE_NAME(FarmDto1.getToLine());
                    sugMaiGppsTransDtlModels.setFROM_SIDE_NAME(FarmDto1.getFromSide());
                    sugMaiGppsTransDtlModels.setTO_SIDE_NAME(FarmDto1.getToSide());

                    saveTransDtlRecord(sugMaiGppsTransDtlModels);

                    if (FarmDto1.getQty() != null && FarmDto1.getQty().doubleValue() > 0) {
                        String fromLine = FarmDto1.getFromLine();
                        String fromSide = FarmDto1.getFromSide();
                        String shedNo = sugMaiGppsTransDtlModels.getFROM_INVENTORY_LOC_DESC();
                        if (shedNo == null || shedNo.isBlank()) {
                            shedNo = FarmDto1.getFrom_inventory_loc_desc();
                        }
                        String flockId = sugMaiGppsTransDtlModels.getFLOCK_NO();
                        long qty = FarmDto1.getQty().longValue();
                        String sex = sugMaiGppsTransDtlModels.getBIRD_TYPE();

                        if (fromLine != null && !fromLine.isBlank()
                                && fromSide != null && !fromSide.isBlank()
                                && shedNo != null && !shedNo.isBlank()
                                && flockId != null && !flockId.isBlank()) {
                            String fc = farmCode(String.valueOf(FarmDto.getFrom_farm_id()));
                            if (fc == null || fc.isBlank()) {
                                fc = FarmDto.getFrom_farm_name();
                            }
                            try {
                                housingLineStockService.reduceNormalBirds(
                                        flockId,
                                        fc,
                                        shedNo,
                                        fromLine,
                                        fromSide,
                                        sex,
                                        qty,
                                        "BIRD_TRANS_OUT",
                                        sugmaigppstransHdrModels.getTXN_DATE() != null ? sugmaigppstransHdrModels.getTXN_DATE() : new Date(),
                                        FarmDto.getEmpcode(),
                                        txn_id,
                                        sugmaigppstransHdrModels.getTRANS_REASON(),
                                        "NORMAL",
                                        null
                                );
                            } catch (Exception lineEx) {
                                System.err.println("Housing line stock reduction failed for saveBirdTransOut: " + lineEx.getMessage());
                                lineEx.printStackTrace();
                            }
                        }
                    }
                }
                entityManager.flush();

                try {
                    self.runVehicleGateSideEffectsAfterTransSave(FarmDto, false);
                } catch (Exception gateEx) {
                    System.err.println("Gate side-effect failed for saveBirdTransOut: " + gateEx.getMessage());
                    gateEx.printStackTrace();
                }

                try {
                    postBirdTransferOutDailyEntry(sugmaigppstransHdrModels1, FarmDto);
                } catch (Exception postEx) {
                    System.err.println("TRANSFER_ALL failed for saveBirdTransOut: " + postEx.getMessage());
                    postEx.printStackTrace();
                }
                markTransPlanHdrInactiveAfterBirdTransOut(FarmDto, sugmaigppstransHdrModels1);
                applyEggLoadDateAfterTransferOut(FarmDto);
            }
        } catch (Exception e) {
            String msg = rootCauseMessage(e);
            System.out.println("Error in saveBirdTransOut: " + msg);
            e.printStackTrace();
            throw new IllegalStateException("Bird transfer out save failed: " + msg, e);
        }
        return "200";
    }

    @Override
    @org.springframework.transaction.annotation.Transactional//(rollbackFor = Exception.class)
    public String saveBirdTransIn(ArrayList<SUGMAIGPPSTRANS_HDRDto> entry) {
        String fromdateFormat1 = "dd-MM-yyyy";
        try {
            if (entry == null || entry.isEmpty()) {
                throw new IllegalArgumentException("Bird transfer in payload is empty");
            }
            prepareBirdTransferPayload(entry, "IN");
            for (SUGMAIGPPSTRANS_HDRDto FarmDto : entry) {
                if (FarmDto.getDetails() == null || FarmDto.getDetails().isEmpty()) {
                    throw new IllegalArgumentException("Transfer details are required");
                }
                SugMaiGppsTransHdr sugmaigppstransHdrModels = new SugMaiGppsTransHdr();
                sugmaigppstransHdrModels.setDEVICE_ID( new BigDecimal("123456"));
//                if (sugmaigppstransHdrModels.getDEVICE_ID() == null) {
//                    sugmaigppstransHdrModels.setDEVICE_ID(new BigDecimal("123456"));
//                }
                sugmaigppstransHdrModels.setEMPCODE(FarmDto.getEmpcode());
                sugmaigppstransHdrModels.setFROM_FARM_ID(FarmDto.getFrom_farm_id());
                sugmaigppstransHdrModels.setFROM_FARM_NAME(FarmDto.getFrom_farm_name());
                sugmaigppstransHdrModels.setTO_FARM_ID(FarmDto.getTo_farm_id() != null ? FarmDto.getTo_farm_id() : FarmDto.getTo_branch_id());
                sugmaigppstransHdrModels.setTRANS_TYPE("IN");
                sugmaigppstransHdrModels.setTXN_DATE(getTxnDateString(FarmDto.getTxn_date(), fromdateFormat1));
                sugmaigppstransHdrModels.setVEHICLE_NO(FarmDto.getVehicle_no());
                sugmaigppstransHdrModels.setOUT_PASS_NO(FarmDto.getOut_pass_no());
                sugmaigppstransHdrModels.setRECEIVER_NAME(FarmDto.getReceiver_name());
                sugmaigppstransHdrModels.setTRANS_REASON(resolveHeaderTransferType(FarmDto));
                sugmaigppstransHdrModels.setENTRY_CREATION_DATE(new Date());
                sugmaigppstransHdrModels.setCREATED_DATE(new Date());
                sugmaigppstransHdrModels.setPOSTED_FLAG(FarmDto.getPostedflg());
                sugmaigppstransHdrModels.setPOST_TO_ERP("N");
                sugmaigppstransHdrModels.setLOCATION_TYPE(FarmDto.getLocation_TYPE());
                sugmaigppstransHdrModels.setTXN_TIME(FarmDto.getTxn_time());
                sugmaigppstransHdrModels.setVEHICLE_TYPE(FarmDto.getVehicletype());
                sugmaigppstransHdrModels.setTRANS_MODE(FarmDto.getTransportmode());
                sugmaigppstransHdrModels.setTRAY_NOS(FarmDto.getTraynumber());
                sugmaigppstransHdrModels.setBOX_NOS(FarmDto.getBoxnumber());
                sugmaigppstransHdrModels.setPACK_MATERIAL(FarmDto.getPackmaterial());
                sugmaigppstransHdrModels.setSOURCE_APP("NEW");
                if (FarmDto.getPid() != null && !FarmDto.getPid().isBlank()) {
                    try {
                        sugmaigppstransHdrModels.setPLAN_DTL_ID(Long.parseLong(String.valueOf(FarmDto.getPid())));
                    } catch (Exception ignored) {}
                }

                applyBirdTransferHdrFlockAndType(FarmDto, sugmaigppstransHdrModels);
                enrichTransferInHdrFromOut(FarmDto, sugmaigppstransHdrModels);
                sugmaigppstransHdrModels.setPOST_TO_ERP("N");
                assignTxnHeaderId(sugmaigppstransHdrModels, FarmDto);

                //entityManager.persist(sugmaigppstransHdrModels);
                SugMaiGppsTransHdr sugmaigppstransHdrModels1 = sugMaiGppsTransHdrRepository.save(sugmaigppstransHdrModels);
                long txn_id = sugmaigppstransHdrModels1.getTXN_HEADER_ID();
                Set<Long> usedLineIds = new HashSet<>();
                int detailIndex = 0;

                for (SUGMAIGPPSTRANS_HDRDto.SugMaiGppsTrans_DtlDto FarmDto1 : FarmDto.getDetails()) {
                    SugMaiGppsTransDtl sugMaiGppsTransDtlModels = new SugMaiGppsTransDtl();
                    sugMaiGppsTransDtlModels.setDEVICE_ID(new BigDecimal("123456"));
                    sugMaiGppsTransDtlModels.setTXN_HEADER_ID(txn_id);
                    assignTxnLineId(sugMaiGppsTransDtlModels, FarmDto1, "IN", detailIndex, usedLineIds);
                    detailIndex++;
                    sugMaiGppsTransDtlModels.setFROM_FARM_ID(FarmDto1.getFrom_farm_id() != null ? FarmDto1.getFrom_farm_id() : FarmDto.getFrom_farm_id());
                    sugMaiGppsTransDtlModels.setTO_FARM_ID(FarmDto1.getTo_farm_id() != null ? FarmDto1.getTo_farm_id() : FarmDto.getTo_farm_id());

                    BigDecimal fromFarmId = FarmDto.getFrom_farm_id();
                    Object[] fromLocation = getFromInventoryLocation(FarmDto1.getFrom_batch_id(), fromFarmId);

                    if (FarmDto1.getFrom_inventory_location_id() != null && FarmDto1.getFrom_inventory_location_id().signum() > 0) {
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(FarmDto1.getFrom_inventory_location_id());
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(FarmDto1.getFrom_inventory_loc_desc());
                    } else if (fromLocation != null) {
                        if (fromLocation[0] instanceof Number) {
                            sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(BigDecimal.valueOf(((Number) fromLocation[0]).longValue()));
                        }
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(fromLocation[1] == null ? null : String.valueOf(fromLocation[1]));
                    } else {
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOCATION_ID(FarmDto1.getFrom_inventory_location_id());
                        sugMaiGppsTransDtlModels.setFROM_INVENTORY_LOC_DESC(FarmDto1.getFrom_inventory_loc_desc());
                    }

                    sugMaiGppsTransDtlModels.setFROM_BATCH_ID(normalizeBatchId(FarmDto1.getFrom_batch_id()));
                    sugMaiGppsTransDtlModels.setTO_BATCH_ID(normalizeBatchId(FarmDto1.getTo_batch_id()));
                    sugMaiGppsTransDtlModels.setTXN_TYPE("BIRD");

                    String birdType = FarmDto1.getBird_type() == null ? "F" : FarmDto1.getBird_type().trim();
                    sugMaiGppsTransDtlModels.setBIRD_TYPE(birdType.isEmpty() ? "F" : birdType.substring(0, 1).toUpperCase(Locale.ENGLISH));
                    sugMaiGppsTransDtlModels.setITEM_DESC(FarmDto1.getItem_desc() != null && !FarmDto1.getItem_desc().isBlank() ? FarmDto1.getItem_desc() : "NA");
                    
                    if (detailFlockNo(FarmDto1) != null && !isUnresolvedFlock(detailFlockNo(FarmDto1))) {
                        sugMaiGppsTransDtlModels.setFLOCK_NO(detailFlockNo(FarmDto1));
                    } else if (sugMaiGppsTransDtlModels.getFLOCK_NO() == null || isUnresolvedFlock(sugMaiGppsTransDtlModels.getFLOCK_NO())) {
                        sugMaiGppsTransDtlModels.setFLOCK_NO(sugmaigppstransHdrModels.getFLOCK_NO());
                    }

                    if (sugMaiGppsTransDtlModels.getTYPE() == null || sugMaiGppsTransDtlModels.getTYPE().isBlank()) {
                        sugMaiGppsTransDtlModels.setTYPE(clipTransHdrTypeColumn(sugmaigppstransHdrModels.getTYPE() != null && !sugmaigppstransHdrModels.getTYPE().isBlank() ? sugmaigppstransHdrModels.getTYPE() : (detailTransReason(FarmDto1) != null ? detailTransReason(FarmDto1) : sugmaigppstransHdrModels.getTRANS_REASON())));
                    }

                    sugMaiGppsTransDtlModels.setITEM_ID(FarmDto1.getItem_id());
                    String locType = FarmDto1.getLocation_TYPE() != null ? FarmDto1.getLocation_TYPE() : FarmDto.getLocation_TYPE();
                    if ("HATCHERY".equalsIgnoreCase(String.valueOf(locType).trim())) {
                        sugMaiGppsTransDtlModels.setTO_INVENTORY_LOCATION_ID(Long.valueOf(get_locator_inv_id(String.valueOf(sugMaiGppsTransDtlModels.getTO_FARM_ID()))));
                    } else if (FarmDto1.getTo_inventory_location_id() != null && FarmDto1.getTo_inventory_location_id() > 0) {
                        sugMaiGppsTransDtlModels.setTO_INVENTORY_LOCATION_ID(FarmDto1.getTo_inventory_location_id());
                    }

                    sugMaiGppsTransDtlModels.setUOM(FarmDto1.getUom());
                    sugMaiGppsTransDtlModels.setSTOCK_QTY(FarmDto1.getStock_qty());
                    sugMaiGppsTransDtlModels.setQTY(FarmDto1.getQty());
                    sugMaiGppsTransDtlModels.setDAYS(FarmDto1.getDays());
                    sugMaiGppsTransDtlModels.setRECEIVING_QTY(FarmDto1.getReceiving_qty());
                    sugMaiGppsTransDtlModels.setDIFF_QTY(FarmDto1.getDiff_qty());
                    sugMaiGppsTransDtlModels.setENTRY_CREATION_DATE(new Date());
                    sugMaiGppsTransDtlModels.setCREATED_DATE(new Date());
                    sugMaiGppsTransDtlModels.setPOSTED_FLAG(FarmDto1.getPostedflg() != null ? FarmDto1.getPostedflg() : FarmDto.getPostedflg());
                    if (sugMaiGppsTransDtlModels.getAGE() == null || sugMaiGppsTransDtlModels.getAGE().signum() == 0) {
                        sugMaiGppsTransDtlModels.setAGE(FarmDto1.getAge());
                    }
                    sugMaiGppsTransDtlModels.setPOST_TO_ERP(FarmDto1.getPost_to_ERP() != null ? FarmDto1.getPost_to_ERP() : FarmDto.getPost_to_ERP());

                    String lot = FarmDto1.getLotnumber();
                    sugMaiGppsTransDtlModels.setLOTNUMBER(lot == null || lot.isBlank() ? null : lot.trim());
                    if (FarmDto1.getLaydate() != null && !Objects.equals(FarmDto1.getLaydate(), "NA") && !FarmDto1.getLaydate().isBlank()) {
                        sugMaiGppsTransDtlModels.setLAY_DATE(getTxnDateString(FarmDto1.getLaydate(), fromdateFormat1));
                    }
                    if (!"HATCHERY".equalsIgnoreCase(String.valueOf(locType).trim())) {
                        sugMaiGppsTransDtlModels.setLOCATION_TYPE(locType);
                    }
                    sugMaiGppsTransDtlModels.setTXN_TIME(FarmDto1.getTXN_TIME() != null ? FarmDto1.getTXN_TIME() : FarmDto.getTxn_time());
                    String breed = FarmDto1.getBreedname();
                    if (breed != null && !breed.isBlank()) {
                        sugMaiGppsTransDtlModels.setBREEDNAME(breed.trim());
                    }
                    if (FarmDto1.getFromLine() != null && !FarmDto1.getFromLine().isBlank()) {
                        sugMaiGppsTransDtlModels.setFROM_LINE_NAME(FarmDto1.getFromLine());
                    }
                    if (FarmDto1.getToLine() != null && !FarmDto1.getToLine().isBlank()) {
                        sugMaiGppsTransDtlModels.setTO_LINE_NAME(FarmDto1.getToLine());
                    }
                    if (FarmDto1.getFromSide() != null && !FarmDto1.getFromSide().isBlank()) {
                        sugMaiGppsTransDtlModels.setFROM_SIDE_NAME(FarmDto1.getFromSide());
                    }
                    if (FarmDto1.getToSide() != null && !FarmDto1.getToSide().isBlank()) {
                        sugMaiGppsTransDtlModels.setTO_SIDE_NAME(FarmDto1.getToSide());
                    }
//                     sugMaiGppsTransDtlRepository.save(sugMaiGppsTransDtlModels);
                    saveTransDtlRecord(sugMaiGppsTransDtlModels);
                }
                //entityManager.flush();

//                try {
//                    self.runVehicleGateSideEffectsAfterTransSave(FarmDto, true);
//                } catch (Exception gateEx) {
//                    System.err.println("Gate side-effect failed for saveBirdTransIn: " + gateEx.getMessage());
//                    gateEx.printStackTrace();
//                }
                //applyEggLoadDateAfterTransferOut(FarmDto);
                updateVehicleGateInOutInStatusForTransIn(FarmDto);
            }
        } catch (Exception e) {
            String msg = rootCauseMessage(e);
            System.out.println("Error in saveBirdTransIn: " + msg);
            e.printStackTrace();
            throw new IllegalStateException("Bird transfer in save failed: " + msg, e);
        }
        return "200";
    }
}
