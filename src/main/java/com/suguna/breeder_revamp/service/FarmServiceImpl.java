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
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;
import org.hibernate.StaleObjectStateException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class FarmServiceImpl implements FarmService {
    String fromdateFormat  = "dd-MMM-yyyy HH:mm:ss";
    String fromdateFormat1 = "dd-MMM-yyyy";
    @Autowired
    EntityManager entityManager;

    @Autowired
    SugGppsObservationHeaderRepositories sugGppsObservationHeaderRepositories;

    @Autowired
    SugGppsObservationDetailsRepositories sugGppsObservationDetailsRepositories;

    @Autowired
    SugMaiGppsConsumptionsRepositories sugMaiGppsConsumptionsRepositories;

    @Autowired
    SugMaiGppsItemAllocationRepositories sugMaiGppsItemAllocationRepositories;

    @Autowired
    SugMaiGppsHousingShedRepositories sugMaiGppsHousingShedRepositories;

    @Autowired
    SugMaiGppsHousingLineRepositories sugMaiGppsHousingLineRepositories;

    @Autowired
    HousingLineStockService housingLineStockService;

    @Autowired
    FeedInventoryService feedInventoryService;

    @Autowired
    SugMaiGppsFarmLogRepositories sugMaiGppsFarmLogRepositories;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    SugMaiGppsItemConsumptionRepository sugMaiGppsItemConsumptionRepository;

    @Autowired
    SugMaiGppsEggWeightReadingRepositories sugMaiGppsEggWeightReadingRepositories;

    @Autowired
    SugCVBodyWeightRepository sugCVBodyWeightRepository;

    @Autowired
    SugCVBodyWeightDtlRepository sugCVBodyWeightDtlRepository;

    @Autowired
    EggWeightCaptureRepository eggWeightCaptureRepository;

    @Autowired
    SugMaiBreederDailyEntryRepository sugMaiBreederDailyEntryRepository;

    @Autowired
    SugMaiEggQualityCaptureRepository sugMaiEggQualityCaptureRepository;

    @Override
    public ArrayList<BranchUser> getBranchUsers(BranchRequest branchRequest) {
        ArrayList<BranchUser> branchUserArrayList = new ArrayList<BranchUser>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getmanager_branch_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getUserType());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser branchUser = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.class);
                branchUser.setUserDetails(getRegisteredBranchUsers(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType(), branchUser.getBranchName()));
                branchUser.setBranchUserDetails(getSupervisorNewDetails(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType()));
                branchUserArrayList.add(branchUser);
            }
        } catch (Exception e) {

        }
        return branchUserArrayList;
    }

    public ArrayList<BranchUser.SupervisorDetails> getSupervisorNewDetails(String branchid,String userType) {
        ArrayList<BranchUser.SupervisorDetails> supervisorDetailsArrayList = new ArrayList<BranchUser.SupervisorDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getsupervisornew_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchid);
            storedProcedureQuery.setParameter(2, userType);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);
            while (resultSet.next()) {
                BranchUser.SupervisorDetails supervisorDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.SupervisorDetails.class);

                supervisorDetailsArrayList.add(supervisorDetails);
            }
        } catch (Exception e) {

        }
        return supervisorDetailsArrayList;
    }


    @Override
    public ArrayList<BranchUser.SupervisorDetails> getSupervisorDetails(BranchRequest branchRequest) {
        ArrayList<BranchUser.SupervisorDetails> supervisorDetailsArrayList = new ArrayList<BranchUser.SupervisorDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getsupervisor_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getUserType());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);
            while (resultSet.next()) {
                BranchUser.SupervisorDetails supervisorDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.SupervisorDetails.class);
                supervisorDetails.setShedNo(getShedname_sup(supervisorDetails.getEmpNo()));
                supervisorDetailsArrayList.add(supervisorDetails);
            }
        } catch (Exception e) {

        }
        return supervisorDetailsArrayList;
    }

    private ArrayList<String> getShedname_sup(String empNo) {
        ArrayList<String> shedDetailsArrayList = new ArrayList<String>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getShedname_sup");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, empNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                String value = resultSet.getString("LINE_NAME");
                shedDetailsArrayList.add(value);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.ShedDetails> getShedDetails(String branchID,String userType,String userCode) {
        ArrayList<BranchUser.ShedDetails> shedDetailsArrayList = new ArrayList<BranchUser.ShedDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshed_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ResultSet.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, userType);
            storedProcedureQuery.setParameter(3, userCode);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

            while (resultSet.next()) {
                BranchUser.ShedDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedDetails.class);
                String Standard=getFeedStandard(branchID, String.valueOf(shedDetails.getAge()));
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
                try {
                    BranchUser.DailyEntryCompletedDetails standardDetailsArrayList = new BranchUser.DailyEntryCompletedDetails();
                    standardDetailsArrayList=getDailyShedEntryDetails(branchID,shedDetails.getBatchId(),shedDetails.getFlockID(),shedDetails.getShedNo());
                    shedDetails.setEggProductionAge(standardDetailsArrayList.getEgg_PRODUCTION_AGE());
                    shedDetails.setEntryDate(standardDetailsArrayList.getEntry_DATE());
                    shedDetails.setEntryAllowed(standardDetailsArrayList.getEntry_allowed());
                    //String bodyweightdeviation=getbodyweightdeviation(branchID, String.valueOf(shedDetails.getAge()));
                   // shedDetails.setBodyWeightDeviation(bodyweightdeviation);
                } catch (Exception e) {
                    // throw new RuntimeException(e);
                }
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.ShedLineDetails> getShedLineDetails(String branchID, String shedNo) {
        ArrayList<BranchUser.ShedLineDetails> shedLineDetailsArrayList = new ArrayList<BranchUser.ShedLineDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshedline_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.ShedLineDetails shedLineDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedLineDetails.class);

                shedLineDetailsArrayList.add(shedLineDetails);
            }
        } catch (Exception e) {

        }
        return shedLineDetailsArrayList;
    }


    public ArrayList<BranchUser.RegisteredBranchUser> getRegisteredBranchUsers(String branchId, String userType, String branchCode) {
        ArrayList<BranchUser.RegisteredBranchUser> branchUserArrayList = new ArrayList<BranchUser.RegisteredBranchUser>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getbranch_user_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchId);
            storedProcedureQuery.setParameter(2, userType);
            storedProcedureQuery.setParameter(3, branchCode);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);
            while (resultSet.next()) {
                BranchUser.RegisteredBranchUser branchUser = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.RegisteredBranchUser.class);
                branchUserArrayList.add(branchUser);
            }
        } catch (Exception e) {

        }
        return branchUserArrayList;
    }

    @Override
    public ArrayList<BranchUser.DailyFlockEntryDetails> getDailyEntrySchedule(BranchRequest branchRequest) {
        ArrayList<BranchUser.DailyFlockEntryDetails> shedDetailsArrayList = new ArrayList<BranchUser.DailyFlockEntryDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshed_dailyentrydtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getBatchID());
            storedProcedureQuery.setParameter(3, branchRequest.getShedNo());
            storedProcedureQuery.setParameter(4, branchRequest.getEntryDate());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.DailyFlockEntryDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.DailyFlockEntryDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
            appendExtraDailyScheduleActivities(shedDetailsArrayList, branchRequest);
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    private void appendExtraDailyScheduleActivities(ArrayList<BranchUser.DailyFlockEntryDetails> schedule,
                                                    BranchRequest branchRequest) {
        if (schedule == null || branchRequest == null) {
            return;
        }
        if (schedule.stream().noneMatch(item -> "8".equals(item.getActivityId()))) {
            schedule.add(buildExtraDailyScheduleActivity(
                    "SANITIZATION",
                    "8",
                    getConsumptionEntryStatus(branchRequest.getShedNo(), branchRequest.getBatchID(),
                            branchRequest.getEntryDate(), "WATER_SANITIZER")));
        }
        if (schedule.stream().noneMatch(item -> "0".equals(item.getActivityId()))) {
            schedule.add(buildExtraDailyScheduleActivity(
                    "OTHERS",
                    "0",
                    getConsumptionEntryStatus(branchRequest.getShedNo(), branchRequest.getBatchID(),
                            branchRequest.getEntryDate(), "OTHERS")));
        }
    }

    private BranchUser.DailyFlockEntryDetails buildExtraDailyScheduleActivity(String activityName,
                                                                                String activityId,
                                                                                String completedStatus) {
        BranchUser.DailyFlockEntryDetails details = new BranchUser.DailyFlockEntryDetails();
        details.setActivityName(activityName);
        details.setPeriodType("");
        details.setActivityId(activityId);
        details.setCompletedStatus(completedStatus);
        return details;
    }

    private String getConsumptionEntryStatus(String shedNo, String batchId, String entryDate, String txnType) {
        if (shedNo == null || batchId == null || entryDate == null || txnType == null) {
            return "N";
        }
        try {
            Date txnDate = getTxnDateString(entryDate, fromdateFormat1);
            Number count = (Number) entityManager.createNativeQuery(
                            "SELECT COUNT(1) FROM SUG.SUG_MAI_GPPS_CONSUMPTIONS a " +
                                    "WHERE a.SHED_CODE = :shedNo " +
                                    "AND a.BATCH_ID = :batchId " +
                                    "AND UPPER(TRIM(NVL(a.TXN_TYPE, ' '))) = UPPER(TRIM(:txnType)) " +
                                    "AND TRUNC(NVL(a.TXN_DATE, a.CREATION_DATE)) = TRUNC(:entryDate)")
                    .setParameter("shedNo", shedNo)
                    .setParameter("batchId", Long.valueOf(batchId))
                    .setParameter("txnType", txnType)
                    .setParameter("entryDate", txnDate)
                    .getSingleResult();
            return count.longValue() > 0 ? "Y" : "N";
        } catch (Exception e) {
            return "N";
        }
    }

    @Override
    public ArrayList<BranchUser.ObservationCategory> getObservationCategory(BranchRequest branchRequest) {
        ArrayList<BranchUser.ObservationCategory> shedDetailsArrayList = new ArrayList<BranchUser.ObservationCategory>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getobservationslist");

            storedProcedureQuery.registerStoredProcedureParameter(1, ArrayList.class, ParameterMode.REF_CURSOR);

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(1);

            while (resultSet.next()) {
                BranchUser.ObservationCategory shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ObservationCategory.class);
                shedDetails.setQuestion(getObservationCategoryDetails(shedDetails.getCategoryId(),branchRequest));
                shedDetailsArrayList.add(shedDetails);
            }
            applySavedObservationFlags(shedDetailsArrayList, branchRequest);
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    private void applySavedObservationFlags(ArrayList<BranchUser.ObservationCategory> categories, BranchRequest branchRequest) {
        Map<String, String> savedFlags = loadSavedObservationFlags(branchRequest);
        if (savedFlags.isEmpty()) {
            return;
        }
        for (BranchUser.ObservationCategory category : categories) {
            if (category.getQuestion() == null) {
                continue;
            }
            for (BranchUser.ObservationCategoryDetails question : category.getQuestion()) {
                String observationId = question.getCategoryId();
                if (observationId == null) {
                    continue;
                }
                String flag = savedFlags.get(observationId);
                if (flag != null && !flag.isEmpty()) {
                    question.setCategoryFlag(flag);
                }
            }
        }
    }

    private Map<String, String> loadSavedObservationFlags(BranchRequest branchRequest) {
        Map<String, String> flags = new HashMap<>();
        Long transId = findObservationHeaderTransId(branchRequest);
        if (transId == null) {
            return flags;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select a.OBSERVATION_ID, a.OBSERVATION_FLAG " +
                                    "from SUG_GPPS_OBSERVATION_DETAILS a where a.TRANS_ID = :transId")
                    .setParameter("transId", transId)
                    .getResultList();
            for (Object[] row : rows) {
                if (row[0] == null) {
                    continue;
                }
                String observationId = String.valueOf(row[0]);
                String flag = row[1] == null ? "-" : String.valueOf(row[1]);
                flags.put(observationId, flag);
            }
        } catch (Exception e) {
            return flags;
        }
        return flags;
    }

    private Long findObservationHeaderTransId(BranchRequest branchRequest) {
        Date txnDate = getTxnDateString(branchRequest.getEntryDate(), fromdateFormat1);
        if (txnDate == null) {
            return null;
        }
        try {
            Object result = entityManager.createNativeQuery(
                            "select h.TRANS_ID from SUG_GPPS_OBSERVATION_HEADER h " +
                                    "where h.SHED_NO = :shedNo and h.BATCH_ID = :batchId " +
                                    "and trunc(h.TRANS_DATE) = trunc(:txnDate) " +
                                    "order by h.TRANS_ID desc fetch first 1 rows only")
                    .setParameter("shedNo", branchRequest.getShedNo())
                    .setParameter("batchId", branchRequest.getBatchID())
                    .setParameter("txnDate", txnDate)
                    .getSingleResult();
            if (result instanceof BigDecimal bigDecimal) {
                return bigDecimal.longValue();
            }
            if (result instanceof Number number) {
                return number.longValue();
            }
            return Long.valueOf(String.valueOf(result));
        } catch (Exception e) {
            return null;
        }
    }

    private boolean resolveObservationYesFlag(BigDecimal observationId, Object rawData) {
        if (rawData == null) {
            return false;
        }
        String observationIdValue = String.valueOf(observationId);
        if (rawData instanceof List<?> list) {
            if (list.isEmpty()) {
                return false;
            }
            Object first = list.get(0);
            if (first instanceof String) {
                return list.stream().anyMatch(item -> observationIdValue.equals(String.valueOf(item)));
            }
            for (Object item : list) {
                if (!(item instanceof Map<?, ?> map)) {
                    continue;
                }
                Object idValue = map.get("observationId");
                if (idValue == null || !observationIdValue.equals(String.valueOf(idValue))) {
                    continue;
                }
                Object flagValue = map.get("observationFlag");
                if (flagValue == null) {
                    return false;
                }
                return "true".equalsIgnoreCase(String.valueOf(flagValue));
            }
        }
        return false;
    }

    private boolean hasObservationPayload(Object rawData) {
        if (rawData instanceof List<?> list) {
            return !list.isEmpty();
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveObservationDetails(BranchRequest branchRequest) {
        try {
            Object rawData = branchRequest.getData();
            if (!hasObservationPayload(rawData)) {
                return "200";
            }
            List<SugGppsObservationDTO> observationDTOS = getObservations();
            List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
            if (!batchDTOS.isEmpty()) {
                Long transid;
                SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
                Long existingTransId = findObservationHeaderTransId(branchRequest);
                if (existingTransId != null) {
                    transid = existingTransId;
                    entityManager.createNativeQuery("delete from SUG_GPPS_OBSERVATION_DETAILS where TRANS_ID = :transId")
                            .setParameter("transId", transid)
                            .executeUpdate();
                } else {
                    SugGppsObservationHeader sugGppsObservationHeader = new SugGppsObservationHeader();
                    sugGppsObservationHeader.setLEDGER_ID((gppsObservationBatchDTO.getLEDGER_ID()));
                    sugGppsObservationHeader.setTRANS_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    sugGppsObservationHeader.setEMP_CODE(branchRequest.getUserCode());
                    sugGppsObservationHeader.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
                    sugGppsObservationHeader.setBRANCH_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    sugGppsObservationHeader.setFLOCK_NO(gppsObservationBatchDTO.getFLOCK_NO());
                    sugGppsObservationHeader.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    sugGppsObservationHeader.setBATCH_NO(Long.valueOf(gppsObservationBatchDTO.getBATCH_NO()));
                    sugGppsObservationHeader.setLOCATION_CODE(gppsObservationBatchDTO.getLOCATION_CODE());
                    sugGppsObservationHeader.setCREATION_DATE(new Date());
                    sugGppsObservationHeader.setSHED_NO(branchRequest.getShedNo());
                    SugGppsObservationHeader savedHeader = sugGppsObservationHeaderRepositories.save(sugGppsObservationHeader);
                    transid = savedHeader.getTRANS_ID();
                }
                for (SugGppsObservationDTO sugGppsObservationDTO : observationDTOS) {
                    String value = resolveObservationYesFlag(sugGppsObservationDTO.getObservationId(), rawData) ? "true" : "false";
                    SugGppsObservationDetails sugGppsObservationDetails = new SugGppsObservationDetails();
                    sugGppsObservationDetails.setTRANS_ID(transid);
                    sugGppsObservationDetails.setCATEGORY_ID(sugGppsObservationDTO.getCategoryId());
                    sugGppsObservationDetails.setOBSERVATION_ID(sugGppsObservationDTO.getObservationId());
                    sugGppsObservationDetails.setCREATION_DATE(new Date());
                    sugGppsObservationDetails.setOBSERVATION_FLAG(value);
                    sugGppsObservationDetailsRepositories.save(sugGppsObservationDetails);
                }
            }
            return "200";
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public ArrayList<BranchUser.ShedWiseFeedBirdsDetails> getshedwise_feeddtls(BranchRequest branchRequest) {
        ArrayList<BranchUser.ShedWiseFeedBirdsDetails> shedBirsDetailsArrayList = new ArrayList<BranchUser.ShedWiseFeedBirdsDetails>();
        ArrayList<BranchUser.ShedWiseFeedDetails> shedDetailsArrayList = new ArrayList<BranchUser.ShedWiseFeedDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshedwise_feeddtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getShedNo());
            storedProcedureQuery.setParameter(3, branchRequest.getFlockID());
            storedProcedureQuery.setParameter(4, branchRequest.getEntryDate());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.ShedWiseFeedDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedWiseFeedDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
            Map<String, ArrayList<BranchUser.ShedWiseFeedMadeDetails>> feedMadeDetailsByBirdType =
                    getShedWiseFeedMadeDetailsGrouped(branchRequest);
            // Use a Set to collect unique bird types
            Set<String> uniqueBirdTypes = new LinkedHashSet<>();
            for (BranchUser.ShedWiseFeedDetails b : shedDetailsArrayList) {
                uniqueBirdTypes.add(b.getBirdType());
            }

            // Convert back to list if needed
            List<String> uniqueBirdList = new ArrayList<>(uniqueBirdTypes);
            for (String birdType : uniqueBirdList) {
                BranchUser.ShedWiseFeedBirdsDetails shedWiseFeedBirdsDetails = new BranchUser.ShedWiseFeedBirdsDetails();
                shedWiseFeedBirdsDetails.setBirdType(birdType);
                ArrayList<BranchUser.ShedWiseFeedDetails> shedDetailsArray = new ArrayList<BranchUser.ShedWiseFeedDetails>();
                for (BranchUser.ShedWiseFeedDetails b : shedDetailsArrayList) {

                    if (b.getBirdType().equalsIgnoreCase(birdType)) {
                        shedDetailsArray.add(b);

                    }
                }
                shedWiseFeedBirdsDetails.setFeedDetails(shedDetailsArray);
                shedWiseFeedBirdsDetails.setFeedEntryMadeDetails(
                        feedMadeDetailsByBirdType.getOrDefault(
                                shedWiseFeedBirdsDetails.getBirdType(),
                                new ArrayList<>()));
                shedBirsDetailsArrayList.add(shedWiseFeedBirdsDetails);

            }

        } catch (Exception e) {

        }
        return shedBirsDetailsArrayList;
    }

    /**
     * One query for all bird types (avoids N stored-procedure calls per feed details download).
     */
    private Map<String, ArrayList<BranchUser.ShedWiseFeedMadeDetails>> getShedWiseFeedMadeDetailsGrouped(
            BranchRequest branchRequest) {
        Map<String, ArrayList<BranchUser.ShedWiseFeedMadeDetails>> grouped = new LinkedHashMap<>();
        grouped.put("Female", new ArrayList<>());
        grouped.put("Male", new ArrayList<>());
        if (branchRequest.getEntryDate() == null
                || branchRequest.getShedNo() == null
                || branchRequest.getBatchID() == null) {
            return grouped;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select a.txn_type, a.sex, a.grade, a.qty, " +
                                    "to_char(a.txn_date, 'dd-Mon-yyyy'), nvl(a.bird_type, 'NORMAL') " +
                                    "  from sug.sug_mai_gpps_consumptions a " +
                                    " where a.txn_type = 'FEED' " +
                                    "   and trunc(a.txn_date) = trunc(to_date(?1, 'DD-MON-YYYY', 'NLS_DATE_LANGUAGE=AMERICAN')) " +
                                    "   and a.shed_code = ?2 " +
                                    "   and a.batch_id = ?3")
                    .setParameter(1, branchRequest.getEntryDate())
                    .setParameter(2, branchRequest.getShedNo())
                    .setParameter(3, branchRequest.getBatchID())
                    .getResultList();
            if (rows == null) {
                return grouped;
            }
            for (Object[] row : rows) {
                BranchUser.ShedWiseFeedMadeDetails made = new BranchUser.ShedWiseFeedMadeDetails();
                made.setTxnType(row[0] == null ? null : String.valueOf(row[0]));
                made.setSex(row[1] == null ? null : String.valueOf(row[1]));
                made.setGrade(row[2] == null ? null : String.valueOf(row[2]));
                made.setQty(row[3] == null ? null : String.valueOf(row[3]));
                made.setTxnDate(row[4] == null ? null : String.valueOf(row[4]));
                made.setBirdType(row[5] == null ? "NORMAL" : String.valueOf(row[5]));
                String birdTypeKey = normalizeFeedBirdType(made.getSex());
                grouped.computeIfAbsent(birdTypeKey, key -> new ArrayList<>()).add(made);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return grouped;
    }

    private String normalizeFeedBirdType(String sex) {
        if (sex == null) {
            return "Male";
        }
        String normalized = sex.trim().toUpperCase(Locale.ENGLISH);
        if (normalized.startsWith("F")) {
            return "Female";
        }
        return "Male";
    }

    private ArrayList<BranchUser.ShedWiseFeedMadeDetails> getShedWiseFeedMadeDetails(BranchRequest branchRequest, String birdType) {
        ArrayList<BranchUser.ShedWiseFeedMadeDetails> shedDetailsArrayList = new ArrayList<BranchUser.ShedWiseFeedMadeDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getfeeddailymadedtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getEntryDate());
            storedProcedureQuery.setParameter(2, branchRequest.getBatchID());
            storedProcedureQuery.setParameter(3, branchRequest.getShedNo());
            storedProcedureQuery.setParameter(4, birdType);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.ShedWiseFeedMadeDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedWiseFeedMadeDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    public ArrayList<BranchUser.ShedWiseBirdsDetails> getWeekBirdsDetails(GetWeakBirdRequest getWeakBirdRequest) {
        ArrayList<BranchUser.ShedWiseBirdsDetails> shedDetailsArrayList = new ArrayList<BranchUser.ShedWiseBirdsDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getWeakBirdDetails");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, getWeakBirdRequest.getBranchID());
            storedProcedureQuery.setParameter(2, getWeakBirdRequest.getShedNo());
            storedProcedureQuery.setParameter(3, getWeakBirdRequest.getFlockNo());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

            while (resultSet.next()) {
                BranchUser.ShedWiseBirdsDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedWiseBirdsDetails.class);
                shedDetailsArrayList.add(shedDetails);
            }
            applyRecoveryDeductionsToWeakStock(
                    shedDetailsArrayList,
                    getWeakBirdRequest.getFlockNo(),
                    getWeakBirdRequest.getShedNo()
            );
            removeZeroQuantityBirdStock(shedDetailsArrayList);
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    private void removeZeroQuantityBirdStock(ArrayList<BranchUser.ShedWiseBirdsDetails> stock) {
        if (stock == null || stock.isEmpty()) {
            return;
        }
        stock.removeIf(item -> item == null || parseQty(item.getBirdsNo()) <= 0);
    }

    /**
     * getWeakBirdDetails SP may not subtract RECOVERY until DB package is updated;
     * align weak-pool qty with consumptions (weak in - mortality - recovery out).
     */
    private void applyRecoveryDeductionsToWeakStock(ArrayList<BranchUser.ShedWiseBirdsDetails> weakStock,
                                                    String flockNo, String shedNo) {
        if (weakStock == null || weakStock.isEmpty() || flockNo == null || shedNo == null) {
            return;
        }
        try {
            Query query = entityManager.createNativeQuery(
                    "SELECT CASE " +
                            "WHEN UPPER(SUBSTR(NVL(c.SEX, 'X'), 1, 1)) = 'F' THEN 'Female' " +
                            "WHEN UPPER(SUBSTR(NVL(c.SEX, 'X'), 1, 1)) = 'M' THEN 'Male' " +
                            "ELSE c.SEX END AS bird_type, " +
                            "c.REASON AS reason_id, NVL(SUM(c.QTY), 0) AS qty " +
                            "FROM SUG.SUG_MAI_GPPS_CONSUMPTIONS c " +
                            "WHERE c.TXN_TYPE = 'RECOVERY' " +
                            "AND c.FLOCK_ID = :flock AND c.SHED_CODE = :shed " +
                            "AND NVL(c.STATUS, 'N') <> 'X' AND NVL(c.QTY, 0) > 0 " +
                            "GROUP BY c.SEX, c.REASON");
            query.setParameter("flock", flockNo);
            query.setParameter("shed", shedNo);
            @SuppressWarnings("unchecked")
            List<Object[]> rows = query.getResultList();
            for (Object[] row : rows) {
                String birdType = row[0] == null ? "" : row[0].toString();
                String reasonId = row[1] == null ? "" : row[1].toString();
                long recovered = row[2] instanceof Number
                        ? ((Number) row[2]).longValue()
                        : Long.parseLong(row[2].toString());
                if (recovered <= 0) {
                    continue;
                }
                for (BranchUser.ShedWiseBirdsDetails item : weakStock) {
                    if (item == null || item.getBirdCategory() == null
                            || !"WEAK".equalsIgnoreCase(item.getBirdCategory().trim())) {
                        continue;
                    }
                    if (!reasonId.equalsIgnoreCase(nvl(item.getReasonId()))) {
                        continue;
                    }
                    if (!sameBirdType(birdType, item.getBirdType())) {
                        continue;
                    }
                    long current = parseQty(item.getBirdsNo());
                    long adjusted = Math.max(current - recovered, 0L);
                    item.setBirdsNo(String.valueOf(adjusted));
                }
            }
        } catch (Exception ignored) {
            // keep SP result if adjustment query fails
        }
    }

    private boolean sameBirdType(String left, String right) {
        String a = normalizeBirdType(left);
        String b = normalizeBirdType(right);
        return a.equals(b);
    }

    private String normalizeBirdType(String value) {
        if (value == null) {
            return "";
        }
        String v = value.trim().toUpperCase();
        if (v.startsWith("F")) {
            return "FEMALE";
        }
        if (v.startsWith("M")) {
            return "MALE";
        }
        return v;
    }

    private String nvl(String value) {
        return value == null ? "" : value.trim();
    }

    private long parseQty(String qty) {
        if (qty == null || qty.trim().isEmpty()) {
            return 0L;
        }
        return (long) Double.parseDouble(qty.trim());
    }

    private double parseOptionalDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0d;
        }
        return Double.parseDouble(value.trim());
    }

    @Override
    public ArrayList<BranchUser.ShedWiseBirdsDetails> getshedwise_birdsdtls(BranchRequest branchRequest) {
        ArrayList<BranchUser.ShedWiseBirdsDetails> shedDetailsArrayList = new ArrayList<BranchUser.ShedWiseBirdsDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshedwise_birdsdtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getShedNo());
            storedProcedureQuery.setParameter(3, branchRequest.getFlockID());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

            while (resultSet.next()) {
                BranchUser.ShedWiseBirdsDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedWiseBirdsDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
            applyRecoveryDeductionsToWeakStock(
                    shedDetailsArrayList,
                    branchRequest.getFlockID(),
                    branchRequest.getShedNo()
            );
            removeZeroQuantityBirdStock(shedDetailsArrayList);
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public BranchUser.EggDetails getegg_collectiondtls(BranchRequest branchRequest) {
        ArrayList<BranchUser.EggDetails> eggDetails = new ArrayList<BranchUser.EggDetails>();
        ArrayList<BranchUser.EggItemDetails> eggItemDetailsArrayList = new ArrayList<BranchUser.EggItemDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.geteggitemdtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getShedNo());
            storedProcedureQuery.setParameter(3, branchRequest.getFlockID());
            storedProcedureQuery.setParameter(4, branchRequest.getEntryDate());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.EggItemDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.EggItemDetails.class);

                eggItemDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        BranchUser.EggDetails details = new BranchUser.EggDetails();
        details.setEggItemDetails(eggItemDetailsArrayList);
        details.setEggCollectedDetails(getegg_collecteddtls(branchRequest));

        return details;
    }

    public ArrayList<BranchUser.EggCollectionDetails> getegg_collecteddtls(BranchRequest branchRequest) {

        ArrayList<BranchUser.EggCollectionDetails> eggItemDetailsArrayList = new ArrayList<BranchUser.EggCollectionDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.geteggcollecteddtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getShedNo());
            storedProcedureQuery.setParameter(3, branchRequest.getFlockID());
            storedProcedureQuery.setParameter(4, branchRequest.getEntryDate());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.EggCollectionDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.EggCollectionDetails.class);

                eggItemDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }

        return eggItemDetailsArrayList;
    }

    @Override
    public String saveFeedDetails(BranchRequest branchRequest, List<MultipartFile> imageFile) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        List<BranchRequest.SugFeedDetails> data1 = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugFeedDetails details =
                        mapper.convertValue(item, BranchRequest.SugFeedDetails.class);
                data1.add(details);
            }
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        validateFeedAgainstOnHandStock(branchRequest, data1);
        if (!data1.isEmpty()) {
            List<SugMaiGppsConsumptions> consumptions = new ArrayList<>(data1.size());
            for (BranchRequest.SugFeedDetails sugFeedDetails : data1) {
                SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                maiGppsConsumptions.setGRADE(sugFeedDetails.getGrade());
                maiGppsConsumptions.setAGE(sugFeedDetails.getAge());
                maiGppsConsumptions.setQTY(new BigDecimal(sugFeedDetails.getTotalActualFeed()));
                maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                maiGppsConsumptions.setSEX(sugFeedDetails.getBirdType());
                maiGppsConsumptions.setCREATION_DATE(new Date());
                maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                maiGppsConsumptions.setBIRD_TYPE(sugFeedDetails.getBirdCategory());
                maiGppsConsumptions.setTXN_TYPE("FEED");
                maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                maiGppsConsumptions.setITEM_ID(sugFeedDetails.getItemId());
                consumptions.add(maiGppsConsumptions);
            }
            sugMaiGppsConsumptionsRepositories.saveAll(consumptions);
            feedInventoryService.evictBranchCache(branchRequest.getBranchID());
        }
        try {String mortalityImage = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                for (MultipartFile data : imageFile) {
                    mortalityImage = fileStorageService.saveImage(data, gppsObservationBatchDTO.getBRANCH_CODE(), Long.valueOf(branchRequest.getBatchID()), FileStorageCategory.FEED);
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

    /**
     * Feed is stored in grams and issued from secondary on-hand stock as KG (grams / 1000).
     * Lines that share an item are added together before the stock check.
     */
    private void validateFeedAgainstOnHandStock(BranchRequest branchRequest, List<BranchRequest.SugFeedDetails> feedDetails) {
        if (feedDetails == null || feedDetails.isEmpty()) {
            return;
        }
        List<FeedStockItem> stockItems = getFeedStockItems(branchRequest.getBranchID());
        Map<Long, BigDecimal> requestedGramsByItem = new LinkedHashMap<>();
        Map<Long, String> labelByItem = new LinkedHashMap<>();

        for (BranchRequest.SugFeedDetails detail : feedDetails) {
            if (detail.getTotalActualFeed() == null || detail.getTotalActualFeed().trim().isEmpty()) {
                continue;
            }
            BigDecimal actualFeed = parseTotalActualFeedGrams(detail.getTotalActualFeed());
            if (actualFeed.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            String grade = detail.getGrade();
            if (grade != null && "0".equals(grade.trim())
                    && detail.getBirdCategory() != null
                    && "WEAK".equalsIgnoreCase(detail.getBirdCategory().trim())) {
                continue;
            }
            Long itemId = resolveFeedItemId(detail, stockItems);
            if (itemId == null) {
                String label = detail.getGrade() != null && !detail.getGrade().trim().isEmpty()
                        ? detail.getGrade()
                        : "selected feed";
                throw new IllegalArgumentException("On-hand stock is not available for " + label);
            }
            if (detail.getItemId() == null || detail.getItemId() <= 0) {
                detail.setItemId(itemId);
            }
            requestedGramsByItem.merge(itemId, actualFeed, BigDecimal::add);
            labelByItem.putIfAbsent(itemId, feedStockLabel(detail, itemId));
        }

        for (Map.Entry<Long, BigDecimal> entry : requestedGramsByItem.entrySet()) {
            BigDecimal onHandKg = onHandSecondaryQty(entry.getKey(), stockItems, branchRequest.getBranchID());
            BigDecimal onHandGrams = onHandKg.multiply(new BigDecimal("1000"));
            if (entry.getValue().compareTo(onHandGrams) > 0) {
                throw new IllegalArgumentException(
                        "Total actual feed cannot exceed on-hand stock quantity for " + labelByItem.get(entry.getKey())
                                + ". Requested " + toKg(entry.getValue()) + " KG, on-hand " + strip(onHandKg) + " KG");
            }
        }
    }

    private Long resolveFeedItemId(BranchRequest.SugFeedDetails detail, List<FeedStockItem> stockItems) {
        if (stockItems == null || stockItems.isEmpty()) {
            return null;
        }
        if (detail.getItemId() != null && detail.getItemId() > 0) {
            for (FeedStockItem item : stockItems) {
                if (detail.getItemId().equals(item.inventoryItemId)) {
                    return item.inventoryItemId;
                }
            }
            return detail.getItemId();
        }
        FeedStockItem matched = findBestFeedStockForGrade(detail.getGrade(), stockItems);
        if (matched != null) {
            return matched.inventoryItemId;
        }
        return stockItems.get(0).inventoryItemId;
    }

    private BigDecimal parseTotalActualFeedGrams(String totalActualFeed) {
        if (totalActualFeed == null || totalActualFeed.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(totalActualFeed.trim());
    }

    /**
     * Resolves feed grade to inventory item. Prefers exact category/code matches;
     * avoids loose suffix rules (e.g. grade "3" matching item code "13").
     */
    private FeedStockItem findBestFeedStockForGrade(String grade, List<FeedStockItem> stockItems) {
        if (grade == null || grade.trim().isEmpty() || stockItems == null || stockItems.isEmpty()) {
            return null;
        }
        FeedStockItem best = null;
        int bestScore = 0;
        for (FeedStockItem item : stockItems) {
            int score = gradeMatchScore(grade, item);
            if (score > bestScore) {
                bestScore = score;
                best = item;
            }
        }
        if (bestScore >= 70) {
            return best;
        }
        if (stockItems.size() == 1) {
            return stockItems.get(0);
        }
        return null;
    }

    private int gradeMatchScore(String grade, FeedStockItem item) {
        if (grade == null || item == null) {
            return 0;
        }
        String normalizedGrade = grade.trim();
        if (normalizedGrade.isEmpty()) {
            return 0;
        }
        String gradeUpper = normalizedGrade.toUpperCase(Locale.ENGLISH);
        if (item.inventoryItemId != null) {
            try {
                if (Long.parseLong(normalizedGrade) == item.inventoryItemId) {
                    return 100;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        if (equalsIgnoreCaseTrim(normalizedGrade, item.itemCategory)) {
            return 100;
        }
        if (equalsIgnoreCaseTrim(normalizedGrade, item.itemGroup)) {
            return 95;
        }
        if (equalsIgnoreCaseTrim(normalizedGrade, item.itemCode)) {
            return 90;
        }
        if (item.inventoryDesc != null) {
            String desc = item.inventoryDesc.trim().toUpperCase(Locale.ENGLISH);
            if (desc.equals(gradeUpper)) {
                return 90;
            }
            if (desc.contains("GRADE " + gradeUpper) || desc.contains("GRADE-" + gradeUpper)) {
                return 85;
            }
        }

        if (item.itemCode != null) {
            String code = item.itemCode.trim().toUpperCase(Locale.ENGLISH);
            if (code.equals("G" + gradeUpper) || code.equals("GR" + gradeUpper) || code.equals("GRADE" + gradeUpper)) {
                return 80;
            }
        }
        return 0;
    }

    private boolean gradeMatchesFeedItem(String grade, FeedStockItem item) {
        return gradeMatchScore(grade, item) >= 70;
    }

    private boolean equalsIgnoreCaseTrim(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        return left.trim().equalsIgnoreCase(right.trim());
    }

    private String feedStockLabel(BranchRequest.SugFeedDetails detail, Long itemId) {
        if (detail.getGrade() != null && !detail.getGrade().trim().isEmpty()) {
            return detail.getGrade();
        }
        return String.valueOf(itemId);
    }

    private BigDecimal onHandSecondaryQty(Long itemId, List<FeedStockItem> stockItems, String branchId) {
        BigDecimal total = BigDecimal.ZERO;
        boolean found = false;
        if (stockItems != null && itemId != null) {
            for (FeedStockItem item : stockItems) {
                if (itemId.equals(item.inventoryItemId) && item.stockQty != null) {
                    total = total.add(BigDecimal.valueOf(item.stockQty.doubleValue()));
                    found = true;
                }
            }
        }
        if (found) {
            return total;
        }
        Float qty = getOnHandSecondaryStockQty(itemId, branchId);
        return qty == null ? BigDecimal.ZERO : BigDecimal.valueOf(qty.doubleValue());
    }

    private String toKg(BigDecimal grams) {
        return strip(grams.divide(new BigDecimal("1000"), 3, java.math.RoundingMode.HALF_UP));
    }

    private String strip(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveMortalityDetails(BranchRequest branchRequest, List<MultipartFile> imageFile) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        List<BranchRequest.SugMortalityDetails> data = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugMortalityDetails details =
                        mapper.convertValue(item, BranchRequest.SugMortalityDetails.class);
                data.add(details);
            }
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!data.isEmpty()) {
            for (BranchRequest.SugMortalityDetails sugMortalityDetails : data) {
                SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                maiGppsConsumptions.setLINE_NO(sugMortalityDetails.getLineNo());
                maiGppsConsumptions.setQTY(new BigDecimal(sugMortalityDetails.getTotalBirds()));
                maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                maiGppsConsumptions.setSEX(sugMortalityDetails.getBirdType());
                maiGppsConsumptions.setAGE(sugMortalityDetails.getAge());
                maiGppsConsumptions.setCREATION_DATE(new Date());
                maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                maiGppsConsumptions.setSIDE_NO(sugMortalityDetails.getSideNo());
                maiGppsConsumptions.setBIRD_TYPE(sugMortalityDetails.getBirdCategory());
                maiGppsConsumptions.setREASON(sugMortalityDetails.getReasonId());
                maiGppsConsumptions.setTXN_TYPE("MORTALITY");
                maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                long mortalityQty = housingLineStockService.parseQty(sugMortalityDetails.getTotalBirds());
                String category = sugMortalityDetails.getBirdCategory() == null ? "NORMAL" : sugMortalityDetails.getBirdCategory();
                boolean weakBird = category.equalsIgnoreCase("WEAK") || category.equalsIgnoreCase("WEEK");
                if (weakBird) {
                    housingLineStockService.recordWeakMortality(
                            gppsObservationBatchDTO.getFLOCK_NO(),
                            gppsObservationBatchDTO.getBRANCH_CODE(),
                            branchRequest.getShedNo(),
                            sugMortalityDetails.getLineNo(),
                            sugMortalityDetails.getSideNo(),
                            sugMortalityDetails.getBirdType(),
                            mortalityQty,
                            maiGppsConsumptions.getTXN_DATE(),
                            branchRequest.getUserCode(),
                            maiGppsConsumptions.getTRANS_ID(),
                            sugMortalityDetails.getReasonId());
                } else {
                    housingLineStockService.reduceNormalBirds(
                            gppsObservationBatchDTO.getFLOCK_NO(),
                            gppsObservationBatchDTO.getBRANCH_CODE(),
                            branchRequest.getShedNo(),
                            sugMortalityDetails.getLineNo(),
                            sugMortalityDetails.getSideNo(),
                            sugMortalityDetails.getBirdType(),
                            mortalityQty,
                            "MORTALITY",
                            maiGppsConsumptions.getTXN_DATE(),
                            branchRequest.getUserCode(),
                            maiGppsConsumptions.getTRANS_ID(),
                            sugMortalityDetails.getReasonId(),
                            "NORMAL",
                            null);
                }
            }
            try {String mortalityImage = null;
                if (imageFile != null && !imageFile.isEmpty()) {
                    for (MultipartFile data1 : imageFile) {
                        mortalityImage = fileStorageService.saveImage(data1, gppsObservationBatchDTO.getBRANCH_CODE(), Long.valueOf(branchRequest.getBatchID()), FileStorageCategory.MORTALITY);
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
        }
        return "200";
    }

    @Override
    public String saveEggCollectionDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        List<BranchRequest.SugEggCollectionDetails> data = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugEggCollectionDetails details =
                        mapper.convertValue(item, BranchRequest.SugEggCollectionDetails.class);
                data.add(details);
            }
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!data.isEmpty()) {
            for (BranchRequest.SugEggCollectionDetails sugEggCollectionDetails : data) {
                if (sugEggCollectionDetails.getMode().equalsIgnoreCase("ADD")) {
                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                    maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

                    maiGppsConsumptions.setQTY(new BigDecimal(sugEggCollectionDetails.getQuantity()));
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    maiGppsConsumptions.setITEM_ID(Long.valueOf(sugEggCollectionDetails.getItemID()));
                    maiGppsConsumptions.setCREATION_DATE(new Date());
                    maiGppsConsumptions.setSTATUS("N");
                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                    maiGppsConsumptions.setTXN_TYPE("EGG COLLECTION");
                    maiGppsConsumptions.setAGE(sugEggCollectionDetails.getAge());
                    maiGppsConsumptions.setLINE_NO(sugEggCollectionDetails.getLineNo());
                    maiGppsConsumptions.setSIDE_NO(sugEggCollectionDetails.getSideNo());
                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                    if (!sugEggCollectionDetails.getItemID().equalsIgnoreCase("0")) {
                        sugMaiGppsConsumptionsRepositories.updatestatus(sugEggCollectionDetails.getQuantity(), branchRequest.getShedNo(), gppsObservationBatchDTO.getBRANCH_CODE());
                    }
                } else if (sugEggCollectionDetails.getMode().equalsIgnoreCase("EDIT")) {
                    sugMaiGppsConsumptionsRepositories.updateentry(sugEggCollectionDetails.getQuantity(), sugEggCollectionDetails.getRowId());
                } else if (sugEggCollectionDetails.getMode().equalsIgnoreCase("DELETE")) {
                    sugMaiGppsConsumptionsRepositories.deleteentry(sugEggCollectionDetails.getQuantity(), sugEggCollectionDetails.getRowId());
                }
            }

        }
        return "200";
    }

//    @Override
//    public String saveWeekSeperationDetails(BranchRequest branchRequest) {
//     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
//        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
//*/
//        Object rawData = branchRequest.getData();
//        List<BranchRequest.SugWeekBirdDetails> data = new ArrayList<>();
//        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
//        if (rawData instanceof List<?>) {
//            for (Object item : (List<?>) rawData) {
//                // Convert each LinkedHashMap into SugFeedDetails
//                BranchRequest.SugWeekBirdDetails details =
//                        mapper.convertValue(item, BranchRequest.SugWeekBirdDetails.class);
//                data.add(details);
//            }
//        }
//        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
//        if (!data.isEmpty()) {
//            for (BranchRequest.SugWeekBirdDetails sugWeekBirdDetails : data) {
//                if (!sugWeekBirdDetails.getFemaleQty().isEmpty()) {
//                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
//                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
//                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
//                    maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
//                    maiGppsConsumptions.setLINE_NO(sugWeekBirdDetails.getLineNo());
//                    maiGppsConsumptions.setSEX("F");
//                    maiGppsConsumptions.setQTY(new BigDecimal(sugWeekBirdDetails.getFemaleQty()));
//                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
//                    // maiGppsConsumptions.setITEM_ID(Long.valueOf(sugEggCollectionDetails.getItemID()));
//                    maiGppsConsumptions.setCREATION_DATE(new Date());
//                    maiGppsConsumptions.setSTATUS("N");
//                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
//                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
//                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
//                    maiGppsConsumptions.setTXN_TYPE("WEAK");
//                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
//                    maiGppsConsumptions.setREASON(sugWeekBirdDetails.getReasonType());
//                    maiGppsConsumptions.setSIDE_NO(sugWeekBirdDetails.getSideNo());
//                    sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
//
//                }
//                if (!sugWeekBirdDetails.getMaleQty().isEmpty()) {
//                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
//                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
//                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
//                    maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
//                    maiGppsConsumptions.setLINE_NO(sugWeekBirdDetails.getLineNo());
//                    maiGppsConsumptions.setSEX("M");
//                    maiGppsConsumptions.setQTY(new BigDecimal(sugWeekBirdDetails.getFemaleQty()));
//                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
//                    // maiGppsConsumptions.setITEM_ID(Long.valueOf(sugEggCollectionDetails.getItemID()));
//                    maiGppsConsumptions.setCREATION_DATE(new Date());
//                    maiGppsConsumptions.setSTATUS("N");
//                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
//                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
//                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
//                    maiGppsConsumptions.setTXN_TYPE("WEAK");
//                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
//                    maiGppsConsumptions.setREASON(sugWeekBirdDetails.getReasonType());
//                    maiGppsConsumptions.setSIDE_NO(sugWeekBirdDetails.getSideNo());
//                    sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
//
//                }
//            }
//
//        }
//        return "200";
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveWeekSeperationDetails(BranchRequest branchRequest) {

        Object rawData = branchRequest.getData();

        List<BranchRequest.SugWeekBirdDetails> data = new ArrayList<>();

        List<SugGppsObservationBatchDTO> batchDTOS =
                getBatchDetails(branchRequest.getBatchID());

        if (batchDTOS == null || batchDTOS.isEmpty()) {
            throw new RuntimeException(
                    "Batch details not found for Batch ID: " + branchRequest.getBatchID()
            );
        }

        if (rawData instanceof List<?>) {

            for (Object item : (List<?>) rawData) {

                BranchRequest.SugWeekBirdDetails details =
                        mapper.convertValue(
                                item,
                                BranchRequest.SugWeekBirdDetails.class
                        );
                if (!isRecoveryWeekBirdEntry(details) && item instanceof java.util.Map<?, ?> map) {
                    Object lookup = map.get("lookupCode");
                    Object entryType = map.get("entryType");
                    Object txnType = map.get("txnType");
                    if (isRecoveryMarker(lookup) || isRecoveryMarker(entryType) || isRecoveryMarker(txnType)) {
                        details.setEntryType("RECOVERY");
                    }
                }

                data.add(details);
            }
        }

        SugGppsObservationBatchDTO gppsObservationBatchDTO =
                batchDTOS.get(0);

        if (!data.isEmpty()) {

            for (BranchRequest.SugWeekBirdDetails sugWeekBirdDetails : data) {

                // Female quantity
                BigDecimal femaleQty = BigDecimal.ZERO;

                if (sugWeekBirdDetails.getFemaleQty() != null &&
                        !sugWeekBirdDetails.getFemaleQty().trim().isEmpty()) {

                    femaleQty = new BigDecimal(
                            sugWeekBirdDetails.getFemaleQty().trim()
                    );
                }

                // Male quantity
                BigDecimal maleQty = BigDecimal.ZERO;

                if (sugWeekBirdDetails.getMaleQty() != null &&
                        !sugWeekBirdDetails.getMaleQty().trim().isEmpty()) {

                    maleQty = new BigDecimal(
                            sugWeekBirdDetails.getMaleQty().trim()
                    );
                }

                boolean isRecovery = isRecoveryWeekBirdEntry(sugWeekBirdDetails);
                String consumptionTxnType = isRecovery ? "RECOVERY" : "WEAK";
                Long recoveryBatchId = Long.valueOf(branchRequest.getBatchID());
                String housingLineNo = sugWeekBirdDetails.getLineNo();
                String housingSide = housingLineStockService.canonicalSide(sugWeekBirdDetails.getSideNo());

                /*
                 * FEMALE
                 * Insert only when quantity > 0
                 */
                if (femaleQty.compareTo(BigDecimal.ZERO) > 0) {

                    SugMaiGppsConsumptions maiGppsConsumptions =
                            new SugMaiGppsConsumptions();

                    maiGppsConsumptions.setFARM_CODE(
                            gppsObservationBatchDTO.getBRANCH_CODE()
                    );

                    maiGppsConsumptions.setFLOCK_ID(
                            gppsObservationBatchDTO.getFLOCK_NO()
                    );

                    maiGppsConsumptions.setSHED_CODE(
                            branchRequest.getShedNo()
                    );

                    maiGppsConsumptions.setLINE_NO(housingLineNo);

                    maiGppsConsumptions.setSEX("F");

                    // FEMALE quantity
                    maiGppsConsumptions.setQTY(femaleQty);
                    if (isRecovery) {
                        maiGppsConsumptions.setBIRD_TYPE("NORMAL");
                    }

                    maiGppsConsumptions.setBATCH_ID(
                            Long.valueOf(branchRequest.getBatchID())
                    );

                    maiGppsConsumptions.setCREATION_DATE(new Date());

                    maiGppsConsumptions.setSTATUS("N");

                    maiGppsConsumptions.setCREATED_BY(
                            branchRequest.getUserCode()
                    );

                    maiGppsConsumptions.setLATITUDE(
                            Float.parseFloat(branchRequest.getLatitude())
                    );

                    maiGppsConsumptions.setLONGITUDE(
                            Float.parseFloat(branchRequest.getLongitude())
                    );

                    maiGppsConsumptions.setTXN_TYPE(consumptionTxnType);

                    maiGppsConsumptions.setTXN_DATE(
                            getTxnDateString(
                                    branchRequest.getEntryDate(),
                                    fromdateFormat1
                            )
                    );

                    maiGppsConsumptions.setREASON(
                            sugWeekBirdDetails.getReasonType()
                    );

                    maiGppsConsumptions.setSIDE_NO(housingSide);

                    sugMaiGppsConsumptionsRepositories.save(
                            maiGppsConsumptions
                    );
                    String femalePair = String.valueOf(maiGppsConsumptions.getTRANS_ID());
                    if (isRecovery) {
                        housingLineStockService.recordWeakOut(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "F",
                                femaleQty.longValue(),
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                femalePair);
                        housingLineStockService.increaseNormalBirds(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "F",
                                femaleQty.longValue(),
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                femalePair,
                                null,
                                recoveryBatchId,
                                null);
                    } else {
                        housingLineStockService.reduceNormalBirds(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "F",
                                femaleQty.longValue(),
                                "WEAK_OUT",
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                "NORMAL",
                                femalePair);
                        housingLineStockService.recordWeakIn(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "F",
                                femaleQty.longValue(),
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                femalePair);
                    }
                }


                /*
                 * MALE
                 * Insert only when quantity > 0
                 */
                if (maleQty.compareTo(BigDecimal.ZERO) > 0) {

                    SugMaiGppsConsumptions maiGppsConsumptions =
                            new SugMaiGppsConsumptions();

                    maiGppsConsumptions.setFARM_CODE(
                            gppsObservationBatchDTO.getBRANCH_CODE()
                    );

                    maiGppsConsumptions.setFLOCK_ID(
                            gppsObservationBatchDTO.getFLOCK_NO()
                    );

                    maiGppsConsumptions.setSHED_CODE(
                            branchRequest.getShedNo()
                    );

                    maiGppsConsumptions.setLINE_NO(housingLineNo);

                    maiGppsConsumptions.setSEX("M");

                    // IMPORTANT: MALE quantity
                    maiGppsConsumptions.setQTY(maleQty);
                    if (isRecovery) {
                        maiGppsConsumptions.setBIRD_TYPE("NORMAL");
                    }

                    maiGppsConsumptions.setBATCH_ID(
                            Long.valueOf(branchRequest.getBatchID())
                    );

                    maiGppsConsumptions.setCREATION_DATE(new Date());

                    maiGppsConsumptions.setSTATUS("N");

                    maiGppsConsumptions.setCREATED_BY(
                            branchRequest.getUserCode()
                    );

                    maiGppsConsumptions.setLATITUDE(
                            Float.parseFloat(branchRequest.getLatitude())
                    );

                    maiGppsConsumptions.setLONGITUDE(
                            Float.parseFloat(branchRequest.getLongitude())
                    );

                    maiGppsConsumptions.setTXN_TYPE(consumptionTxnType);

                    maiGppsConsumptions.setTXN_DATE(
                            getTxnDateString(
                                    branchRequest.getEntryDate(),
                                    fromdateFormat1
                            )
                    );

                    maiGppsConsumptions.setREASON(
                            sugWeekBirdDetails.getReasonType()
                    );

                    maiGppsConsumptions.setSIDE_NO(housingSide);

                    sugMaiGppsConsumptionsRepositories.save(
                            maiGppsConsumptions
                    );
                    String malePair = String.valueOf(maiGppsConsumptions.getTRANS_ID());
                    if (isRecovery) {
                        housingLineStockService.recordWeakOut(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "M",
                                maleQty.longValue(),
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                malePair);
                        housingLineStockService.increaseNormalBirds(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "M",
                                maleQty.longValue(),
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                malePair,
                                null,
                                recoveryBatchId,
                                null);
                    } else {
                        housingLineStockService.reduceNormalBirds(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "M",
                                maleQty.longValue(),
                                "WEAK_OUT",
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                "NORMAL",
                                malePair);
                        housingLineStockService.recordWeakIn(
                                gppsObservationBatchDTO.getFLOCK_NO(),
                                gppsObservationBatchDTO.getBRANCH_CODE(),
                                branchRequest.getShedNo(),
                                housingLineNo,
                                housingSide,
                                "M",
                                maleQty.longValue(),
                                maiGppsConsumptions.getTXN_DATE(),
                                branchRequest.getUserCode(),
                                maiGppsConsumptions.getTRANS_ID(),
                                sugWeekBirdDetails.getReasonType(),
                                malePair);
                    }
                }
            }
        }

        return "200";
    }

    @Override
    public BranchUser.FeedAllocationDetails getFeedAllocationDetails(String branchID) {
        BranchUser.FeedAllocationDetails details = new BranchUser.FeedAllocationDetails();
        ArrayList<BranchUser.FarmFlockDetails> shedDetailsArrayList = new ArrayList<BranchUser.FarmFlockDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getFeedAllocationFlockdtls");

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
                shedDetails.setFarmFlockDetails(getFeedAllocationPreviousDetails(branchID,shedDetails.getFlock()));
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        details.setFarmFlockDetails(shedDetailsArrayList);
        details.setGardeMstDetails(getgrademst(branchID));
        return details;
    }

    public ArrayList<BranchUser.GardeMstDetails> getgrademst(String branchID) {
        ArrayList<BranchUser.GardeMstDetails> shedDetailsArrayList = new ArrayList<BranchUser.GardeMstDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getgrademst");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.GardeMstDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.GardeMstDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    public ArrayList<BranchUser.ObservationCategoryDetails> getObservationCategoryDetails(String categoryID, BranchRequest branchRequest) {
        ArrayList<BranchUser.ObservationCategoryDetails> shedDetailsArrayList = new ArrayList<BranchUser.ObservationCategoryDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getobservationslist_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, categoryID);
            storedProcedureQuery.setParameter(2, branchRequest.getEntryDate());
            storedProcedureQuery.setParameter(3, branchRequest.getBatchID());
            storedProcedureQuery.setParameter(4, branchRequest.getShedNo());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.ObservationCategoryDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ObservationCategoryDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }


    public List<SugGppsObservationDTO> getObservations() {

        String sql = """
                    SELECT
                      a.LEDGER_ID,
                      a.DIVISION,
                      a.CATEGORY,
                      a.CATEGORY_ID,
                      a.OBSERVATION_DESCRIPTION,
                      a.OBSERVATION_ID
                    FROM sug_gpps_observations a
                """;

        List<Object[]> results =
                entityManager.createNativeQuery(sql).getResultList();

        return results.stream()
                .map(row -> new SugGppsObservationDTO(
                        ((Number) row[0]).longValue(),   // LEDGER_ID
                        (String) row[1],                 // DIVISION
                        (String) row[2],                 // CATEGORY
                        ((Number) row[3]).longValue(),   // CATEGORY_ID
                        (String) row[4],                 // OBSERVATION_DESCRIPTION
                        ((BigDecimal) row[5])    // OBSERVATION_ID
                ))
                .collect(Collectors.toList());
    }

    public List<SugGppsObservationBatchDTO> getBatchDetails(String batchID) {

        String sql = "select h.attribute1  as flock_no,\n" +
                "       h.attribute4  as location_code,\n" +
                "       c.branch_code,\n" +
                "       h.BATCH_NO,l.INVENTORY_LOCATION_ID,c.ledger_id\n" +
                "  FROM sug_organization_mv c, gme_batch_header h,mtl_item_locations l\n" +
                " where h.organization_id = c.branch_id\n" +
                "   and h.BATCH_ID = " + batchID + "  and l.SEGMENT1=h.attribute4";

        List<Object[]> results =
                entityManager.createNativeQuery(sql).getResultList();

        return results.stream()
                .map(row -> new SugGppsObservationBatchDTO(
                        ((String) row[0]),   // LEDGER_ID
                        (String) row[1],                 // DIVISION
                        (String) row[2],                 // CATEGORY
                        ((String) row[3]) , ((BigDecimal) row[4]) , ((BigDecimal) row[5]) // CATEGORY_ID
                        // OBSERVATION_ID
                ))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveFeedAllocationDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        BranchRequest.SugFeedAllocationDetails data = new BranchRequest.SugFeedAllocationDetails();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        /*if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugFeedAllocationDetails details =
                        mapper.convertValue(item, BranchRequest.SugFeedAllocationDetails.class);
                data.add(details);
            }
        }*/
        if (rawData != null) {
            data = mapper.convertValue(rawData, BranchRequest.SugFeedAllocationDetails.class);
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        sugMaiGppsItemAllocationRepositories.updatefeedallocationentry(branchRequest.getFlockID());

        if (!data.getFemale().isEmpty()) {
            for (BranchRequest.SugFeedAllocationDetails.FeedAllocationDetails sugFeedDetails : data.getFemale()) {
                SugMaiGppsItemAllocation sugMaiGppsItemAllocation = new SugMaiGppsItemAllocation();
                sugMaiGppsItemAllocation.setAGE(Long.valueOf(branchRequest.getAge()));
                sugMaiGppsItemAllocation.setFLOCK_ID(branchRequest.getFlockID());
                sugMaiGppsItemAllocation.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                sugMaiGppsItemAllocation.setITEM_TYPE("FEED");
                sugMaiGppsItemAllocation.setSEX("F");
                sugMaiGppsItemAllocation.setUOM("GRAMS");
                sugMaiGppsItemAllocation.setQTY(BigDecimal.valueOf(Double.parseDouble(sugFeedDetails.getQuantity())));
                sugMaiGppsItemAllocation.setGRADE(sugFeedDetails.getGrade());
                sugMaiGppsItemAllocation.setCREATED_BY(branchRequest.getUserCode());
                sugMaiGppsItemAllocation.setCREATION_DATE(new Date());
                sugMaiGppsItemAllocation.setDATE_FROM(convertToDate(branchRequest.getStartDate()));
                sugMaiGppsItemAllocation.setDATE_TO(convertToDate(branchRequest.getEndDate()));
                sugMaiGppsItemAllocation.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
                sugMaiGppsItemAllocationRepositories.save(sugMaiGppsItemAllocation);
            }

        }
        if (!data.getMale().isEmpty()) {
            for (BranchRequest.SugFeedAllocationDetails.FeedAllocationDetails sugFeedDetails : data.getMale()) {
                SugMaiGppsItemAllocation sugMaiGppsItemAllocation = new SugMaiGppsItemAllocation();
                sugMaiGppsItemAllocation.setAGE(Long.valueOf(branchRequest.getAge()));
                sugMaiGppsItemAllocation.setFLOCK_ID(branchRequest.getFlockID());
                sugMaiGppsItemAllocation.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                sugMaiGppsItemAllocation.setITEM_TYPE("FEED");
                sugMaiGppsItemAllocation.setSEX("M");
                sugMaiGppsItemAllocation.setUOM("GRAMS");
                sugMaiGppsItemAllocation.setQTY(BigDecimal.valueOf(Double.parseDouble(sugFeedDetails.getQuantity())));
                sugMaiGppsItemAllocation.setGRADE(sugFeedDetails.getGrade());
                sugMaiGppsItemAllocation.setCREATED_BY(branchRequest.getUserCode());
                sugMaiGppsItemAllocation.setCREATION_DATE(new Date());
                sugMaiGppsItemAllocation.setDATE_FROM(convertToDate(branchRequest.getStartDate()));
                sugMaiGppsItemAllocation.setDATE_TO(convertToDate(branchRequest.getEndDate()));
                sugMaiGppsItemAllocation.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
                sugMaiGppsItemAllocationRepositories.save(sugMaiGppsItemAllocation);
            }

        }
        entityManager.flush();
        return "200";
    }

    @Override
    public BranchUser.CullDetails getCullsDetails(String branchID) {
        BranchUser.CullDetails details = new BranchUser.CullDetails();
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
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        details.setFarmFlockDetails(shedDetailsArrayList);
        details.setCullsReasonDetails(getcullsreasom(branchID));
        return details;
    }
    public ArrayList<BranchUser.CullsReasonDetails> getcullsreasom(String branchID) {
        ArrayList<BranchUser.CullsReasonDetails> shedDetailsArrayList = new ArrayList<BranchUser.CullsReasonDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getcullsreason");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.CullsReasonDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.CullsReasonDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    // Method to convert String to java.util.Date
    public static Date convertToDate(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        LocalDate localDate = LocalDate.parse(dateStr, formatter);
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

    }

    private Date parseAllocationScheduleDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            return null;
        }
        try {
            return convertToDate(dateStr.trim());
        } catch (Exception ignored) {
            return null;
        }
    }

    private boolean isSameCalendarDay(Date first, Date second) {
        if (first == null || second == null) {
            return false;
        }
        LocalDate a = first.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate b = second.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return a.equals(b);
    }

    private Date extendAllocationScheduleEndDate(Date from, int extraDays) {
        LocalDate end = from.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().plusDays(extraDays);
        return Date.from(end.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private String resolveMedicineScheduleShedNo(
            String branchID,
            BranchRequest.MedicineAllocationDetails details,
            SugGppsObservationBatchDTO batch) {
        if (details.getShedNo() != null && !details.getShedNo().isBlank()) {
            return details.getShedNo().trim();
        }
        List<String> housingSheds = resolveHousingShedNos(branchID, details.getFlockID(), details.getBatchID());
        if (!housingSheds.isEmpty()) {
            return housingSheds.get(0);
        }
        if (batch != null && batch.getLOCATION_CODE() != null && !batch.getLOCATION_CODE().isBlank()) {
            return batch.getLOCATION_CODE().trim();
        }
        return resolveShedNoFromBatchId(details.getBatchID());
    }

    private List<String> resolveHousingShedNos(String branchID, String flockID, String batchID) {
        List<String> sheds = new ArrayList<>();
        if (branchID == null || branchID.isBlank() || flockID == null || flockID.isBlank()) {
            return sheds;
        }
        try {
            long batchIdNum = 0L;
            if (batchID != null && !batchID.isBlank()) {
                try {
                    batchIdNum = Long.parseLong(batchID.trim());
                } catch (NumberFormatException ignored) {
                }
            }
            @SuppressWarnings("unchecked")
            List<Object> rows = entityManager.createNativeQuery(
                            "SELECT DISTINCT t.shed_no "
                                    + "FROM sug.sug_mai_gpps_housing_shed t "
                                    + "JOIN sug_organization_mv c ON t.farm_code = c.branch_code "
                                    + "WHERE c.branch_id = :branchId "
                                    + "AND (t.flock_id = :flockId "
                                    + "OR EXISTS (SELECT 1 FROM gme_batch_header h "
                                    + "           WHERE h.organization_id = c.branch_id "
                                    + "           AND (:batchId > 0 AND h.batch_id = :batchId) "
                                    + "           AND (t.flock_id = h.attribute1 "
                                    + "                OR (h.attribute2 IS NOT NULL "
                                    + "                    AND t.flock_id = h.attribute1 || '-' || h.attribute2))))")
                    .setParameter("branchId", Long.valueOf(branchID.trim()))
                    .setParameter("flockId", flockID.trim())
                    .setParameter("batchId", batchIdNum)
                    .getResultList();
            for (Object row : rows) {
                if (row != null && !row.toString().isBlank()) {
                    String shed = row.toString().trim();
                    if (!sheds.contains(shed)) {
                        sheds.add(shed);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return sheds;
    }

    private Date[] resolveMasterFarmScheduleWindow(
            String branchID,
            BranchRequest.MedicineAllocationDetails details,
            String shedNo) {
        Date from = parseAllocationScheduleDate(details.getStartDate());
        Date to = parseAllocationScheduleDate(details.getEndDate());
        try {
            BranchUser.DailyEntryCompletedDetails daily = getDailyShedEntryDetails(
                    branchID, details.getBatchID(), details.getFlockID(), shedNo);
            if (daily != null && daily.getEntry_DATE() != null && !daily.getEntry_DATE().isBlank()) {
                Date farmDate = parseAllocationScheduleDate(daily.getEntry_DATE());
                if (farmDate != null) {
                    from = farmDate;
                    to = extendAllocationScheduleEndDate(farmDate, 6);
                    return new Date[] {from, to};
                }
            }
        } catch (Exception ignored) {
        }
        if (from == null) {
            from = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        }
        if (to == null || isSameCalendarDay(from, to)) {
            to = extendAllocationScheduleEndDate(from, 6);
        }
        return new Date[] {from, to};
    }

    private boolean masterVaccineExistsForShed(Long branchId, String flockId, String preparedBy, String shedNo) {
        if (branchId == null || flockId == null || preparedBy == null || shedNo == null) {
            return false;
        }
        try {
            Number count = (Number) entityManager.createNativeQuery(
                            "SELECT COUNT(1) FROM SUG.SUG_MAI_GPPS_ITEM_ALLOCATION a "
                                    + "WHERE a.BRANCH_ID = :branchId "
                                    + "AND a.FLOCK_ID = :flockId "
                                    + "AND a.PREPARED_BY = :preparedBy "
                                    + "AND UPPER(TRIM(a.SHED_NO)) = UPPER(TRIM(:shedNo))")
                    .setParameter("branchId", branchId)
                    .setParameter("flockId", flockId)
                    .setParameter("preparedBy", preparedBy)
                    .setParameter("shedNo", shedNo)
                    .getSingleResult();
            return count != null && count.longValue() > 0;
        } catch (Exception ignored) {
            return false;
        }
    }

    private Date toUtilDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date date) {
            return date;
        }
        if (value instanceof java.sql.Timestamp timestamp) {
            return new Date(timestamp.getTime());
        }
        return null;
    }

    private String normalizeOracleScheduleDateString(String date) {
        if (date == null || date.isBlank()) {
            return DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH).format(LocalDate.now());
        }
        String trimmed = date.trim();
        DateTimeFormatter[] formatters = new DateTimeFormatter[] {
                DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH),
                new java.time.format.DateTimeFormatterBuilder()
                        .parseCaseInsensitive()
                        .appendPattern("dd-MMM-yyyy")
                        .toFormatter(Locale.ENGLISH)
        };
        for (DateTimeFormatter formatter : formatters) {
            try {
                LocalDate parsed = LocalDate.parse(trimmed, formatter);
                return DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH).format(parsed);
            } catch (Exception ignored) {
            }
        }
        return trimmed;
    }

    private String extractShedSuffix(String shedNo) {
        if (shedNo == null || shedNo.isBlank()) {
            return "";
        }
        int idx = shedNo.indexOf(':');
        if (idx >= 0 && idx < shedNo.length() - 1) {
            return shedNo.substring(idx + 1).trim();
        }
        return shedNo.trim();
    }

    private String resolveShedNoFromBatchId(String batchID) {
        if (batchID == null || batchID.isBlank()) {
            return null;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object> rows = entityManager.createNativeQuery(
                            "SELECT h.attribute4 FROM gme_batch_header h WHERE h.batch_id = :batchId")
                    .setParameter("batchId", Long.valueOf(batchID.trim()))
                    .getResultList();
            if (!rows.isEmpty() && rows.get(0) != null) {
                return rows.get(0).toString().trim();
            }
        } catch (Exception ignored) {
        }
        return null;
    }


    @Override
    public String saveCullingDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        List<BranchRequest.SugCullingDetails> data = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugCullingDetails details =
                        mapper.convertValue(item, BranchRequest.SugCullingDetails.class);
                data.add(details);
            }
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        String serverDate = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        try {

            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            Date date = sdf.parse(serverDate);

        if (!data.isEmpty()) {
            for (BranchRequest.SugCullingDetails sugCullingDetails : data) {
                if (!sugCullingDetails.getFemaleBirdsCount().isEmpty()) {
                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                    // maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

                    maiGppsConsumptions.setQTY(new BigDecimal(sugCullingDetails.getFemaleBirdsCount()));
                    maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getFemaleBirdsWeight())));
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    maiGppsConsumptions.setREASON(sugCullingDetails.getReason());
                    maiGppsConsumptions.setCREATION_DATE(new Date());
                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    maiGppsConsumptions.setSEX("Female");
                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                    maiGppsConsumptions.setTXN_TYPE("CULLING");
                    maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                    sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                }
                if (!sugCullingDetails.getMaleBirdsCount().isEmpty()) {
                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                    // maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

                    maiGppsConsumptions.setQTY(new BigDecimal(sugCullingDetails.getMaleBirdsCount()));
                    maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getMaleBirdsWeight())));
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    maiGppsConsumptions.setREASON(sugCullingDetails.getReason());
                    maiGppsConsumptions.setCREATION_DATE(new Date());
                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    maiGppsConsumptions.setSEX("Male");
                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                    maiGppsConsumptions.setTXN_TYPE("CULLING");
                    maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                    sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                }

            }
        }
        } catch (ParseException e) {

            }

        return "200";
    }

    @Override
    public BranchUser.DestroyDetails getDestroyDetails(String branchID) {
        BranchUser.DestroyDetails details = new BranchUser.DestroyDetails();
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
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        details.setFarmFlockDetails(shedDetailsArrayList);
        details.setCullsReasonDetails(getdestroyreasom(branchID));
        return details;
    }
    public ArrayList<BranchUser.CullsReasonDetails> getdestroyreasom(String branchID) {
        ArrayList<BranchUser.CullsReasonDetails> shedDetailsArrayList = new ArrayList<BranchUser.CullsReasonDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getdestroyreason");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.CullsReasonDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.CullsReasonDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public String saveDestroyDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        BranchRequest.SugDestroyDetails data = new BranchRequest.SugDestroyDetails();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        /*if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugFeedAllocationDetails details =
                        mapper.convertValue(item, BranchRequest.SugFeedAllocationDetails.class);
                data.add(details);
            }
        }*/
        if (rawData != null) {
            data = mapper.convertValue(rawData, BranchRequest.SugDestroyDetails.class);
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!data.getReason().isEmpty()) {
            try {
                String serverDate = LocalDate.now()
                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                Date date = sdf.parse(serverDate);
                SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                maiGppsConsumptions.setLINE_NO(branchRequest.getLineNo());
                maiGppsConsumptions.setTXN_DATE(date);
                // maiGppsConsumptions.setQTY(Long.valueOf(sugCullingDetails.getMaleBirdsCount()));
                //maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getMaleBirdsWeight())));
                maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                maiGppsConsumptions.setREASON(data.getReason());
                maiGppsConsumptions.setREMARK(data.getRemark());
                maiGppsConsumptions.setCREATION_DATE(new Date());

                maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                maiGppsConsumptions.setTXN_TYPE("DESTROY");
                sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
            } catch (Exception e) {

            }
        }

        return "200";
    }

    @Override
    public BranchUser.MortalityPmlDetails getMortalityPmlDetails(BranchRequest branchRequest) {
        BranchUser.MortalityPmlDetails details = new BranchUser.MortalityPmlDetails();
        ArrayList<BranchUser.FarmFlockDetails> shedDetailsArrayList = new ArrayList<BranchUser.FarmFlockDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getpmlflockddtls");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
            storedProcedureQuery.setParameter(2, branchRequest.getFlockID());
            storedProcedureQuery.setParameter(3, branchRequest.getShedNo());
            storedProcedureQuery.setParameter(4, branchRequest.getEntryDate());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);

            while (resultSet.next()) {
                BranchUser.FarmFlockDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FarmFlockDetails.class);
                String Standard=getFeedStandard(branchRequest.getBranchID(),shedDetails.getAge());
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                // Parse the string into LocalDateTime
                LocalDateTime dateTime = LocalDateTime.parse(shedDetails.getTransDate(), inputFormatter);

                // Example: Convert to another format (ISO or custom)
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
                String formattedDate = dateTime.format(outputFormatter);
                shedDetails.setTransDate(formattedDate);
                System.out.println("Converted Date: " + formattedDate);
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
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        details.setFarmFlockDetails(shedDetailsArrayList);
        details.setCullsReasonDetails(getmortalitypmlreason(branchRequest.getBranchID()));
        return details;
    }


    public ArrayList<BranchUser.CullsReasonDetails> getmortalitypmlreason(String branchID) {
        ArrayList<BranchUser.CullsReasonDetails> shedDetailsArrayList = new ArrayList<BranchUser.CullsReasonDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getmortalityreason");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.CullsReasonDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.CullsReasonDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public BranchUser.ExcessShortageDetails getExcessShortageDetails(String branchID) {
        BranchUser.ExcessShortageDetails details = new BranchUser.ExcessShortageDetails();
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
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        details.setFarmFlockDetails(shedDetailsArrayList);
        details.setCullsReasonDetails(getexcessshortagereason(branchID));
        return details;
    }

    @Override
    public String saveMortalityPmlDetails(BranchRequest branchRequest, List<MultipartFile> imageFile) {
        Object rawData = branchRequest.getData();
        List<BranchRequest.SugCullingDetails> data1 = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugCullingDetails details =
                        mapper.convertValue(item, BranchRequest.SugCullingDetails.class);
                data1.add(details);
            }
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!data1.isEmpty()) {
            for (BranchRequest.SugCullingDetails sugCullingDetails : data1) {
                if(!sugCullingDetails.getFemaleBirdsCount().isEmpty()) {
                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                    // maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

                    maiGppsConsumptions.setQTY(new BigDecimal(sugCullingDetails.getFemaleBirdsCount()));
                    //maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getFemaleBirdsWeight())));
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    maiGppsConsumptions.setREASON(sugCullingDetails.getReason());
                    maiGppsConsumptions.setCREATION_DATE(new Date());
                    maiGppsConsumptions.setSEX("Female");
                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                    maiGppsConsumptions.setTXN_TYPE("MORTALITY_PML");
                    maiGppsConsumptions.setLINE_NO(sugCullingDetails.getLineNo());
                    maiGppsConsumptions.setSIDE_NO(sugCullingDetails.getSideNo());
                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                    //sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                    try {
                        sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                    } catch (StaleObjectStateException e) {
                        // handle conflict: reload entity and retry
                    }
                }
                if(!sugCullingDetails.getMaleBirdsCount().isEmpty()) {
                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                    // maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

                    maiGppsConsumptions.setQTY(new BigDecimal(sugCullingDetails.getMaleBirdsCount()));
                    //maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getMaleBirdsWeight())));
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    maiGppsConsumptions.setREASON(sugCullingDetails.getReason());
                    maiGppsConsumptions.setCREATION_DATE(new Date());
                    maiGppsConsumptions.setSEX("Male");
                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                    maiGppsConsumptions.setTXN_TYPE("MORTALITY_PML");
                    maiGppsConsumptions.setLINE_NO(sugCullingDetails.getLineNo());
                    maiGppsConsumptions.setSIDE_NO(sugCullingDetails.getSideNo());
                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                    try {
                        sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                    } catch (StaleObjectStateException e) {
                        // handle conflict: reload entity and retry
                    }

                }

            }
            try {String mortalityImage = null;
                if (imageFile != null && !imageFile.isEmpty()) {
                    for (MultipartFile data : imageFile) {
                        mortalityImage = fileStorageService.saveImage(data, gppsObservationBatchDTO.getBRANCH_CODE(), Long.valueOf(branchRequest.getBatchID()), FileStorageCategory.FEED);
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
        }
        return "200";
    }

    @Override
    public String saveExcessShortageDetails(BranchRequest branchRequest) {
        Object rawData = branchRequest.getData();
        List<BranchRequest.SugCullingDetails> data = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugCullingDetails details =
                        mapper.convertValue(item, BranchRequest.SugCullingDetails.class);
                data.add(details);
            }
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!data.isEmpty()) {
            for (BranchRequest.SugCullingDetails sugCullingDetails : data) {
                if(sugCullingDetails.getFemaleBirdsCount() != null && !sugCullingDetails.getFemaleBirdsCount().isEmpty() && !sugCullingDetails.getFemaleBirdsCount().equalsIgnoreCase("0")) {
                    /*try {
                        String serverDate = LocalDate.now()
                                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                        Date date = sdf.parse(serverDate);
                        SugMaiBreederDailyEntryModel sugMaiBreederDailyEntryModel = new SugMaiBreederDailyEntryModel();
                        sugMaiBreederDailyEntryModel.setBRANCH_ID(Long.parseLong(branchRequest.getBranchID()));
                        sugMaiBreederDailyEntryModel.setINVENTORY_LOCATION_ID(Long.parseLong(String.valueOf(gppsObservationBatchDTO.getINVENTORY_LOCATION_ID())));
                        sugMaiBreederDailyEntryModel.setEMP_CODE(branchRequest.getUserCode());
                        sugMaiBreederDailyEntryModel.setTXN_TYPE("ADJUSTMENT");
                        sugMaiBreederDailyEntryModel.setTXN_DATE(date);
                        sugMaiBreederDailyEntryModel.setBATCH_ID(Long.parseLong(branchRequest.getBatchID()));
                        sugMaiBreederDailyEntryModel.setBIRD_TYPE("F");
                        sugMaiBreederDailyEntryModel.setPRIMARY_QTY(Long.parseLong(sugCullingDetails.getFemaleBirdsCount()));
                        sugMaiBreederDailyEntryModel.setREASON(sugCullingDetails.getReason());
                        sugMaiBreederDailyEntryModel.setADJ_TYPE(sugCullingDetails.getType());
                        sugMaiBreederDailyEntryModel.setENTRY_CREATION_DATE(new Date());
                        
                        sugMaiBreederDailyEntryModel.setTRANS_UOM("EA");
                        saveDailyEntry(sugMaiBreederDailyEntryModel);
                    } catch (Exception e) {

                    }*/

                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                     maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    maiGppsConsumptions.setQTY(new BigDecimal(sugCullingDetails.getFemaleBirdsCount()));
                    //maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getFemaleBirdsWeight())));
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    maiGppsConsumptions.setREASON(sugCullingDetails.getReason());
                    maiGppsConsumptions.setCREATION_DATE(new Date());
                    maiGppsConsumptions.setSEX("Female");
                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                    if(sugCullingDetails.getType().equalsIgnoreCase("Excess"))
                    {
                        maiGppsConsumptions.setTXN_TYPE("EXCESS");
                    }
                    else if(sugCullingDetails.getType().equalsIgnoreCase("Sortage") || sugCullingDetails.getType().equalsIgnoreCase("Shortage"))
                    {
                        maiGppsConsumptions.setTXN_TYPE("SHORTAGE");
                    }
                    else
                    {
                        maiGppsConsumptions.setTXN_TYPE(sugCullingDetails.getType());
                    }
                    if (branchRequest.getLatitude() != null && !branchRequest.getLatitude().isEmpty()) {
                        try {
                            maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    if (branchRequest.getLongitude() != null && !branchRequest.getLongitude().isEmpty()) {
                        try {
                            maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                }
                if( sugCullingDetails.getMaleBirdsCount() != null && !sugCullingDetails.getMaleBirdsCount().isEmpty() && !sugCullingDetails.getMaleBirdsCount().equalsIgnoreCase("0")) {
                    /*try {
                        String serverDate = LocalDate.now()
                                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                        Date date = sdf.parse(serverDate);
                        SugMaiBreederDailyEntryModel sugMaiBreederDailyEntryModel = new SugMaiBreederDailyEntryModel();
                        sugMaiBreederDailyEntryModel.setBRANCH_ID(Long.parseLong(branchRequest.getBranchID()));
                        sugMaiBreederDailyEntryModel.setINVENTORY_LOCATION_ID(Long.parseLong(String.valueOf(gppsObservationBatchDTO.getINVENTORY_LOCATION_ID())));
                        sugMaiBreederDailyEntryModel.setEMP_CODE(branchRequest.getUserCode());
                        sugMaiBreederDailyEntryModel.setTXN_TYPE("ADJUSTMENT");
                        sugMaiBreederDailyEntryModel.setTXN_DATE(date);
                        sugMaiBreederDailyEntryModel.setBATCH_ID(Long.parseLong(branchRequest.getBatchID()));
                        sugMaiBreederDailyEntryModel.setBIRD_TYPE("M");
                        sugMaiBreederDailyEntryModel.setPRIMARY_QTY(Long.parseLong(sugCullingDetails.getMaleBirdsCount()));
                        sugMaiBreederDailyEntryModel.setREASON(sugCullingDetails.getReason());
                        sugMaiBreederDailyEntryModel.setADJ_TYPE(sugCullingDetails.getType());
                        sugMaiBreederDailyEntryModel.setENTRY_CREATION_DATE(new Date());
                        sugMaiBreederDailyEntryModel.setTRANS_UOM("EA");
                        saveDailyEntry(sugMaiBreederDailyEntryModel);
                    } catch (Exception e) {

                    }*/
                    SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                    maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                    maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                    // maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                    maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                    maiGppsConsumptions.setQTY(new BigDecimal(sugCullingDetails.getMaleBirdsCount()));
                    //maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getMaleBirdsWeight())));
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                    maiGppsConsumptions.setREASON(sugCullingDetails.getReason());
                    maiGppsConsumptions.setCREATION_DATE(new Date());
                    maiGppsConsumptions.setSEX("Male");
                    maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                    if(sugCullingDetails.getType().equalsIgnoreCase("Excess"))
                    {
                        maiGppsConsumptions.setTXN_TYPE("EXCESS");
                    }
                    else if(sugCullingDetails.getType().equalsIgnoreCase("Sortage") || sugCullingDetails.getType().equalsIgnoreCase("Shortage"))
                    {
                        maiGppsConsumptions.setTXN_TYPE("SHORTAGE");
                    }
                    else
                    {
                        maiGppsConsumptions.setTXN_TYPE(sugCullingDetails.getType());
                    }
                    if (branchRequest.getLatitude() != null && !branchRequest.getLatitude().isEmpty()) {
                        try {
                            maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    if (branchRequest.getLongitude() != null && !branchRequest.getLongitude().isEmpty()) {
                        try {
                            maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                }

            }

        }
        return "200";
    }


    public ArrayList<BranchUser.CullsReasonDetails> getexcessshortagereason(String branchID) {
        ArrayList<BranchUser.CullsReasonDetails> shedDetailsArrayList = new ArrayList<BranchUser.CullsReasonDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getexcessshrotagereason");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.CullsReasonDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.CullsReasonDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.CullsReasonDetails> getWeekBirdReasonsDetails(String branchID) {
        ArrayList<BranchUser.CullsReasonDetails> shedDetailsArrayList = new ArrayList<BranchUser.CullsReasonDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getweekbirdsreason");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.CullsReasonDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.CullsReasonDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public BranchUser.PlacementInfoDetails getPlacementInfo(String branchID) {
        BranchUser.PlacementInfoDetails details = new BranchUser.PlacementInfoDetails();
        ArrayList<BranchUser.PlacementInfoDetails1> shedDetailsArrayList = new ArrayList<BranchUser.PlacementInfoDetails1>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getplacementinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.PlacementInfoDetails1 shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.PlacementInfoDetails1.class);
                /*details.setTotalBirdsAllocate(shedDetails.getTotalBirdsAllocate());
                details.setRemainingBirds(shedDetails.getRemainingBirds());
                details.setMaleNos(shedDetails.getMaleNos());
                details.setFemaleNos(shedDetails.getFemaleNos());
                details.setAllocatePer(shedDetails.getAllocatePer());
                details.setFlockNumber(shedDetails.getFlockNumber());
                details.setBatchId(shedDetails.getBatchId());
                details.setReportNum(shedDetails.getReportNum());*/
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        details.setPlacementInfoDetails(shedDetailsArrayList);
        details.setPlacementInfoShedDetails(getplacementshedinfo(branchID));
        String tolerance = getPlacementTolerance(branchID);
        details.setPlacementTolerance(tolerance);
        //details.setCullsReasonDetails(getexcessshortagereason(branchID));
        return details;
    }

    public ArrayList<BranchUser.PlacementInfoShedDetails> getplacementshedinfo(String branchID) {
        ArrayList<BranchUser.PlacementInfoShedDetails> shedDetailsArrayList = new ArrayList<BranchUser.PlacementInfoShedDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getplacementshedinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.PlacementInfoShedDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.PlacementInfoShedDetails.class);
                shedDetails.setPlacementInfoLineDetails(getplacementlineinfo(branchID,shedDetails.getShedName()));
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    public ArrayList<BranchUser.PlacementInfoLineDetails> getplacementlineinfo(String branchID,String shedNo) {
        ArrayList<BranchUser.PlacementInfoLineDetails> shedDetailsArrayList = new ArrayList<BranchUser.PlacementInfoLineDetails>();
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
                BranchUser.PlacementInfoLineDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.PlacementInfoLineDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    public String getPlacementTolerance(String age) {
        try {
            Object result = entityManager
                    .createNativeQuery("SELECT SUG_MAI_GPPS_MOB_PKG.getPlacementTolerance(:age) FROM dual")
                    .setParameter("age", age)
                    .getSingleResult();
            return result != null ? result.toString() : "0";
        } catch (Exception e) {
            e.printStackTrace();
            return "0";
        }
    }

    @Override
    public ArrayList<BranchUser.DashboardDetails> getDashboardInfo(String branchID, String branchCode, String flockNumber) {
        //BranchUser.PlacementInfoDetails details = new BranchUser.PlacementInfoDetails();
        ArrayList<BranchUser.DashboardDetails> shedDetailsArrayList = new ArrayList<BranchUser.DashboardDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getdashboardinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, flockNumber);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.DashboardDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.DashboardDetails.class);
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        //details.setPlacementInfoShedDetails(getplacementshedinfo(branchID));
        //details.setCullsReasonDetails(getexcessshortagereason(branchID));
        return shedDetailsArrayList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String savePlacementInfoDetails(ArrayList<PlacementRequest> placementRequest1) {
        /*Object rawData = placementRequest;
        List<PlacementRequest> data1 = new ArrayList<>();
        //List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(placementRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                PlacementRequest details =
                        mapper.convertValue(item, PlacementRequest.class);
                data1.add(details);
            }
        }*/
        //SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!placementRequest1.isEmpty()) {

            for(PlacementRequest placementRequest:placementRequest1) {
                List<PlacementRequest.SugLineDetails> data = new ArrayList<>();
                data = placementRequest.getData();

                String branch_code = get_branch_code(placementRequest.getBranchID());
                assertPlacementLines(branch_code, placementRequest.getShedNo(), data);

                if (placementRequest.getRefTable() != null && "trans".equalsIgnoreCase(placementRequest.getRefTable().trim())) {
                    Long batchId = placementRequest.getBatchID() != null && !placementRequest.getBatchID().trim().isEmpty() ? Long.valueOf(placementRequest.getBatchID().trim()) : null;
                    Long branchId = placementRequest.getBranchID() != null && !placementRequest.getBranchID().trim().isEmpty() ? Long.valueOf(placementRequest.getBranchID().trim()) : null;
                    sugMaiGppsHousingLineRepositories.deleteExistingHousingLines(
                            placementRequest.getFlockID(),
                            batchId,
                            branchId,
                            placementRequest.getShedNo()
                    );
                    sugMaiGppsHousingShedRepositories.deleteExistingHousingSheds(
                            placementRequest.getFlockID(),
                            batchId,
                            branchId,
                            placementRequest.getShedNo()
                    );
                }

                if (!placementRequest.getTotalFemaleQty().isEmpty()) {
                    SugMaiGppsHousingShed sugMaiGppsHousingShed = new SugMaiGppsHousingShed();
                    sugMaiGppsHousingShed.setFLOCK_ID(placementRequest.getFlockID());
                    sugMaiGppsHousingShed.setTXN_DATE(new Date());
                    sugMaiGppsHousingShed.setFARM_CODE(branch_code);
                    sugMaiGppsHousingShed.setSHED_NO(placementRequest.getShedNo());
                    sugMaiGppsHousingShed.setSEX("F");
                    sugMaiGppsHousingShed.setOP_QTY(Long.valueOf(placementRequest.getTotalFemaleQty()));
                    sugMaiGppsHousingShed.setCREATED_BY(placementRequest.getUserCode());
                    sugMaiGppsHousingShed.setCREATION_DATE(new Date());
                    sugMaiGppsHousingShed.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                    sugMaiGppsHousingShed.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                    sugMaiGppsHousingShed.setREPORT_NUM(Long.valueOf(placementRequest.getReportNum()));
                    sugMaiGppsHousingShedRepositories.save(sugMaiGppsHousingShed);
                }
                if (!placementRequest.getTotalMaleQty().isEmpty()) {
                    SugMaiGppsHousingShed sugMaiGppsHousingShed = new SugMaiGppsHousingShed();
                    sugMaiGppsHousingShed.setFLOCK_ID(placementRequest.getFlockID());
                    sugMaiGppsHousingShed.setTXN_DATE(new Date());
                    sugMaiGppsHousingShed.setFARM_CODE(branch_code);
                    sugMaiGppsHousingShed.setSHED_NO(placementRequest.getShedNo());
                    sugMaiGppsHousingShed.setSEX("M");
                    sugMaiGppsHousingShed.setOP_QTY(Long.valueOf(placementRequest.getTotalMaleQty()));
                    sugMaiGppsHousingShed.setCREATED_BY(placementRequest.getUserCode());
                    sugMaiGppsHousingShed.setCREATION_DATE(new Date());
                    sugMaiGppsHousingShed.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                    sugMaiGppsHousingShed.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                    sugMaiGppsHousingShed.setREPORT_NUM(Long.valueOf(placementRequest.getReportNum()));
                    sugMaiGppsHousingShedRepositories.save(sugMaiGppsHousingShed);

                }
                for (PlacementRequest.SugLineDetails sugLineDetails : data) {
                    if (!sugLineDetails.getFemaleBirdsCount().isEmpty()) {
                        SugMaiGppsHousingLine maiGppsHousingLine = new SugMaiGppsHousingLine();
                        maiGppsHousingLine.setFLOCK_ID(placementRequest.getFlockID());
                        maiGppsHousingLine.setTXN_DATE(new Date());
                        maiGppsHousingLine.setFARM_CODE(branch_code);
                        maiGppsHousingLine.setSHED_NO(placementRequest.getShedNo());
                        maiGppsHousingLine.setSEX("F");
                        maiGppsHousingLine.setGRADE("3");
                        maiGppsHousingLine.setOP_QTY(Long.valueOf(sugLineDetails.getFemaleBirdsCount()));
                        maiGppsHousingLine.setLINE_NO(sugLineDetails.getLineNo());
                        maiGppsHousingLine.setCREATED_BY(placementRequest.getUserCode());
                        maiGppsHousingLine.setCREATION_DATE(new Date());
                        maiGppsHousingLine.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                        maiGppsHousingLine.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                        maiGppsHousingLine.setSIDE(sugLineDetails.getSide());
                        sugMaiGppsHousingLineRepositories.save(maiGppsHousingLine);
                        housingLineStockService.recordPlacement(maiGppsHousingLine);
                    }
                    if (!sugLineDetails.getMaleBirdsCount().isEmpty()) {
                        SugMaiGppsHousingLine maiGppsHousingLine = new SugMaiGppsHousingLine();
                        maiGppsHousingLine.setFLOCK_ID(placementRequest.getFlockID());
                        maiGppsHousingLine.setTXN_DATE(new Date());
                        maiGppsHousingLine.setFARM_CODE(branch_code);
                        maiGppsHousingLine.setSHED_NO(placementRequest.getShedNo());
                        maiGppsHousingLine.setSEX("M");
                        maiGppsHousingLine.setGRADE("3");
                        maiGppsHousingLine.setOP_QTY(Long.valueOf(sugLineDetails.getMaleBirdsCount()));
                        maiGppsHousingLine.setLINE_NO(sugLineDetails.getLineNo());
                        maiGppsHousingLine.setCREATED_BY(placementRequest.getUserCode());
                        maiGppsHousingLine.setCREATION_DATE(new Date());
                        maiGppsHousingLine.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                        maiGppsHousingLine.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                        maiGppsHousingLine.setSIDE(sugLineDetails.getSide());
                        sugMaiGppsHousingLineRepositories.save(maiGppsHousingLine);
                        housingLineStockService.recordPlacement(maiGppsHousingLine);
                    }
                }

                if ("trans".equals(placementRequest.getRefTable())) {
                    int shedAllocatedRows = sugMaiGppsHousingShedRepositories.updateentry(
                            placementRequest.getFlockID(),
                            placementRequest.getReportNum(),
                            branch_code);

                    if (shedAllocatedRows == 0) {
                        System.out.println("SHED_ALLOCATED update matched 0 rows for flock="
                                + placementRequest.getFlockID()
                                + ", reportNum=" + placementRequest.getReportNum()
                                + ", plantCode=" + branch_code);
                    }
                } else {
                    int shedAllocatedRows = sugMaiGppsHousingShedRepositories.updatePlacementEntry(
                            placementRequest.getFlockID(),
                            placementRequest.getReportNum(),
                            branch_code);

                    if (shedAllocatedRows == 0) {
                        System.out.println("SHED_ALLOCATED update matched 0 rows for flock="
                                + placementRequest.getFlockID()
                                + ", reportNum=" + placementRequest.getReportNum()
                                + ", plantCode=" + branch_code);
                    }
                }


            }
        }
        return "200";
    }

    @Override
    public ArrayList<BranchUser.HenWeekDetails> getHenweekinfo(String branchID,String shedNo) {
        ArrayList<BranchUser.HenWeekDetails> shedDetailsArrayList = new ArrayList<BranchUser.HenWeekDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getHenweekinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.HenWeekDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.HenWeekDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }
    @Override
    public ArrayList<BranchUser.FertilityDetails> getFertilityinfo(String branchID,String shedNo) {
        ArrayList<BranchUser.FertilityDetails> shedDetailsArrayList = new ArrayList<BranchUser.FertilityDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getFertilityinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.FertilityDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FertilityDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.HatchabilityDetails> getHatchabilityinfo(String branchID,String shedNo) {
        ArrayList<BranchUser.HatchabilityDetails> shedDetailsArrayList = new ArrayList<BranchUser.HatchabilityDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getHatchabilityinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.HatchabilityDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.HatchabilityDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.MortalityDetails> getMortalityinfo(String branchID,String shedNo) {
        ArrayList<BranchUser.MortalityDetails> shedDetailsArrayList = new ArrayList<BranchUser.MortalityDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getMortalityinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.MortalityDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.MortalityDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }
    @Override
    public ArrayList<BranchUser.FeedDetails> getFeedinfo(String branchID,String shedNo) {
        ArrayList<BranchUser.FeedDetails> shedDetailsArrayList = new ArrayList<BranchUser.FeedDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getfeedinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.FeedDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FeedDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }
    @Override
    public ArrayList<BranchUser.BodyWeightUniformity> getBodyWeightUniformity(String branchID,String shedNo) {
        ArrayList<BranchUser.BodyWeightUniformity> shedDetailsArrayList = new ArrayList<BranchUser.BodyWeightUniformity>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getuniformityinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.BodyWeightUniformity shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.BodyWeightUniformity.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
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

    public ArrayList<BranchUser.FarmFlockPreviousDetails> getFeedAllocationPreviousDetails(String branchID, String flock) {
        ArrayList<BranchUser.FarmFlockPreviousDetails> farmFlockPreviousDetailsArrayList = new ArrayList<>();
        try {
            ArrayList<BranchUser.FarmFlockPreviousBreakupDetails> allBreakupRows =
                    getFeedAllocationPreviousBreakupDetails(branchID, flock, null);
            if (allBreakupRows.isEmpty()) {
                return farmFlockPreviousDetailsArrayList;
            }

            LinkedHashMap<String, BranchUser.FarmFlockPreviousDetails> groupedByAge = new LinkedHashMap<>();
            for (BranchUser.FarmFlockPreviousBreakupDetails row : allBreakupRows) {
                if (row == null || row.getAge() == null || row.getAge().isBlank()) {
                    continue;
                }
                String ageKey = row.getAge().trim();
                BranchUser.FarmFlockPreviousDetails ageGroup = groupedByAge.computeIfAbsent(ageKey, age -> {
                    BranchUser.FarmFlockPreviousDetails header = new BranchUser.FarmFlockPreviousDetails();
                    header.setAge(age);
                    header.setDateFrom(row.getDateFrom());
                    header.setDateTo(row.getDateTo());
                    header.setGradeWiseDetails(new ArrayList<>());
                    return header;
                });
                if ((ageGroup.getDateFrom() == null || ageGroup.getDateFrom().isBlank())
                        && row.getDateFrom() != null && !row.getDateFrom().isBlank()) {
                    ageGroup.setDateFrom(row.getDateFrom());
                }
                if ((ageGroup.getDateTo() == null || ageGroup.getDateTo().isBlank())
                        && row.getDateTo() != null && !row.getDateTo().isBlank()) {
                    ageGroup.setDateTo(row.getDateTo());
                }
                ageGroup.getGradeWiseDetails().add(row);
            }

            farmFlockPreviousDetailsArrayList.addAll(groupedByAge.values());
            farmFlockPreviousDetailsArrayList.sort((a, b) -> {
                try {
                    return Integer.compare(
                            Integer.parseInt(b.getAge()),
                            Integer.parseInt(a.getAge()));
                } catch (NumberFormatException e) {
                    return b.getAge().compareTo(a.getAge());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        return farmFlockPreviousDetailsArrayList;
    }

    public ArrayList<BranchUser.FarmFlockPreviousBreakupDetails> getFeedAllocationPreviousBreakupDetails(String branchID,String flock,String age) {
        ArrayList<BranchUser.FarmFlockPreviousBreakupDetails> farmFlockPreviousBreakupDetailsArrayList = new ArrayList<BranchUser.FarmFlockPreviousBreakupDetails>();

        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getFeedAllocationBreakupDetails");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
//            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, flock);
//            storedProcedureQuery.setParameter(3, age);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.FarmFlockPreviousBreakupDetails farmFlockPreviousBreakupDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FarmFlockPreviousBreakupDetails.class);
                farmFlockPreviousBreakupDetailsArrayList.add(farmFlockPreviousBreakupDetails);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return farmFlockPreviousBreakupDetailsArrayList;
    }

    private static final String MASTER_VACCINE_MARKER = "MASTER_VACCINE|";

    @Override
    public Object saveMedicineScheduleDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/

        Object rawData = branchRequest.getData();
        List<BranchRequest.MedicineAllocationDetails> data = new ArrayList<>();

        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.MedicineAllocationDetails details =
                        mapper.convertValue(item, BranchRequest.MedicineAllocationDetails.class);
                data.add(details);
            }
        }


        int savedCount = 0;
        int skippedCount = 0;
        int failedCount = 0;
        int vaccineRequestCount = 0;
        int vaccineSkippedCount = 0;
        Map<String, SavedMasterVaccineRow> existingVaccineRows = loadSavedMasterVaccineRows(
                Long.valueOf(branchRequest.getBranchID()),
                new Date());
        String branchId = branchRequest.getBranchID();
        List<TransferPlace.MedicineVaccineDetails> vaccineMaster =
                loadMedicineVaccineItemsForMatch(branchId);
        List<String> unresolvedVaccineNames = new ArrayList<>();
        if (!data.isEmpty()) {
            for (BranchRequest.MedicineAllocationDetails medicineAllocationDetails : data) {
                boolean isMasterScheduleLine = medicineAllocationDetails.getVaccineName() != null
                        && !medicineAllocationDetails.getVaccineName().isBlank();
                boolean isVaccineLine = medicineAllocationDetails.getItemType() != null
                        && "VACCINE".equalsIgnoreCase(medicineAllocationDetails.getItemType().trim());
                if (isMasterScheduleLine || isVaccineLine) {
                    vaccineRequestCount++;
                }
                if (!isMasterScheduleLine
                        && isVaccineScheduleAlreadySaved(existingVaccineRows, medicineAllocationDetails)) {
                    skippedCount++;
                    if (isVaccineLine) {
                        vaccineSkippedCount++;
                    }
                    continue;
                }
                try {
                    String itemIdStr = medicineAllocationDetails.getItemId();
                    if (itemIdStr == null || itemIdStr.isBlank() || "0".equals(itemIdStr.trim())) {
                        Long resolvedItemId = resolveVaccineItemId(
                                branchId,
                                medicineAllocationDetails.getVaccineName(),
                                medicineAllocationDetails.getStrain(),
                                vaccineMaster);
                        if (resolvedItemId == null) {
                            failedCount++;
                            if (medicineAllocationDetails.getVaccineName() != null
                                    && !medicineAllocationDetails.getVaccineName().isBlank()) {
                                unresolvedVaccineNames.add(medicineAllocationDetails.getVaccineName().trim());
                            }
                            continue;
                        }
                        itemIdStr = String.valueOf(resolvedItemId);
                        medicineAllocationDetails.setItemId(itemIdStr);
                    }

                    List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(medicineAllocationDetails.getBatchID());
                    if (batchDTOS == null || batchDTOS.isEmpty()) {
                        failedCount++;
                        continue;
                    }
                    SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
                    String itemType = medicineAllocationDetails.getItemType();
                    TransferPlace.MedicineVaccineDetails matchedMaster =
                            findMasterInventoryItem(itemIdStr, vaccineMaster);
                    if (matchedMaster != null && matchedMaster.getItemType() != null) {
                        itemType = matchedMaster.getItemType().toUpperCase(Locale.ROOT).contains("VACCIN")
                                ? "VACCINE"
                                : "MEDICINE";
                    }
                    if (itemType == null || itemType.isBlank()) {
                        itemType = isMasterScheduleLine ? "VACCINE" : "MEDICINE";
                    } else if (itemType.toUpperCase(Locale.ROOT).contains("VACCIN")) {
                        itemType = "VACCINE";
                    }

                    List<String> shedsToSave = new ArrayList<>();
                    if (isMasterScheduleLine) {
                        shedsToSave.addAll(resolveHousingShedNos(
                                branchId,
                                medicineAllocationDetails.getFlockID(),
                                medicineAllocationDetails.getBatchID()));
                    }
                    if (shedsToSave.isEmpty()) {
                        String singleShed = resolveMedicineScheduleShedNo(
                                branchId, medicineAllocationDetails, gppsObservationBatchDTO);
                        if (singleShed != null && !singleShed.isBlank()) {
                            shedsToSave.add(singleShed);
                        }
                    }
                    if (shedsToSave.isEmpty()) {
                        failedCount++;
                        continue;
                    }

                    Date scheduleFrom;
                    Date scheduleTo;
                    if (isMasterScheduleLine) {
                        Date[] scheduleWindow = resolveMasterFarmScheduleWindow(
                                branchId,
                                medicineAllocationDetails,
                                shedsToSave.get(0));
                        scheduleFrom = scheduleWindow[0];
                        scheduleTo = scheduleWindow[1];
                    } else {
                        scheduleFrom = parseAllocationScheduleDate(medicineAllocationDetails.getStartDate());
                        scheduleTo = parseAllocationScheduleDate(medicineAllocationDetails.getEndDate());
                        if (scheduleFrom == null) {
                            scheduleFrom = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
                        }
                        if (scheduleTo == null) {
                            scheduleTo = scheduleFrom;
                        }
                    }
                    String preparedBy = medicineAllocationDetails.getPreparedBy();
                    if (isMasterScheduleLine) {
                        preparedBy = buildMasterVaccinePreparedByMarker(
                                medicineAllocationDetails.getVaccineName(),
                                medicineAllocationDetails.getStrain());
                    }

                    int lineSaved = 0;
                    for (String shedNo : shedsToSave) {
                        if (isMasterScheduleLine && masterVaccineExistsForShed(
                                Long.valueOf(branchId),
                                medicineAllocationDetails.getFlockID(),
                                preparedBy,
                                shedNo)) {
                            continue;
                        }
                        SugMaiGppsItemAllocation sugMaiGppsItemAllocation = new SugMaiGppsItemAllocation();
                        sugMaiGppsItemAllocation.setAGE(Long.valueOf(medicineAllocationDetails.getAge()));
                        sugMaiGppsItemAllocation.setFLOCK_ID(medicineAllocationDetails.getFlockID());
                        sugMaiGppsItemAllocation.setSHED_NO(shedNo);
                        sugMaiGppsItemAllocation.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                        sugMaiGppsItemAllocation.setITEM_TYPE(itemType);
                        sugMaiGppsItemAllocation.setITEM_ID(Long.valueOf(itemIdStr));
                        sugMaiGppsItemAllocation.setUOM(medicineAllocationDetails.getUom());
                        sugMaiGppsItemAllocation.setQTY(BigDecimal.valueOf(Double.parseDouble(medicineAllocationDetails.getQuantity())));
                        sugMaiGppsItemAllocation.setINTAKE_MODE(medicineAllocationDetails.getIntakeMode());
                        sugMaiGppsItemAllocation.setCREATED_BY(branchRequest.getUserCode());
                        sugMaiGppsItemAllocation.setCREATION_DATE(new Date());
                        sugMaiGppsItemAllocation.setDATE_FROM(scheduleFrom);
                        sugMaiGppsItemAllocation.setDATE_TO(scheduleTo);
                        sugMaiGppsItemAllocation.setBRANCH_ID(Long.valueOf(branchId));
                        sugMaiGppsItemAllocation.setPREPARED_BY(preparedBy);
                        sugMaiGppsItemAllocationRepositories.save(sugMaiGppsItemAllocation);
                        lineSaved++;
                        savedCount++;
                    }
                    if (lineSaved == 0) {
                        skippedCount++;
                        if (isMasterScheduleLine || isVaccineLine) {
                            vaccineSkippedCount++;
                        }
                    } else if (isMasterScheduleLine || isVaccineLine) {
                        existingVaccineRows.put(
                                resolveVaccineExistingKey(medicineAllocationDetails),
                                new SavedMasterVaccineRow(
                                        medicineAllocationDetails.getQuantity(),
                                        medicineAllocationDetails.getIntakeMode()));
                    }
                } catch (Exception ex) {
                    failedCount++;
                }
            }

        }

        if (savedCount == 0) {
            if (vaccineRequestCount > 0 && vaccineSkippedCount == vaccineRequestCount) {
                throw new IllegalArgumentException(
                        "All selected vaccines are already saved. Enter quantity only for Pending rows.");
            }
            if (failedCount > 0) {
                String namesHint = unresolvedVaccineNames.isEmpty()
                        ? ""
                        : " (e.g. " + String.join(", ", unresolvedVaccineNames) + ")";
                throw new IllegalArgumentException(
                        "Unable to match inventory item for one or more pending vaccines"
                                + namesHint
                                + ". Check medicine/vaccine master or stock setup.");
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("status", "200");
        result.put("savedCount", savedCount);
        result.put("skippedCount", skippedCount);
        result.put("failedCount", failedCount);
        return result;
    }

    private static final class SavedMasterVaccineRow {
        private final String qty;
        private final String intakeMode;

        private SavedMasterVaccineRow(String qty, String intakeMode) {
            this.qty = qty == null ? "" : qty;
            this.intakeMode = intakeMode == null ? "" : intakeMode;
        }
    }

    private String normalizeVaccineToken(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private String buildMasterVaccinePreparedByMarker(String vaccineName, String strain) {
        return MASTER_VACCINE_MARKER + normalizeVaccineToken(vaccineName) + "|" + normalizeVaccineToken(strain);
    }

    private String buildMasterVaccineLineKey(String flockId, String vaccineName, String strain) {
        return normalizeVaccineToken(flockId) + "|VACCINE|"
                + normalizeVaccineToken(vaccineName) + "|"
                + normalizeVaccineToken(strain);
    }

    private String buildMasterVaccineSavedKey(String flockId, String itemId) {
        return normalizeVaccineToken(flockId) + "|ITEM|" + (itemId == null ? "" : itemId.trim());
    }

    private String resolveVaccineExistingKey(BranchRequest.MedicineAllocationDetails details) {
        if (details.getVaccineName() != null && !details.getVaccineName().isBlank()) {
            return buildMasterVaccineLineKey(details.getFlockID(), details.getVaccineName(), details.getStrain());
        }
        return buildMasterVaccineSavedKey(details.getFlockID(), details.getItemId());
    }

    private Map<String, SavedMasterVaccineRow> loadSavedMasterVaccineRows(Long branchId, Date scheduleDate) {
        Map<String, SavedMasterVaccineRow> savedRows = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "SELECT a.FLOCK_ID, a.ITEM_ID, a.QTY, a.INTAKE_MODE, a.PREPARED_BY "
                                    + "FROM SUG.SUG_MAI_GPPS_ITEM_ALLOCATION a "
                                    + "WHERE a.BRANCH_ID = :branchId "
                                    + "AND (UPPER(a.ITEM_TYPE) IN ('VACCINE', 'VACCINES', 'MEDICINE', 'MEDICINES') "
                                    + "OR a.PREPARED_BY LIKE 'MASTER_VACCINE|%') "
                                    + "AND (a.PREPARED_BY LIKE 'MASTER_VACCINE|%' "
                                    + "OR (TRUNC(a.DATE_FROM) <= TRUNC(:scheduleDate) "
                                    + "AND TRUNC(NVL(a.DATE_TO, :scheduleDate)) >= TRUNC(:scheduleDate)))")
                    .setParameter("branchId", branchId)
                    .setParameter("scheduleDate", scheduleDate)
                    .getResultList();
            for (Object[] row : rows) {
                if (row[0] == null || row[1] == null) {
                    continue;
                }
                String flock = row[0].toString();
                String itemId = row[1].toString();
                String qty = row[2] == null ? "" : row[2].toString();
                String intakeMode = row[3] == null ? "" : row[3].toString();
                String preparedBy = row[4] == null ? "" : row[4].toString();
                SavedMasterVaccineRow savedRow = new SavedMasterVaccineRow(qty, intakeMode);
                String lineKey = parseMasterVaccineLineKey(flock, preparedBy);
                if (lineKey != null) {
                    savedRows.put(lineKey, savedRow);
                } else {
                    savedRows.put(buildMasterVaccineSavedKey(flock, itemId), savedRow);
                }
            }
        } catch (Exception ignored) {
        }
        return savedRows;
    }

    private String parseMasterVaccineLineKey(String flockId, String preparedBy) {
        if (preparedBy == null || !preparedBy.startsWith(MASTER_VACCINE_MARKER)) {
            return null;
        }
        String[] parts = preparedBy.split("\\|", 3);
        if (parts.length < 3) {
            return null;
        }
        String vaccine = parts[1];
        String strain = parts.length > 2 ? parts[2] : "";
        return buildMasterVaccineLineKey(flockId, vaccine, strain);
    }

    private boolean isVaccineScheduleAlreadySaved(
            Map<String, SavedMasterVaccineRow> existingVaccineRows,
            BranchRequest.MedicineAllocationDetails details) {
        if (details == null || details.getFlockID() == null) {
            return false;
        }
        if (details.getVaccineName() != null && !details.getVaccineName().isBlank()) {
            return existingVaccineRows.containsKey(resolveVaccineExistingKey(details));
        }
        if (details.getItemType() == null || !"VACCINE".equalsIgnoreCase(details.getItemType().trim())) {
            return false;
        }
        return existingVaccineRows.containsKey(resolveVaccineExistingKey(details));
    }

    private void enrichVaccineScheduleSavedStatus(String branchID, ArrayList<BranchUser.FarmFlockVaccineDetails> flocks) {
        if (flocks == null || flocks.isEmpty()) {
            return;
        }
        Date today = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        Map<String, SavedMasterVaccineRow> savedRows =
                loadSavedMasterVaccineRows(Long.valueOf(branchID), today);
        List<TransferPlace.MedicineVaccineDetails> vaccineMaster = loadMedicineVaccineItemsForMatch(branchID);
        for (BranchUser.FarmFlockVaccineDetails flock : flocks) {
            if (flock.getVaccineDetails() == null) {
                continue;
            }
            for (BranchUser.VaccineDetails vaccineDetails : flock.getVaccineDetails()) {
                Long itemId = resolveVaccineItemId(
                        branchID, vaccineDetails.getVaccine(), vaccineDetails.getStrain(), vaccineMaster);
                if (itemId != null) {
                    vaccineDetails.setItemId(String.valueOf(itemId));
                }
                if (flock.getFlock() == null) {
                    vaccineDetails.setScheduleSaved("N");
                    continue;
                }
                SavedMasterVaccineRow saved = savedRows.get(
                        buildMasterVaccineLineKey(flock.getFlock(), vaccineDetails.getVaccine(), vaccineDetails.getStrain()));
                if (saved == null && itemId != null) {
                    saved = savedRows.get(buildMasterVaccineSavedKey(flock.getFlock(), String.valueOf(itemId)));
                }
                if (saved != null) {
                    vaccineDetails.setScheduleSaved("Y");
                    vaccineDetails.setSavedQty(saved.qty);
                    vaccineDetails.setSavedIntakeMode(saved.intakeMode);
                } else {
                    vaccineDetails.setScheduleSaved("N");
                }
            }
        }
    }

    private List<TransferPlace.MedicineVaccineDetails> loadMedicineVaccineMaster(String branchID) {
        ArrayList<TransferPlace.MedicineVaccineDetails> medicineVaccineDetailsArrayList = new ArrayList<>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getmedivaccinemaster");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
            while (resultSet.next()) {
                TransferPlace.MedicineVaccineDetails medicineVaccineDetails =
                        ResultSetMapper.mapResultSetToObject(resultSet, TransferPlace.MedicineVaccineDetails.class);
                medicineVaccineDetailsArrayList.add(medicineVaccineDetails);
            }
        } catch (Exception ignored) {
        }
        return medicineVaccineDetailsArrayList;
    }

    private List<TransferPlace.MedicineVaccineDetails> loadMedicineVaccineCatalogItems(String branchID) {
        List<TransferPlace.MedicineVaccineDetails> items = new ArrayList<>();
        appendMedicineVaccineCatalogRows(items, branchID, "VACCINES", CATALOG_VACCINE_ITEMS_SQL);
        appendMedicineVaccineCatalogRows(items, branchID, "MEDICINE", CATALOG_MEDICINE_ITEMS_SQL);
        return items;
    }

    private static final String CATALOG_VACCINE_ITEMS_SQL =
            "SELECT DISTINCT a.inventory_item_id, a.segment1, a.description, a.primary_uom_code "
                    + "FROM mtl_system_items_b a, mtl_item_categories c, mtl_categories d "
                    + "WHERE c.inventory_item_id = a.inventory_item_id "
                    + "AND c.organization_id = a.organization_id "
                    + "AND c.category_set_id = 1 "
                    + "AND d.category_id = c.category_id "
                    + "AND a.organization_id = :branchId "
                    + "AND d.segment1 IN ( "
                    + "SELECT flv.lookup_code FROM fnd_lookup_values flv "
                    + "WHERE flv.LOOKUP_TYPE = 'SUG_BREEDER_ITEM_CATEGORY' "
                    + "AND flv.description IN ('V') "
                    + "AND flv.enabled_flag = 'Y' "
                    + "AND TRUNC(SYSDATE) BETWEEN flv.start_date_active AND NVL(flv.end_date_active, SYSDATE)) "
                    + "AND TRUNC(d.disable_date) IS NULL";

    private static final String CATALOG_MEDICINE_ITEMS_SQL =
            "SELECT DISTINCT a.inventory_item_id, a.segment1, a.description, a.primary_uom_code "
                    + "FROM mtl_system_items_b a, mtl_item_categories b, mtl_categories c "
                    + "WHERE b.inventory_item_id = a.inventory_item_id "
                    + "AND b.organization_id = a.organization_id "
                    + "AND b.category_set_id = 1 "
                    + "AND c.category_id = b.category_id "
                    + "AND a.organization_id = :branchId "
                    + "AND (c.SEGMENT1 IN ( "
                    + "SELECT flv.lookup_code FROM fnd_lookup_values flv "
                    + "WHERE flv.LOOKUP_TYPE = 'SUG_BREEDER_ITEM_CATEGORY' "
                    + "AND flv.description = 'M' "
                    + "AND flv.enabled_flag = 'Y' "
                    + "AND TRUNC(SYSDATE) BETWEEN flv.start_date_active AND NVL(flv.end_date_active, SYSDATE)) "
                    + "OR a.segment1 IN ( "
                    + "SELECT sa.meaning FROM fnd_lookup_values sa "
                    + "WHERE sa.lookup_type = 'SUG_GPPS_MEDICIN_ADDL_ITEMS' "
                    + "AND sa.enabled_flag = 'Y' "
                    + "AND sa.tag = 'MEDICIN' "
                    + "AND SYSDATE BETWEEN sa.start_date_active AND NVL(sa.end_date_active, SYSDATE + 1))) "
                    + "AND c.disable_date IS NULL";

    private void appendMedicineVaccineCatalogRows(
            List<TransferPlace.MedicineVaccineDetails> target,
            String branchID,
            String itemType,
            String sql) {
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(sql)
                    .setParameter("branchId", Long.valueOf(branchID))
                    .getResultList();
            for (Object[] row : rows) {
                TransferPlace.MedicineVaccineDetails item = new TransferPlace.MedicineVaccineDetails();
                item.setItemType(itemType);
                item.setInventoryItemId(row[0] == null ? 0L : ((Number) row[0]).longValue());
                item.setItemCode(row[1] == null ? "" : row[1].toString());
                item.setItemDescription(row[2] == null ? "" : row[2].toString());
                item.setPrimaryUomCode(row[3] == null ? "" : row[3].toString());
                if (item.getInventoryItemId() > 0) {
                    target.add(item);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private List<TransferPlace.MedicineVaccineDetails> loadMedicineVaccineItemsForMatch(String branchID) {
        Map<Long, TransferPlace.MedicineVaccineDetails> byItemId = new LinkedHashMap<>();
        for (TransferPlace.MedicineVaccineDetails item : loadMedicineVaccineCatalogItems(branchID)) {
            byItemId.put(item.getInventoryItemId(), item);
        }
        for (TransferPlace.MedicineVaccineDetails item : loadMedicineVaccineMaster(branchID)) {
            byItemId.putIfAbsent(item.getInventoryItemId(), item);
        }
        return new ArrayList<>(byItemId.values());
    }

    private String normalizeMasterScheduleName(String value) {
        if (value == null) {
            return "";
        }
        return value.toUpperCase(Locale.ROOT).replace('+', ' ').replaceAll("[^A-Z0-9]", " ").replaceAll("\\s+", " ").trim();
    }

    private int masterScheduleMatchScore(String term, String desc, String code) {
        if (term.isEmpty()) {
            return 0;
        }
        if (desc.contains(term) || term.contains(desc)) {
            return term.length() + 12;
        }
        if (code.contains(term) || term.contains(code)) {
            return term.length() + 10;
        }
        String[] tokens = term.split(" ");
        int hits = 0;
        for (String token : tokens) {
            if (token.length() < 2) {
                continue;
            }
            if (desc.contains(token) || code.contains(token)) {
                hits++;
            }
        }
        return hits == tokens.length ? hits * 6 : 0;
    }

    private boolean isMasterInventoryType(String itemType) {
        if (itemType == null) {
            return false;
        }
        String normalized = itemType.toUpperCase(Locale.ROOT);
        return normalized.contains("VACCIN") || normalized.contains("MEDICIN");
    }

    private TransferPlace.MedicineVaccineDetails findMasterInventoryItem(
            String itemId, List<TransferPlace.MedicineVaccineDetails> vaccineMaster) {
        if (itemId == null || vaccineMaster == null) {
            return null;
        }
        for (TransferPlace.MedicineVaccineDetails item : vaccineMaster) {
            if (item.getInventoryItemId() > 0 && itemId.equals(String.valueOf(item.getInventoryItemId()))) {
                return item;
            }
        }
        return null;
    }

    private Long resolveVaccineItemId(
            String branchID,
            String vaccineName,
            String strain,
            List<TransferPlace.MedicineVaccineDetails> vaccineMaster) {
        Long itemId = resolveInventoryItemIdByName(vaccineName, vaccineMaster);
        if (itemId != null) {
            return itemId;
        }
        itemId = resolveInventoryItemIdByName(strain, vaccineMaster);
        if (itemId != null) {
            return itemId;
        }
        if (vaccineName != null && strain != null) {
            itemId = resolveInventoryItemIdByName(vaccineName + " " + strain, vaccineMaster);
            if (itemId != null) {
                return itemId;
            }
        }
        itemId = lookupInventoryItemIdByCodeOrDescription(branchID, vaccineName);
        if (itemId != null) {
            return itemId;
        }
        return lookupInventoryItemIdByCodeOrDescription(branchID, strain);
    }

    private Long lookupInventoryItemIdByCodeOrDescription(String branchID, String term) {
        if (branchID == null || branchID.isBlank() || term == null || term.isBlank()) {
            return null;
        }
        String trimmed = term.trim();
        try {
            @SuppressWarnings("unchecked")
            List<Object> rows = entityManager.createNativeQuery(
                            "SELECT inventory_item_id FROM ( "
                                    + "SELECT a.inventory_item_id, "
                                    + "CASE WHEN UPPER(a.segment1) = UPPER(:term) THEN 1 "
                                    + "WHEN UPPER(REPLACE(a.segment1,'+',' ')) = UPPER(REPLACE(:term,'+',' ')) THEN 2 "
                                    + "WHEN UPPER(a.description) = UPPER(:term) THEN 3 "
                                    + "ELSE 9 END AS match_rank "
                                    + "FROM mtl_system_items_b a "
                                    + "WHERE a.organization_id = :branchId "
                                    + "AND (UPPER(a.segment1) = UPPER(:term) "
                                    + "OR UPPER(REPLACE(a.segment1,'+',' ')) = UPPER(REPLACE(:term,'+',' ')) "
                                    + "OR UPPER(a.description) LIKE '%' || UPPER(:term) || '%' "
                                    + "OR UPPER(REPLACE(a.description,'+',' ')) LIKE '%' || UPPER(REPLACE(:term,'+',' ')) || '%') "
                                    + "ORDER BY match_rank) WHERE ROWNUM = 1")
                    .setParameter("branchId", Long.valueOf(branchID))
                    .setParameter("term", trimmed)
                    .getResultList();
            if (!rows.isEmpty() && rows.get(0) != null) {
                return ((Number) rows.get(0)).longValue();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Long resolveInventoryItemIdByName(String name, List<TransferPlace.MedicineVaccineDetails> vaccineMaster) {
        if (name == null || name.isBlank() || vaccineMaster == null) {
            return null;
        }
        String lowerName = name.toLowerCase(Locale.ROOT).trim();
        String normalizedName = normalizeMasterScheduleName(name);

        for (TransferPlace.MedicineVaccineDetails item : vaccineMaster) {
            if (!isMasterInventoryType(item.getItemType())) {
                continue;
            }
            String desc = item.getItemDescription() == null ? "" : item.getItemDescription().toLowerCase(Locale.ROOT).trim();
            String code = item.getItemCode() == null ? "" : item.getItemCode().toLowerCase(Locale.ROOT).trim();
            String descNorm = normalizeMasterScheduleName(item.getItemDescription());
            String codeNorm = normalizeMasterScheduleName(item.getItemCode());
            if (desc.equals(lowerName) || code.equals(lowerName)
                    || (!normalizedName.isEmpty() && (descNorm.equals(normalizedName) || codeNorm.equals(normalizedName)))) {
                return item.getInventoryItemId();
            }
        }

        Long bestItemId = null;
        int bestScore = 0;
        for (TransferPlace.MedicineVaccineDetails item : vaccineMaster) {
            if (!isMasterInventoryType(item.getItemType())) {
                continue;
            }
            String descNorm = normalizeMasterScheduleName(item.getItemDescription());
            String codeNorm = normalizeMasterScheduleName(item.getItemCode());
            int score = Math.max(
                    masterScheduleMatchScore(normalizedName, descNorm, codeNorm),
                    masterScheduleMatchScore(normalizeMasterScheduleName(lowerName), descNorm, codeNorm));
            if (score > bestScore) {
                bestScore = score;
                bestItemId = item.getInventoryItemId();
            }
        }
        return bestScore >= 6 ? bestItemId : null;
    }

    @Override
    public ArrayList<BranchUser.MedicineScheduleDetails> getMedicineScheduleDetails(String branchID,String flock) {
        ArrayList<BranchUser.MedicineScheduleDetails> medicineScheduleDetailsArrayList = new ArrayList<BranchUser.MedicineScheduleDetails>();

        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getmedicinescheduledetails");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, flock);

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.MedicineScheduleDetails medicineScheduleDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.MedicineScheduleDetails.class);
                medicineScheduleDetailsArrayList.add(medicineScheduleDetails);

            }
        } catch (Exception e) {

        }
        return medicineScheduleDetailsArrayList;
    }

    @Override
    public String saveFarmLogDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/

        Object rawData = branchRequest.getData();
        List<BranchRequest.FarmLogDetails> data = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.FarmLogDetails details =
                        mapper.convertValue(item, BranchRequest.FarmLogDetails.class);
                data.add(details);
            }
        }
       // SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);

        if (!data.isEmpty()) {
            for (BranchRequest.FarmLogDetails farmLogDetails : data) {
                SugMaiGppsFarmLog sugMaiGppsFarmLog = new SugMaiGppsFarmLog();
               // sugMaiGppsItemAllocation.setAGE(Long.valueOf(branchRequest.getAge()));
                //sugMaiGppsItemAllocation.setFLOCK_ID(branchRequest.getFlockID());
                //sugMaiGppsItemAllocation.setSHED_NO(branchRequest.getShedNo());
                //sugMaiGppsItemAllocation.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                sugMaiGppsFarmLog.setITEM_TYPE(farmLogDetails.getItemType());
               // sugMaiGppsItemAllocation.setITEM_ID(Long.valueOf(medicineAllocationDetails.getItemId()));
                if(farmLogDetails.getUom() != null && !farmLogDetails.getUom().isEmpty()) {
                    sugMaiGppsFarmLog.setUOM(farmLogDetails.getUom());
                }
                if(farmLogDetails.getTotal() != null && !farmLogDetails.getTotal().isEmpty()) {
                    sugMaiGppsFarmLog.setQTY(BigDecimal.valueOf(Double.valueOf(farmLogDetails.getTotal())));
                }
                if(farmLogDetails.getOpening() != null && !farmLogDetails.getOpening().isEmpty()) {
                    sugMaiGppsFarmLog.setOPENING_QTY(BigDecimal.valueOf(Double.valueOf(farmLogDetails.getOpening())));
                }
                if(farmLogDetails.getClosing() != null && !farmLogDetails.getClosing().isEmpty()) {
                    sugMaiGppsFarmLog.setCLOSING_QTY(BigDecimal.valueOf(Double.valueOf(farmLogDetails.getClosing())));
                }
                if(farmLogDetails.getMaleCount() != null && !farmLogDetails.getMaleCount().isEmpty()) {
                    sugMaiGppsFarmLog.setMALE_COUNT(Long.valueOf(farmLogDetails.getMaleCount()));
                }
                if(farmLogDetails.getFemaleCount() != null && !farmLogDetails.getFemaleCount().isEmpty()) {
                    sugMaiGppsFarmLog.setFEMALE_COUNT(Long.valueOf(farmLogDetails.getFemaleCount()));
                }



                sugMaiGppsFarmLog.setCREATED_BY(branchRequest.getUserCode());
                sugMaiGppsFarmLog.setCREATION_DATE(new Date());


                sugMaiGppsFarmLog.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
               // sugMaiGppsFarmLog.setPREPARED_BY(branchRequest.getPreparedBy());
                sugMaiGppsFarmLogRepositories.save(sugMaiGppsFarmLog);
            }

        }

        return "200";
    }

    @Override
    public ArrayList<BranchUser.FarmLogPreviousDetails> getFarmLogPreviousDetails(String branchID, String flockID) {
        ArrayList<BranchUser.FarmLogPreviousDetails> farmLogPreviousDetailsArrayList = new ArrayList<BranchUser.FarmLogPreviousDetails>();

        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getFarmLogPreviousDetails");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);

            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);


            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.FarmLogPreviousDetails farmLogPreviousDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FarmLogPreviousDetails.class);
                farmLogPreviousDetailsArrayList.add(farmLogPreviousDetails);

            }
        } catch (Exception e) {

        }
        return farmLogPreviousDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.SanitizationReasonDetails> getSanitizationReasonsDetails(String branchID) {
        ArrayList<BranchUser.SanitizationReasonDetails> shedDetailsArrayList = new ArrayList<BranchUser.SanitizationReasonDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getSanitization");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.SanitizationReasonDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.SanitizationReasonDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public String saveSanitizationDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/

        Object rawData = branchRequest.getData();
        List<BranchRequest.SanitizationEntryDetails> data = new ArrayList<>();

        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SanitizationEntryDetails details =
                        mapper.convertValue(item, BranchRequest.SanitizationEntryDetails.class);
                data.add(details);
            }
        }

        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!data.isEmpty()) {
            for (BranchRequest.SanitizationEntryDetails sanitizationEntryDetails : data) {


                SugMaiGppsItemConsumption sugMaiGppsItemConsumption = new SugMaiGppsItemConsumption();
                sugMaiGppsItemConsumption.setDEVICE_ID(123456);
                sugMaiGppsItemConsumption.setTRANS_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                sugMaiGppsItemConsumption.setTRANS_TYPE(sanitizationEntryDetails.getItemType());
                //sugMaiGppsItemConsumption.setINVENTORY_ITEM_ID(0);
                sugMaiGppsItemConsumption.setINVENTORY_ITEM_CODE(sanitizationEntryDetails.getItemCode());
                sugMaiGppsItemConsumption.setITEM_DESCRIPTION(sanitizationEntryDetails.getItemName());
                sugMaiGppsItemConsumption.setSTK_QTY(0);
                sugMaiGppsItemConsumption.setUOM(sanitizationEntryDetails.getUom());
                sugMaiGppsItemConsumption.setPOSTED_FLAG("N");
                sugMaiGppsItemConsumption.setFOR_LTR_WATER(parseOptionalDouble(sanitizationEntryDetails.getForLtrWater()));
                sugMaiGppsItemConsumption.setINVENTORY_LOCATION_ID(Long.parseLong(String.valueOf(get_inventory_loc_id(gppsObservationBatchDTO.getLOCATION_CODE(),branchRequest.getBranchID()))));
              //  sugMaiGppsItemConsumption.setc(branchRequest.getUserCode());
                sugMaiGppsItemConsumption.setCREATION_DATE(new Date());
                sugMaiGppsItemConsumption.setENTRY_CREATION_DATE(new Date());
              //  sugMaiGppsItemAllocation.setDATE_FROM(convertToDate(medicineAllocationDetails.getStartDate()));
               // sugMaiGppsItemAllocation.setDATE_TO(convertToDate(medicineAllocationDetails.getEndDate()));
                sugMaiGppsItemConsumption.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
                sugMaiGppsItemConsumption.setISSUED_BY(branchRequest.getUserCode());
                sugMaiGppsItemConsumptionRepository.save(sugMaiGppsItemConsumption);
                try {

                    Thread.sleep(2000); // 2 seconds delay

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    throw new RuntimeException("Thread interrupted", e);

                }
            }


            SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
            maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
            maiGppsConsumptions.setFLOCK_ID(branchRequest.getFlockID());
            maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

            // maiGppsConsumptions.setQTY(Long.valueOf(sugCullingDetails.getMaleBirdsCount()));
            //maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getMaleBirdsWeight())));
            maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
           // maiGppsConsumptions.setREMARKS(data.getRemarks());
           // maiGppsConsumptions.setLIGTHING_START_HRS(data.getLightStartTime());
           // maiGppsConsumptions.setLIGTHING_END_HRS(data.getLightEndTime());
           // maiGppsConsumptions.setSANITIZATION_START_HRS(data.getSanitizationStartTime());
          //  maiGppsConsumptions.setSANITIZATION_END_HRS(data.getSanitizationEndTime());
            maiGppsConsumptions.setPH_LEVEL(parseOptionalDouble(branchRequest.getPhLevel()));
            maiGppsConsumptions.setPM_LEVEL(parseOptionalDouble(branchRequest.getPmLevel()));
            maiGppsConsumptions.setCREATION_DATE(new Date());
            maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(), fromdateFormat1));
            maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
            maiGppsConsumptions.setTXN_TYPE("WATER_SANITIZER");
            if (branchRequest.getLatitude() != null && !branchRequest.getLatitude().isBlank()) {
                maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
            }
            if (branchRequest.getLongitude() != null && !branchRequest.getLongitude().isBlank()) {
                maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
            }
            sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);

        }

        return "200";
    }

    public BigDecimal get_inventory_loc_id(String shedNo,String branchId)
    {
        BigDecimal count;
        System.out.println("shedNo :"+shedNo);
        System.out.println("branchId :"+branchId);
        try {
            count = (BigDecimal) entityManager.createNativeQuery("select t.INVENTORY_LOCATION_ID from mtl_item_locations t where t.segment1=?1 and t.ORGANIZATION_ID=?2")
                    .setParameter(1, shedNo)
                    .setParameter(2, branchId)
                    .getSingleResult();
        }
        catch (Exception e)
        {
            System.out.println(e.getMessage());
            count =BigDecimal.valueOf(0);
        }
        return count;

    }
    @Override
    public String saveEggWeightDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/

        Object rawData = branchRequest.getData();
        List<BranchRequest.EggWeightReadingDetails> data = new ArrayList<>();

        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.EggWeightReadingDetails details =
                        mapper.convertValue(item, BranchRequest.EggWeightReadingDetails.class);
                data.add(details);
            }
        }


        if (!data.isEmpty()) {
            for (BranchRequest.EggWeightReadingDetails eggWeightReadingDetails : data) {
                List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(eggWeightReadingDetails.getBatchID());
                SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
                SugMaiGppsEggWeightReading sugMaiGppsEggWeightReading = new SugMaiGppsEggWeightReading();
                sugMaiGppsEggWeightReading.setTRANSACTION_DATE(getTxnDateString(eggWeightReadingDetails.getTransDate(),fromdateFormat1));
                sugMaiGppsEggWeightReading.setBRANCH_NAME(get_branch_name(branchRequest.getBranchID()));
                sugMaiGppsEggWeightReading.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
                sugMaiGppsEggWeightReading.setBATCHID(Long.parseLong(eggWeightReadingDetails.getBatchID()));
                sugMaiGppsEggWeightReading.setFLOCK(eggWeightReadingDetails.getFlockID());
                sugMaiGppsEggWeightReading.setNUMBEROFEGG(Long.parseLong(eggWeightReadingDetails.getNoOfEgg()));
                sugMaiGppsEggWeightReading.setEMPTY_TRAY(Long.parseLong(eggWeightReadingDetails.getEmptyTray()));
                sugMaiGppsEggWeightReading.setTOTALEGG_TRAY(Long.parseLong(eggWeightReadingDetails.getTotalTray()));
                sugMaiGppsEggWeightReading.setNET_EGGWEIGHT(Double.parseDouble(eggWeightReadingDetails.getNetEggWeight()));
                sugMaiGppsEggWeightReading.setPOSTED_FLAG("N");
                sugMaiGppsEggWeightReading.setAVERAGE_EGGWEIGHT(Double.parseDouble(eggWeightReadingDetails.getAverageEggWeight()));
               // sugMaiGppsEggWeightReading.setINVENTORY_LOCATION_ID(Long.parseLong(String.valueOf(get_inventory_loc_id(gppsObservationBatchDTO.getLOCATION_CODE(),branchRequest.getBranchID()))));
                //  sugMaiGppsItemConsumption.setc(branchRequest.getUserCode());
                sugMaiGppsEggWeightReading.setCREATION_DATE(new Date());
                //  sugMaiGppsItemAllocation.setDATE_FROM(convertToDate(medicineAllocationDetails.getStartDate()));
                // sugMaiGppsItemAllocation.setDATE_TO(convertToDate(medicineAllocationDetails.getEndDate()));


                sugMaiGppsEggWeightReadingRepositories.save(sugMaiGppsEggWeightReading);
            }

        }

        return "200";
    }
    private Date getTxnDateString(String ipdate, String toformate) {
        DateFormat formatter;
        Date date = null;
        try {
            formatter = new SimpleDateFormat(toformate);
            date = formatter.parse(ipdate);

        } catch (ParseException ex) {
            System.out.println(ex.getMessage());

        }
        return date;
    }

    public String get_branch_name(String branchId)
    {
        String count ="0";
        try {
            count = (String) entityManager.createNativeQuery("select a.branch_name from sug_organization_mv a where a.branch_id=?1")
                    .setParameter(1, branchId)
                    .getSingleResult();
        }
        catch (Exception e)
        {
            count ="-";
        }
        return count;

    }
    private void assertPlacementLines(String farmCode, String shedNo, List<PlacementRequest.SugLineDetails> lines) {
        if (lines == null) {
            return;
        }
        java.util.Map<String, long[]> totals = new java.util.LinkedHashMap<>();
        for (PlacementRequest.SugLineDetails line : lines) {
            String key = (line.getLineNo() == null ? "" : line.getLineNo()) + "|" + (line.getSide() == null ? "" : line.getSide());
            long[] qty = totals.computeIfAbsent(key, ignored -> new long[]{0L, 0L});
            if (line.getFemaleBirdsCount() != null && !line.getFemaleBirdsCount().isEmpty()) {
                qty[0] += Long.parseLong(line.getFemaleBirdsCount());
            }
            if (line.getMaleBirdsCount() != null && !line.getMaleBirdsCount().isEmpty()) {
                qty[1] += Long.parseLong(line.getMaleBirdsCount());
            }
            housingLineStockService.assertPlacementQty(farmCode, shedNo, line.getLineNo(), line.getSide(), qty[0], qty[1]);
        }
    }

    public String get_branch_code(String branchId)
    {
        String count ="0";
        try {
            count = (String) entityManager.createNativeQuery("select a.branch_code from sug_organization_mv a where a.branch_id=?1")
                    .setParameter(1, branchId)
                    .getSingleResult();
        }
        catch (Exception e)
        {
            count ="-";
        }
        return count;

    }
    @Override
    public String saveCloseEntryDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        BranchRequest.SugCloseDetails data = new BranchRequest.SugCloseDetails();
        List<SugGppsObservationBatchDTO> batchDTOS = new ArrayList<>();
        if (branchRequest.getBatchID() != null && !branchRequest.getBatchID().isEmpty()
                && !"null".equalsIgnoreCase(branchRequest.getBatchID())) {
            try {
                batchDTOS = getBatchDetails(branchRequest.getBatchID());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        /*if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugFeedAllocationDetails details =
                        mapper.convertValue(item, BranchRequest.SugFeedAllocationDetails.class);
                data.add(details);
            }
        }*/
        if (rawData != null) {
            data = mapper.convertValue(rawData, BranchRequest.SugCloseDetails.class);
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO;
        if (batchDTOS == null || batchDTOS.isEmpty()) {
            gppsObservationBatchDTO = new SugGppsObservationBatchDTO(
                    branchRequest.getFlockID(),
                    branchRequest.getShedNo(),
                    null,
                    null,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO);
        } else {
            gppsObservationBatchDTO = batchDTOS.get(0);
        }
        if (gppsObservationBatchDTO.getFLOCK_NO() == null || gppsObservationBatchDTO.getFLOCK_NO().isEmpty()) {
            gppsObservationBatchDTO.setFLOCK_NO(branchRequest.getFlockID());
        }

            SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
            maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
            maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
             maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

            if (branchRequest.getBatchID() != null && !branchRequest.getBatchID().isEmpty()) {
                try {
                    maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                } catch (NumberFormatException ignored) {
                }
            }
            maiGppsConsumptions.setCREATION_DATE(new Date());
            if (branchRequest.getLatitude() != null && !branchRequest.getLatitude().isEmpty()) {
                try {
                    maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
                } catch (NumberFormatException ignored) {
                }
            }
            if (branchRequest.getLongitude() != null && !branchRequest.getLongitude().isEmpty()) {
                try {
                    maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
                } catch (NumberFormatException ignored) {
                }
            }
            maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
            if (branchRequest.getBranchID() != null && !branchRequest.getBranchID().isEmpty()) {
                try {
                    maiGppsConsumptions.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
                } catch (NumberFormatException ignored) {
                }
            }
        Date txnDate = getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1);
        if (txnDate == null) {
            txnDate = new Date();
        }
        maiGppsConsumptions.setTXN_DATE(txnDate);
            maiGppsConsumptions.setTXN_TYPE("DAY_CLOSE");
            maiGppsConsumptions.setSTATUS("N");
//            long flockAge = getFlockShedAge(gppsObservationBatchDTO.getFLOCK_NO(), branchRequest.getShedNo(), branchRequest);
            maiGppsConsumptions.setAGE(Long.parseLong(branchRequest.getAge()));
            SugMaiGppsConsumptions savedDayClose = sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
/*
            try {
                postSavedDayCloseToDailyEntry(savedDayClose, branchRequest, gppsObservationBatchDTO, txnDate, flockAge);
            } catch (Exception e) {
                e.printStackTrace();
                return "DAY_CLOSE saved but daily entry was not posted: " + rootCauseMessage(e);
            }
*/

        return "200";
    }

    @Override
    public String postTodaySavedDayCloseEntries() {
        List<SugMaiGppsConsumptions> dayCloses = findDayCloseCreatedTwoDaysBack();
        if (dayCloses == null || dayCloses.isEmpty()) {
            return "No DAY_CLOSE entry with creation date today or two days back";
        }
        int posted = 0;
        int skipped = 0;
        StringBuilder skipReasons = new StringBuilder();
        for (SugMaiGppsConsumptions dayClose : dayCloses) {
            try {
                BranchRequest branchRequest = new BranchRequest();
                if (dayClose.getBATCH_ID() != null) {
                    branchRequest.setBatchID(String.valueOf(dayClose.getBATCH_ID()));
                }
                branchRequest.setShedNo(dayClose.getSHED_CODE());
                branchRequest.setFlockID(dayClose.getFLOCK_ID());
                branchRequest.setUserCode(dayClose.getCREATED_BY());
                branchRequest.setDeviceID("123456");
                if (dayClose.getAGE() != null) {
                    branchRequest.setAge(String.valueOf(dayClose.getAGE()));
                }
                if (dayClose.getBRANCH_ID() != null) {
                    branchRequest.setBranchID(String.valueOf(dayClose.getBRANCH_ID()));
                } else if (dayClose.getFARM_CODE() != null) {
                    branchRequest.setBranchID(get_branch_id(dayClose.getFARM_CODE()));
                }
                SugGppsObservationBatchDTO batch = buildBatchFromDayClose(dayClose, branchRequest);
                Date txnDate = dayClose.getTXN_DATE() != null ? dayClose.getTXN_DATE()
                        : (dayClose.getCREATION_DATE() != null ? dayClose.getCREATION_DATE() : new Date());
                long flockAge = dayClose.getAGE() != null ? dayClose.getAGE()
                        : getFlockShedAge(dayClose.getFLOCK_ID(), dayClose.getSHED_CODE(), branchRequest);
                if (postSavedDayCloseToDailyEntry(dayClose, branchRequest, batch, txnDate, flockAge)) {
                    posted++;
                } else {
                    skipped++;
                    skipReasons.append(" TRANS_ID ").append(dayClose.getTRANS_ID()).append(" already posted;");
                }
            } catch (Exception e) {
                skipped++;
                skipReasons.append(" TRANS_ID ").append(dayClose.getTRANS_ID()).append(" error: ").append(e.getMessage()).append(";");
                e.printStackTrace();
            }
        }
        return posted + " DAY_CLOSE entries posted for creation date today and two days back"
                + (skipped > 0 ? " (" + skipped + " skipped:" + skipReasons + ")" : "");
    }

    private List<SugMaiGppsConsumptions> findDayCloseCreatedTwoDaysBack() {
        List<SugMaiGppsConsumptions> dayCloses = sugMaiGppsConsumptionsRepositories.findTodayDayCloseEntries();
        if (dayCloses != null && !dayCloses.isEmpty()) {
            return dayCloses;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select a.trans_id, a.batch_id, a.flock_id, a.shed_code, a.farm_code, a.txn_date, a.creation_date, a.age, a.created_by, a.branch_id " +
                                    "from sug.sug_mai_gpps_consumptions a " +
                                    "where upper(trim(nvl(a.txn_type,' '))) = 'DAY_CLOSE' " +
                                    "and trunc(a.creation_date) in (trunc(sysdate), trunc(sysdate) - 2) " +
                                    "and nvl(a.status,'N') <> 'Y'")
                    .getResultList();
            List<SugMaiGppsConsumptions> mapped = new ArrayList<>();
            for (Object[] row : rows) {
                SugMaiGppsConsumptions dayClose = new SugMaiGppsConsumptions();
                if (row[0] != null) {
                    dayClose.setTRANS_ID(((Number) row[0]).longValue());
                }
                if (row[1] != null) {
                    dayClose.setBATCH_ID(((Number) row[1]).longValue());
                }
                dayClose.setFLOCK_ID(row[2] == null ? null : String.valueOf(row[2]));
                dayClose.setSHED_CODE(row[3] == null ? null : String.valueOf(row[3]));
                dayClose.setFARM_CODE(row[4] == null ? null : String.valueOf(row[4]));
                if (row[5] instanceof Date) {
                    dayClose.setTXN_DATE((Date) row[5]);
                }
                if (row[6] instanceof Date) {
                    dayClose.setCREATION_DATE((Date) row[6]);
                }
                if (row[7] != null) {
                    dayClose.setAGE(((Number) row[7]).longValue());
                }
                dayClose.setCREATED_BY(row[8] == null ? null : String.valueOf(row[8]));
                if (row[9] != null) {
                    dayClose.setBRANCH_ID(((Number) row[9]).longValue());
                }
                mapped.add(dayClose);
            }
            return mapped;
        } catch (Exception e) {
            e.printStackTrace();
            return dayCloses == null ? new ArrayList<>() : dayCloses;
        }
    }

    private SugGppsObservationBatchDTO buildBatchFromDayClose(SugMaiGppsConsumptions dayClose, BranchRequest branchRequest) {
        if (branchRequest.getBatchID() != null && !branchRequest.getBatchID().isEmpty()
                && !"null".equalsIgnoreCase(branchRequest.getBatchID())) {
            try {
                List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
                if (batchDTOS != null && !batchDTOS.isEmpty()) {
                    SugGppsObservationBatchDTO batch = batchDTOS.get(0);
                    if (batch.getFLOCK_NO() == null || batch.getFLOCK_NO().isEmpty()) {
                        batch.setFLOCK_NO(dayClose.getFLOCK_ID());
                    }
                    if (batch.getBRANCH_CODE() == null || batch.getBRANCH_CODE().isEmpty()) {
                        batch.setBRANCH_CODE(dayClose.getFARM_CODE());
                    }
                    return batch;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new SugGppsObservationBatchDTO(
                dayClose.getFLOCK_ID(),
                dayClose.getSHED_CODE(),
                dayClose.getFARM_CODE(),
                null,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }

    private boolean postSavedDayCloseToDailyEntry(SugMaiGppsConsumptions dayClose,
                                                  BranchRequest branchRequest,
                                                  SugGppsObservationBatchDTO batch,
                                                  Date txnDate,
                                                  long flockAge) {
        if (dayClose == null) {
            return false;
        }
        Date postDate = txnDate != null ? txnDate
                : (dayClose.getTXN_DATE() != null ? dayClose.getTXN_DATE() : dayClose.getCREATION_DATE());
        String flockId = flockIdForDailyEntry(batch, branchRequest);
        if (dayClose.getTRANS_ID() != 0 && dailyEntryAlreadyPosted(dayClose.getTRANS_ID(), postDate, flockId)) {
            markDayClosePosted(dayClose.getTRANS_ID());
            return false;
        }
        saveDayEntriesToDailyEntry(branchRequest, batch, postDate, dayClose.getTRANS_ID(), flockAge);
        markDayClosePosted(dayClose.getTRANS_ID());
        return true;
    }

    private void markDayClosePosted(long transId) {
        if (transId == 0) {
            return;
        }
        try {
            sugMaiGppsConsumptionsRepositories.markDayClosePosted(transId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveDailyEntry(SugMaiBreederDailyEntryModel dailyEntry) {
        Number nextId = (Number) entityManager.createNativeQuery(
                        "select sug_mai_breeder_daily_entry_s.nextval from dual")
                .getSingleResult();
        dailyEntry.setREPORT_ID(nextId.longValue());
        sugMaiBreederDailyEntryRepository.save(dailyEntry);
    }

    private String flockIdForDailyEntry(SugGppsObservationBatchDTO batch, BranchRequest branchRequest) {
        if (batch != null && batch.getFLOCK_NO() != null && !batch.getFLOCK_NO().isEmpty()) {
            return batch.getFLOCK_NO();
        }
        return branchRequest.getFlockID();
    }

    private boolean dailyEntryAlreadyPosted(long dayCloseTransId, Date txnDate, String flockId) {
        if (txnDate == null) {
            return false;
        }
        try {
            Number count = (Number) entityManager.createNativeQuery(
                            "select count(1) from sug.sug_mai_breeder_daily_entry a " +
                                    "where (a.txn_id = ?1 or trunc(a.txn_date) = trunc(?2)) " +
                                    "and a.txn_type = 'HEADER'")
                    .setParameter(1, dayCloseTransId)
                    .setParameter(2, txnDate)
                    .getSingleResult();
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private String get_branch_id(String branchCode) {
        try {
            Object id = entityManager.createNativeQuery(
                            "select a.branch_id from sug_organization_mv a where a.branch_code = ?1")
                    .setParameter(1, branchCode)
                    .getSingleResult();
            return id == null ? null : String.valueOf(((Number) id).longValue());
        } catch (Exception e) {
            return null;
        }
    }

    private long getFlockShedAge(String flockId, String shedCode, BranchRequest branchRequest) {
        if (branchRequest.getAge() != null && !branchRequest.getAge().trim().isEmpty()) {
            try {
                return Long.parseLong(branchRequest.getAge().trim());
            } catch (NumberFormatException ignored) {
            }
        }
        try {
            Object age = entityManager.createNativeQuery(
                            "select age from (select age from sug.sug_mai_gpps_housing_shed " +
                                    "where flock_id = ?1 and shed_no = ?2 " +
                                    "order by txn_date desc) where rownum = 1")
                    .setParameter(1, flockId)
                    .setParameter(2, shedCode)
                    .getSingleResult();
            if (age != null) {
                return ((Number) age).longValue();
            }
        } catch (Exception ignored) {
        }
        try {
            BranchUser.DailyEntryCompletedDetails details =
                    getDailyShedEntryDetails(branchRequest.getBranchID(), branchRequest.getBatchID(), flockId, shedCode);
            if (details.getEgg_PRODUCTION_AGE() != null && !details.getEgg_PRODUCTION_AGE().isEmpty()) {
                return Long.parseLong(details.getEgg_PRODUCTION_AGE());
            }
        } catch (Exception ignored) {
        }
        return 0L;
    }

    private void saveDayEntriesToDailyEntry(BranchRequest branchRequest,
                                            SugGppsObservationBatchDTO batch,
                                            Date txnDate,
                                            long dayCloseTransId,
                                            long flockAge) {
        Long batchId = null;
        try {
            if (branchRequest.getBatchID() != null && !branchRequest.getBatchID().isEmpty()) {
                batchId = Long.valueOf(branchRequest.getBatchID());
            }
        } catch (Exception ignored) {
        }
        String flockId = flockIdForDailyEntry(batch, branchRequest);
        FlockLocationDetails locationDetails = getFlockLocationDetails(
                branchRequest.getBranchID(), flockId, branchRequest.getShedNo());
        List<FeedStockItem> feedStockItems = getFeedStockItems(branchRequest.getBranchID());
        List<SugMaiGppsConsumptions> dayEntries = sugMaiGppsConsumptionsRepositories
                .findDayEntriesByFlockAndShedAndTxnDate(
                        flockId,
                        branchRequest.getShedNo(),
                        txnDate,
                        batchId);
        if (dayEntries == null || dayEntries.isEmpty()) {
            dayEntries = sugMaiGppsConsumptionsRepositories
                    .findTodaySavedEntriesByFlockAndShed(
                            flockId,
                            branchRequest.getShedNo(),
                            batchId);
        }
        if (dayEntries == null) {
            dayEntries = new ArrayList<>();
        }

        SugMaiGppsConsumptions othersEntry = null;
        SugMaiGppsConsumptions sanitizerEntry = null;
        long mortMale = 0;
        long mortFemale = 0;
        long cullMale = 0;
        long cullFemale = 0;
        long exshMale = 0;
        long exshFemale = 0;
        long totalEgg = 0;
        String lightStart = null;
        String lightEnd = null;

        for (SugMaiGppsConsumptions consumption : dayEntries) {
            String txnType = txnTypeOf(consumption);
            BigDecimal qty = qtyOf(consumption);
            boolean female = isFemale(consumption.getSEX()) || isFemale(consumption.getBIRD_TYPE());
            boolean male = isMale(consumption.getSEX()) || isMale(consumption.getBIRD_TYPE());
            switch (txnType) {
                case "MORTALITY":
                case "MORTALITY_PML":
                    if (female) {
                        mortFemale += Long.parseLong(String.valueOf(qty));
                    } else if (male) {
                        mortMale += Long.parseLong(String.valueOf(qty));
                    }
                    break;
                case "CULLING":
                case "DESTROY":
                    if (female) {
                        cullFemale += Long.parseLong(String.valueOf(qty));
                    } else if (male) {
                        cullMale += Long.parseLong(String.valueOf(qty));
                    }
                    break;
                case "ADJUSTMENT":
                case "EXCESS":
                case "SHORTAGE":
                    if (female) {
                        exshFemale += Long.parseLong(String.valueOf(qty));
                    } else if (male) {
                        exshMale += Long.parseLong(String.valueOf(qty));
                    }
                    break;
                case "EGG COLLECTION":
                    if (consumption.getITEM_ID() == null || consumption.getITEM_ID() != 0L) {
                        totalEgg += Long.parseLong(String.valueOf(qty));
                    }
                    break;
                case "OTHERS":
                    othersEntry = consumption;
                    lightStart = consumption.getLIGTHING_START_HRS();
                    lightEnd = consumption.getLIGTHING_END_HRS();
                    break;
                case "WATER_SANITIZER":
                    sanitizerEntry = consumption;
                    break;
                default:
                    break;
            }
        }

        long[] opening = getOpeningBirds(flockIdForDailyEntry(batch, branchRequest), branchRequest.getShedNo());
        long opMale = opening[0];
        long opFemale = opening[1];
        long clMale = opMale - mortMale - cullMale - exshMale;
        long clFemale = opFemale - mortFemale - cullFemale - exshFemale;
        if (clMale < 0) {
            clMale = 0;
        }
        if (clFemale < 0) {
            clFemale = 0;
        }

        Date now = new Date();
        if (dayCloseTransId == 0 || !dailyEntryAlreadyPosted(dayCloseTransId, txnDate, flockId)) {
            saveDailyEntry(buildHeaderDailyEntry(
                    branchRequest, batch, txnDate, dayCloseTransId, flockAge, now,
                    opMale, opFemale, mortMale, mortFemale, cullMale, cullFemale,
                    exshMale, exshFemale, clMale, clFemale, totalEgg,
                    othersEntry, sanitizerEntry, locationDetails));
        }

        for (SugMaiGppsConsumptions consumption : dayEntries) {
            try {
                String txnType = txnTypeOf(consumption);
                if (txnType.contains("FEED")) {
                    saveDailyEntry(
                            buildFeedDailyEntry(consumption, branchRequest, batch, txnDate, dayCloseTransId, now,
                                    lightStart, lightEnd, locationDetails, feedStockItems));
                } else if ("MORTALITY_PML".equals(txnType)) {
                    saveDailyEntry(
                            buildMortalityDailyEntry(consumption, branchRequest, batch, txnDate, dayCloseTransId, now,
                                    locationDetails));
                } else if ("EGG COLLECTION".equals(txnType)) {
                    if (consumption.getITEM_ID() != null && consumption.getITEM_ID() != 0L) {
                        saveDailyEntry(buildEggCollDailyEntry(consumption, branchRequest, batch, txnDate,
                                dayCloseTransId, now, locationDetails));
                    }
                } else if (txnType.contains("MEDICINE") || txnType.contains("VACCINE")) {
                    if (consumption.getITEM_ID() != null && consumption.getITEM_ID() != 0L) {
                        saveDailyEntry(buildMedicineDailyEntry(consumption, branchRequest, batch, txnDate,
                                dayCloseTransId, now, locationDetails));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private SugMaiBreederDailyEntryModel buildBaseDailyEntry(BranchRequest branchRequest,
                                                              SugGppsObservationBatchDTO batch,
                                                              Date txnDate,
                                                              long dayCloseTransId,
                                                              Date now,
                                                              FlockLocationDetails locationDetails) {
        SugMaiBreederDailyEntryModel dailyEntry = new SugMaiBreederDailyEntryModel();
        dailyEntry.setTXN_ID(dayCloseTransId);
        dailyEntry.setMTL_REPORT_ID(dayCloseTransId);
        dailyEntry.setDEVICE_ID(123456L);
        if (branchRequest.getBranchID() != null && !branchRequest.getBranchID().trim().isEmpty()) {
            try {
                dailyEntry.setBRANCH_ID(Long.parseLong(branchRequest.getBranchID().trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        long locId = 0;
        if (locationDetails != null) {
            dailyEntry.setBRANCH_CODE(locationDetails.branchCode);
            dailyEntry.setLOCATION_CODE(locationDetails.locationCode);
            if (locationDetails.inventoryLocationId != null) {
                locId = locationDetails.inventoryLocationId;
            }
        }
        if (locId == 0 && batch != null && batch.getINVENTORY_LOCATION_ID() != null) {
            locId = batch.getINVENTORY_LOCATION_ID().longValue();
        }
        if (locId == 0 && branchRequest.getShedNo() != null) {
            BigDecimal loc = get_inventory_loc_id(branchRequest.getShedNo(), branchRequest.getBranchID());
            if (loc != null) {
                locId = loc.longValue();
            }
        }
        if (locId > 0) {
            dailyEntry.setINVENTORY_LOCATION_ID(locId);
        }
        if (dailyEntry.getLOCATION_CODE() == null) {
            dailyEntry.setLOCATION_CODE(branchRequest.getShedNo());
        }
        dailyEntry.setFLOCK_NO(flockIdForDailyEntry(batch, branchRequest));
        dailyEntry.setEMP_CODE(branchRequest.getUserCode());
        dailyEntry.setTXN_DATE(txnDate);
        if (branchRequest.getBatchID() != null && !branchRequest.getBatchID().trim().isEmpty()) {
            try {
                dailyEntry.setBATCH_ID(Long.parseLong(branchRequest.getBatchID().trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        dailyEntry.setENTRY_CREATION_DATE(now);
        dailyEntry.setPOSTED_FLAG("N");
        return dailyEntry;
    }

    private SugMaiBreederDailyEntryModel buildHeaderDailyEntry(BranchRequest branchRequest,
                                                              SugGppsObservationBatchDTO batch,
                                                              Date txnDate,
                                                              long dayCloseTransId,
                                                              long flockAge,
                                                              Date now,
                                                              long opMale,
                                                              long opFemale,
                                                              long mortMale,
                                                              long mortFemale,
                                                              long cullMale,
                                                              long cullFemale,
                                                              long exshMale,
                                                              long exshFemale,
                                                              long clMale,
                                                              long clFemale,
                                                              long totalEgg,
                                                              SugMaiGppsConsumptions othersEntry,
                                                              SugMaiGppsConsumptions sanitizerEntry,
                                                              FlockLocationDetails locationDetails) {
        SugMaiBreederDailyEntryModel header = buildBaseDailyEntry(branchRequest, batch, txnDate, dayCloseTransId, now, locationDetails);
        header.setTXN_TYPE("HEADER");
        if (header.getBRANCH_CODE() == null && batch != null) {
            header.setBRANCH_CODE(batch.getBRANCH_CODE());
        }
        if (batch != null) {
            header.setBATCH_NO(batch.getBATCH_NO());
        }
        if (header.getLOCATION_CODE() == null) {
            header.setLOCATION_CODE(branchRequest.getShedNo());
        }
        header.setFLOCK_NO(flockIdForDailyEntry(batch, branchRequest));
        header.setAGE(flockAge);
        header.setHH("Y");
        header.setOP_MALE(opMale);
        header.setOP_FEMALE(opFemale);
        header.setMORT_MALE(mortMale);
        header.setMORT_FEMALE(mortFemale);
        header.setCULLS_MALE(cullMale);
        header.setCULL_FEMALE(cullFemale);
        header.setEXSH_MALE(exshMale);
        header.setEXSH_FEMALE(exshFemale);
        header.setCL_MALE(clMale);
        header.setCL_FEMALE(clFemale);
        header.setTOTAL_EGG(totalEgg);
        header.setFLOCK_LIQUID("N");
        if (othersEntry != null) {
            header.setTEMP_MIN((float) othersEntry.getTEMP_MIN());
            header.setTEMP_MAX((float) othersEntry.getTEMP_MAX());
            header.setSTART_TIME(formatTimeAmPm(othersEntry.getLIGTHING_START_HRS()));
            header.setEND_TIME(formatTimeAmPm(othersEntry.getLIGTHING_END_HRS()));
            header.setLIGTHING_HRS(lightingHours(othersEntry.getLIGTHING_START_HRS(), othersEntry.getLIGTHING_END_HRS()));
            header.setREMARKS(othersEntry.getREMARKS());
        }
        if (sanitizerEntry != null) {
            header.setPH_LEVEL((float) sanitizerEntry.getPH_LEVEL());
            header.setPPM_LEVEL((float) sanitizerEntry.getPM_LEVEL());
        }
        if (branchRequest.getLatitude() != null && !branchRequest.getLatitude().isEmpty()) {
            header.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
        }
        if (branchRequest.getLongitude() != null && !branchRequest.getLongitude().isEmpty()) {
            header.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
        }
        return header;
    }

    private SugMaiBreederDailyEntryModel buildFeedDailyEntry(SugMaiGppsConsumptions consumption,
                                                             BranchRequest branchRequest,
                                                             SugGppsObservationBatchDTO batch,
                                                             Date txnDate,
                                                             long dayCloseTransId,
                                                             Date now,
                                                             String lightStart,
                                                             String lightEnd,
                                                             FlockLocationDetails locationDetails,
                                                             List<FeedStockItem> feedStockItems) {
        SugMaiBreederDailyEntryModel feed = buildBaseDailyEntry(branchRequest, batch, txnDate, dayCloseTransId, now, locationDetails);
        feed.setTXN_TYPE("FEED");
        feed.setBIRD_TYPE(toFmCode(consumption.getSEX(), consumption.getBIRD_TYPE()));
        feed.setTRANS_UOM("KG");
        feed.setSECONDARY_QTY((float) (Float.parseFloat(String.valueOf(qtyOf(consumption))) / 1000.0));
        feed.setTXN_CATEGORY("ISSUE");
        FeedStockItem stockItem = resolveFeedStockItem(feedStockItems, consumption);
        if (stockItem != null) {
            if (stockItem.inventoryItemId != null && stockItem.inventoryItemId > 0) {
                feed.setINVENTORY_ITEM_ID(stockItem.inventoryItemId);
            }
            feed.setINVENTORY_DESC(stockItem.inventoryDesc);
            if (stockItem.stockQty != null) {
                feed.setSTOCK_QTY(stockItem.stockQty);
            }
        } else if (consumption.getITEM_ID() != null && consumption.getITEM_ID() > 0) {
            feed.setINVENTORY_ITEM_ID(consumption.getITEM_ID());
            feed.setINVENTORY_DESC(getItemDescription(consumption.getITEM_ID(), branchRequest.getBranchID()));
            Float stockQty = getOnHandSecondaryStockQty(consumption.getITEM_ID(), branchRequest.getBranchID());
            if (stockQty != null) {
                feed.setSTOCK_QTY(stockQty);
            }
        } else if (consumption.getGRADE() != null) {
            feed.setINVENTORY_DESC(consumption.getGRADE());
        }
        return feed;
    }

    private SugMaiBreederDailyEntryModel buildMortalityDailyEntry(SugMaiGppsConsumptions consumption,
                                                                  BranchRequest branchRequest,
                                                                  SugGppsObservationBatchDTO batch,
                                                                  Date txnDate,
                                                                  long dayCloseTransId,
                                                                  Date now,
                                                                  FlockLocationDetails locationDetails) {
        SugMaiBreederDailyEntryModel mortality = buildBaseDailyEntry(branchRequest, batch, txnDate, dayCloseTransId, now, locationDetails);
        mortality.setTXN_TYPE(txnTypeOf(consumption));
        mortality.setBIRD_TYPE(toFmCode(consumption.getSEX(), consumption.getBIRD_TYPE()));
        mortality.setTRANS_UOM("EA");
        mortality.setPRIMARY_QTY(Float.parseFloat(String.valueOf(qtyOf(consumption))));
        mortality.setREASON(consumption.getREASON());
        mortality.setADJ_TYPE("NA");
        return mortality;
    }

    private SugMaiBreederDailyEntryModel buildEggCollDailyEntry(SugMaiGppsConsumptions consumption,
                                                                BranchRequest branchRequest,
                                                                SugGppsObservationBatchDTO batch,
                                                                Date txnDate,
                                                                long dayCloseTransId,
                                                                Date now,
                                                                FlockLocationDetails locationDetails) {
        SugMaiBreederDailyEntryModel egg = buildBaseDailyEntry(branchRequest, batch, txnDate, dayCloseTransId, now, locationDetails);
        egg.setTXN_TYPE("EGG_COLL");
        egg.setPRIMARY_QTY(Float.parseFloat(String.valueOf(qtyOf(consumption))));
        if (consumption.getITEM_ID() != null && consumption.getITEM_ID() > 0) {
            egg.setINVENTORY_ITEM_ID(consumption.getITEM_ID());
            egg.setINVENTORY_DESC(getItemDescription(consumption.getITEM_ID(), branchRequest.getBranchID()));
        }
        Long collectionNo = parseLongOrNull(consumption.getLINE_NO());
        if (collectionNo != null) {
            egg.setCOLLECTION_NO(collectionNo);
        }
        return egg;
    }

    private SugMaiBreederDailyEntryModel buildMedicineDailyEntry(SugMaiGppsConsumptions consumption,
                                                                 BranchRequest branchRequest,
                                                                 SugGppsObservationBatchDTO batch,
                                                                 Date txnDate,
                                                                 long dayCloseTransId,
                                                                 Date now,
                                                                 FlockLocationDetails locationDetails) {
        SugMaiBreederDailyEntryModel medicine = buildBaseDailyEntry(branchRequest, batch, txnDate, dayCloseTransId, now, locationDetails);
        medicine.setTXN_TYPE(txnTypeOf(consumption));
        medicine.setTRANS_UOM(consumption.getUOM());
        medicine.setPRIMARY_QTY(Float.parseFloat(String.valueOf(qtyOf(consumption))));
        medicine.setTXN_CATEGORY("ISSUE");
        if (consumption.getITEM_ID() != null && consumption.getITEM_ID() > 0) {
            medicine.setINVENTORY_ITEM_ID(consumption.getITEM_ID());
            medicine.setINVENTORY_DESC(getItemDescription(consumption.getITEM_ID(), branchRequest.getBranchID()));
            Float stockQty = getOnHandStockQty(consumption.getITEM_ID(), branchRequest.getBranchID());
            if (stockQty != null) {
                medicine.setSTOCK_QTY(stockQty);
            }
        }
        return medicine;
    }

    private Long parseLongOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Float getOnHandStockQty(Long itemId, String branchId) {
        if (itemId == null || branchId == null || branchId.trim().isEmpty()) {
            return null;
        }
        try {
            Object qty = entityManager.createNativeQuery(
                            "select nvl(sum(d.primary_transaction_quantity), 0) " +
                                    "  from mtl_onhand_quantities_detail d " +
                                    " where d.inventory_item_id = ?1 and d.organization_id = ?2")
                    .setParameter(1, itemId)
                    .setParameter(2, branchId)
                    .getSingleResult();
            if (qty instanceof Number) {
                return ((Number) qty).floatValue();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Float getOnHandSecondaryStockQty(Long itemId, String branchId) {
        if (itemId == null || branchId == null || branchId.trim().isEmpty()) {
            return null;
        }
        try {
            Object qty = entityManager.createNativeQuery(
                            "select nvl(sum(d.secondary_transaction_quantity), 0) " +
                                    "  from mtl_onhand_quantities_detail d " +
                                    " where d.inventory_item_id = ?1 and d.organization_id = ?2")
                    .setParameter(1, itemId)
                    .setParameter(2, branchId)
                    .getSingleResult();
            if (qty instanceof Number) {
                return ((Number) qty).floatValue();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static class FlockLocationDetails {
        String branchCode;
        String locationCode;
        Long inventoryLocationId;
    }

    private static class FeedStockItem {
        Long inventoryItemId;
        String inventoryDesc;
        String itemCode;
        String itemGroup;
        String itemCategory;
        Float stockQty;
    }

    private FlockLocationDetails getFlockLocationDetails(String branchId, String flockId, String shedCode) {
        if (branchId == null || branchId.trim().isEmpty() || flockId == null || flockId.trim().isEmpty()) {
            return null;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select segment1, inventory_location_id, branch_name from (" +
                                    " select a.segment1," +
                                    "        a.inventory_location_id," +
                                    "        c.branch_name," +
                                    "        case when a.segment1 = ?3 then 0 else 1 end loc_rank" +
                                    "   from mtl_item_locations a," +
                                    "        gme_batch_header b," +
                                    "        sug_organization_mv c," +
                                    "        hr_locations_all e" +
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
                                    "    and b.batch_id not in (select aa.batch_id from sug_mai_breeder_daily_entry aa" +
                                    "                            where aa.txn_type = 'WBC')" +
                                    "    and nvl(a.attribute4, 1) = 1" +
                                    "    and decode(b.attribute2, null, b.attribute1, b.attribute1 || '-' || b.attribute2) = ?1" +
                                    "    and b.organization_id = ?2" +
                                    "  order by loc_rank)" +
                                    " where rownum = 1")
                    .setParameter(1, flockId)
                    .setParameter(2, branchId)
                    .setParameter(3, shedCode)
                    .getResultList();
            if (rows == null || rows.isEmpty()) {
                return null;
            }
            Object[] row = rows.get(0);
            FlockLocationDetails details = new FlockLocationDetails();
            details.locationCode = row[0] == null ? null : String.valueOf(row[0]);
            if (row[1] instanceof Number) {
                details.inventoryLocationId = ((Number) row[1]).longValue();
            }
            details.branchCode = row[2] == null ? null : String.valueOf(row[2]);
            return details;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private List<FeedStockItem> getFeedStockItems(String branchId) {
        List<FeedStockItem> items = new ArrayList<>();
        for (TransferPlace.FeedItemDetails feedItem : feedInventoryService.getFeedItemsForBranch(branchId)) {
            FeedStockItem item = new FeedStockItem();
            item.inventoryItemId = feedItem.getInventoryItemId();
            item.inventoryDesc = feedItem.getItemDescription();
            item.itemCode = feedItem.getItemCode();
            item.itemGroup = feedItem.getItemGroup();
            item.itemCategory = feedItem.getItemCategory();
            if (feedItem.getSecondaryTransactionQuantity() != null) {
                try {
                    item.stockQty = Float.parseFloat(feedItem.getSecondaryTransactionQuantity().replace(",", ""));
                } catch (NumberFormatException ignored) {
                    item.stockQty = 0f;
                }
            }
            items.add(item);
        }
        return items;
    }

    private FeedStockItem resolveFeedStockItem(List<FeedStockItem> stockItems, SugMaiGppsConsumptions consumption) {
        if (stockItems == null || stockItems.isEmpty()) {
            return null;
        }
        if (consumption.getITEM_ID() != null) {
            for (FeedStockItem item : stockItems) {
                if (consumption.getITEM_ID().equals(item.inventoryItemId)) {
                    return item;
                }
            }
        }
        FeedStockItem matched = findBestFeedStockForGrade(consumption.getGRADE(), stockItems);
        if (matched != null) {
            return matched;
        }
        return stockItems.get(0);
    }

    private long[] getOpeningBirds(String flockId, String shedCode) {
        long[] opening = new long[]{0L, 0L};
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                            "select sex, nvl(cl_qty, nvl(op_qty, 0)) qty from (" +
                                    " select sex, cl_qty, op_qty, row_number() over (partition by sex order by txn_date desc) rn" +
                                    " from sug.sug_mai_gpps_housing_shed where flock_id = ?1 and shed_no = ?2) where rn = 1")
                    .setParameter(1, flockId)
                    .setParameter(2, shedCode)
                    .getResultList();
            for (Object[] row : rows) {
                String sex = row[0] == null ? "" : String.valueOf(row[0]);
                long qty = row[1] == null ? 0L : ((Number) row[1]).longValue();
                if (isFemale(sex)) {
                    opening[1] = qty;
                } else if (isMale(sex)) {
                    opening[0] = qty;
                }
            }
        } catch (Exception ignored) {
        }
        return opening;
    }

    private String getItemDescription(Long itemId, String branchId) {
        if (itemId == null || branchId == null || branchId.isEmpty()) {
            return null;
        }
        try {
            Object desc = entityManager.createNativeQuery(
                            "select t.description from mtl_system_items_b t where t.inventory_item_id = ?1 and t.organization_id = ?2")
                    .setParameter(1, itemId)
                    .setParameter(2, branchId)
                    .getSingleResult();
            return desc == null ? null : String.valueOf(desc);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String formatTimeAmPm(String time) {
        if (time == null || time.trim().isEmpty()) {
            return null;
        }
        String value = time.trim();
        String[] patterns = {"hh:mm a", "h:mm a", "HH:mm", "HH:mm:ss", "hh:mm:ss a", "hh:mma", "H:mm"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat in = new SimpleDateFormat(pattern, Locale.ENGLISH);
                in.setLenient(false);
                Date parsed = in.parse(value);
                return new SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(parsed);
            } catch (ParseException ignored) {
            }
        }
        return value;
    }

    private float lightingHours(String startTime, String endTime) {
        if (startTime == null || endTime == null || startTime.isEmpty() || endTime.isEmpty()) {
            return 0f;
        }
        String[] patterns = {"hh:mm a", "h:mm a", "HH:mm", "hh:mma"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.ENGLISH);
                Date start = sdf.parse(startTime.trim());
                Date end = sdf.parse(endTime.trim());
                long diff = end.getTime() - start.getTime();
                if (diff < 0) {
                    diff += 24L * 60 * 60 * 1000;
                }
                return (float) (diff / (1000f * 60 * 60));
            } catch (ParseException ignored) {
            }
        }
        return 0f;
    }

    private String txnTypeOf(SugMaiGppsConsumptions consumption) {
        return consumption.getTXN_TYPE() == null ? "" : consumption.getTXN_TYPE().toUpperCase();
    }

    private BigDecimal qtyOf(SugMaiGppsConsumptions consumption) {
        return consumption.getQTY() == null ? new BigDecimal(0) : consumption.getQTY();
    }

    private String toFmCode(String sex, String birdType) {
        if (isFemale(sex) || isFemale(birdType)) {
            return "F";
        }
        if (isMale(sex) || isMale(birdType)) {
            return "M";
        }
        return birdType != null ? birdType : sex;
    }

    private String rootCauseMessage(Throwable e) {
        Throwable current = e;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current.getMessage() != null ? current.getMessage() : e.toString();
    }

    private boolean isRecoveryMarker(Object value) {
        return value != null && "RECOVERY".equalsIgnoreCase(value.toString().trim());
    }

    private boolean isRecoveryWeekBirdEntry(BranchRequest.SugWeekBirdDetails details) {
        if (details == null) {
            return false;
        }
        if (isRecoveryMarker(details.getEntryType())) {
            return true;
        }
        if (isRecoveryMarker(details.getLookupCode())) {
            return true;
        }
        if (isRecoveryMarker(details.getTxnType())) {
            return true;
        }
        return false;
    }

    private boolean isFemale(String sex) {
        return sex != null && (sex.equalsIgnoreCase("F") || sex.equalsIgnoreCase("Female"));
    }

    private boolean isMale(String sex) {
        return sex != null && (sex.equalsIgnoreCase("M") || sex.equalsIgnoreCase("Male"));
    }

    @Override
    public String SugCVBodyWeight(ArrayList<SugCVBodyWeightDto> entry) {
        String fromdateFormat = "DD-MM-YYYY hh:mm:ss";
        String fromdateFormat1 = "DD-MM-YYYY";
        try {
            for (SugCVBodyWeightDto Farmdto : entry) {
                SugCVBodyWeightModels sugCVBodyWeightModels = new SugCVBodyWeightModels();
                sugCVBodyWeightModels.setDEVICE_ID(Long.parseLong(String.valueOf(Farmdto.getDevice_id())));
                sugCVBodyWeightModels.setEMP_CODE(Farmdto.getEmp_code());
                sugCVBodyWeightModels.setBRANCH_ID(Farmdto.getBranch_id());
                sugCVBodyWeightModels.setINVENTORY_LOCATION_ID(Farmdto.getInventory_location_id());
                sugCVBodyWeightModels.setLOCATION(Farmdto.getLocation());
               // sugCVBodyWeightModels.setTXN_HEADER_ID(Farmdto.getTxn_header_id());
                sugCVBodyWeightModels.setTXN_DATE(getTxnDateString(Farmdto.getTxn_date(), fromdateFormat1));
                sugCVBodyWeightModels.setBIRD_TYPE(Farmdto.getBird_type());
                sugCVBodyWeightModels.setMIN_WEIGHT(Farmdto.getMin_weight());
                sugCVBodyWeightModels.setMAX_WEIGHT(Farmdto.getMax_weight());
                sugCVBodyWeightModels.setINCREMENT_VALUE(Farmdto.getIncrement_value());
                sugCVBodyWeightModels.setAGE(Farmdto.getAge());
                sugCVBodyWeightModels.setSTD_BODYWT(Farmdto.getStd_bodywt());
                sugCVBodyWeightModels.setACT_BODYWT(Farmdto.getAct_bodywt());
                sugCVBodyWeightModels.setCV(Farmdto.getCv());
                sugCVBodyWeightModels.setBELOW_STD(Farmdto.getBelow_std());
                sugCVBodyWeightModels.setABOVE_STD(Farmdto.getAbove_std());
                sugCVBodyWeightModels.setWITHIN_STD(Farmdto.getWithin_std());
                sugCVBodyWeightModels.setMOST_ABOVE_STD(Farmdto.getMost_above_date());
                sugCVBodyWeightModels.setMOST_BELOW_STD(Farmdto.getMost_below_date());
                sugCVBodyWeightModels.setGRADING_NO(Farmdto.getGrading_no());
                sugCVBodyWeightModels.setFLOCK_NO(Farmdto.getFlock_no());
                sugCVBodyWeightModels.setLINE_NO(Farmdto.getLine_no());
               // sugCVBodyWeightModels.setPHYSICAL_SHED_NO(Farmdto.getPhysical_shed_no());
                //sugCVBodyWeightModels.setPHYSICAL_SHED_NO(Long.parseLong(Farmdto.getPhysical_shed_no()));
                //sugCVBodyWeightModels.setENTRY_CREATION_DATE(getTxnDateString(Farmdto.getEntry_creation_date(), fromdateFormat));
                sugCVBodyWeightModels.setPOSTED_FLAG("N");
                sugCVBodyWeightModels.setCREATED_DATE(new Date());
                SugCVBodyWeightModels sugCVBodyWeightModels1 = sugCVBodyWeightRepository.save(sugCVBodyWeightModels);
                for(SugCVBodyWeightDto.SugCVBodyWeightDtlDto sugCVBodyWeightDtlDto:Farmdto.getDetails())
                {
                    SugCVBodyWeightDtlModels sugCVBodyWeightDtlModels = new SugCVBodyWeightDtlModels();
                    sugCVBodyWeightDtlModels.setDEVICE_ID(sugCVBodyWeightDtlDto.getDevice_id());
                    sugCVBodyWeightDtlModels.setEMP_CODE(sugCVBodyWeightDtlDto.getEmp_code());
                    sugCVBodyWeightDtlModels.setBRANCH_ID(Farmdto.getBranch_id());
                    sugCVBodyWeightDtlModels.setINVENTORY_LOCATION_ID(Farmdto.getInventory_location_id());
                    sugCVBodyWeightDtlModels.setTXN_HEADER_ID(sugCVBodyWeightModels1.getTXN_HEADER_ID());
                    sugCVBodyWeightDtlModels.setWEIGHT(sugCVBodyWeightDtlDto.getWeight());
                    sugCVBodyWeightDtlModels.setNO_OF_BIRDS(sugCVBodyWeightDtlDto.getNo_of_birds());
                   // sugCVBodyWeightDtlModels.setENTRY_CREATION_DATE(getTxnDateString(sugCVBodyWeightDtlModels.getEntry_creation_date(), fromdateFormat));
                    sugCVBodyWeightDtlModels.setBIRD_TYPE(sugCVBodyWeightDtlDto.getBird_type());
                    sugCVBodyWeightDtlModels.setLINE_NO(sugCVBodyWeightDtlDto.getLine_no());
                    sugCVBodyWeightDtlModels.setGRADING_NO(sugCVBodyWeightDtlDto.getGrading_no());
                    sugCVBodyWeightDtlModels.setFLOCK_NO(sugCVBodyWeightDtlDto.getFlock_no());
                    sugCVBodyWeightDtlModels.setPHYSICAL_SHED_NO(sugCVBodyWeightDtlDto.getPhysical_shed_no());
                    sugCVBodyWeightDtlModels.setAGE(sugCVBodyWeightDtlDto.getAge());

                    sugCVBodyWeightDtlModels.setPOSTED_FLAG("N");
                    sugCVBodyWeightDtlModels.setCREATED_DATE(new Date());
                    sugCVBodyWeightDtlRepository.save(sugCVBodyWeightDtlModels);
                }
                return "True";
            }

        } catch (Exception e) {
            e.getMessage();
        }
        return "false";
    }

    @Override
    public ArrayList<BranchUser.BodyWeightDeviationDetails> getBodyWeightRange(String branchID) {
        ArrayList<BranchUser.BodyWeightDeviationDetails> shedDetailsArrayList = new ArrayList<BranchUser.BodyWeightDeviationDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getbodyweightrange");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.BodyWeightDeviationDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.BodyWeightDeviationDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.FlockWiseGradingDetails> getFlockWiseGradingDetails(String branchID,String shedNo,String age) {
        ArrayList<BranchUser.FlockWiseGradingDetails> shedDetailsArrayList = new ArrayList<BranchUser.FlockWiseGradingDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getflockwisegradedtls");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, shedNo);
            storedProcedureQuery.setParameter(3, age);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

            while (resultSet.next()) {
                BranchUser.FlockWiseGradingDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FlockWiseGradingDetails.class);

                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    public String getbodyweightdeviation(String branchId,String age)
    {
        String count ="0";
        try {
            count = (String) entityManager.createNativeQuery("select sug_mai_gpps_mob_pkg.getbodyweightdeviation(?1,?2) from dual")
                    .setParameter(1, branchId)
                    .setParameter(2, age)
                    .getSingleResult().toString();
        }
        catch (Exception e)
        {
            System.out.println(e.getMessage());
            count ="0";
        }
        return count;

    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveFlockGradeWiseDetails(ArrayList<PlacementRequest> placementRequest1) {
        /*Object rawData = placementRequest;
        List<PlacementRequest> data1 = new ArrayList<>();
        //List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(placementRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                PlacementRequest details =
                        mapper.convertValue(item, PlacementRequest.class);
                data1.add(details);
            }
        }*/
        //SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        if (!placementRequest1.isEmpty()) {

            for(PlacementRequest placementRequest:placementRequest1) {
                List<PlacementRequest.SugLineDetails> data = new ArrayList<>();
                data = placementRequest.getData();

                String branch_code = get_branch_code(placementRequest.getBranchID());
                assertPlacementLines(branch_code, placementRequest.getShedNo(), data);
                if (!placementRequest.getTotalFemaleQty().isEmpty()) {
                    SugMaiGppsHousingShed sugMaiGppsHousingShed = new SugMaiGppsHousingShed();
                    sugMaiGppsHousingShed.setFLOCK_ID(placementRequest.getFlockID());
                    sugMaiGppsHousingShed.setTXN_DATE(new Date());
                    sugMaiGppsHousingShed.setFARM_CODE(branch_code);
                    sugMaiGppsHousingShed.setSHED_NO(placementRequest.getShedNo());
                    sugMaiGppsHousingShed.setSEX("F");
                    sugMaiGppsHousingShed.setOP_QTY(Long.valueOf(placementRequest.getTotalFemaleQty()));
                    sugMaiGppsHousingShed.setCREATED_BY(placementRequest.getUserCode());
                    sugMaiGppsHousingShed.setCREATION_DATE(new Date());
                    sugMaiGppsHousingShed.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                    sugMaiGppsHousingShed.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                   // sugMaiGppsHousingShed.setREPORT_NUM(Long.valueOf(placementRequest.getReportNum()));
                    sugMaiGppsHousingShed.setAGE(Long.valueOf(placementRequest.getAge()));
                    sugMaiGppsHousingShedRepositories.save(sugMaiGppsHousingShed);
                }
                if (!placementRequest.getTotalMaleQty().isEmpty()) {
                    SugMaiGppsHousingShed sugMaiGppsHousingShed = new SugMaiGppsHousingShed();
                    sugMaiGppsHousingShed.setFLOCK_ID(placementRequest.getFlockID());
                    sugMaiGppsHousingShed.setTXN_DATE(new Date());
                    sugMaiGppsHousingShed.setFARM_CODE(branch_code);
                    sugMaiGppsHousingShed.setSHED_NO(placementRequest.getShedNo());
                    sugMaiGppsHousingShed.setSEX("M");
                    sugMaiGppsHousingShed.setOP_QTY(Long.valueOf(placementRequest.getTotalMaleQty()));
                    sugMaiGppsHousingShed.setCREATED_BY(placementRequest.getUserCode());
                    sugMaiGppsHousingShed.setCREATION_DATE(new Date());
                    sugMaiGppsHousingShed.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                    sugMaiGppsHousingShed.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                  //  sugMaiGppsHousingShed.setREPORT_NUM(Long.valueOf(placementRequest.getReportNum()));
                    sugMaiGppsHousingShed.setAGE(Long.valueOf(placementRequest.getAge()));
                    sugMaiGppsHousingShedRepositories.save(sugMaiGppsHousingShed);

                }
                for (PlacementRequest.SugLineDetails sugLineDetails : data) {
                    if (!sugLineDetails.getFemaleBirdsCount().isEmpty()) {
                        SugMaiGppsHousingLine maiGppsHousingLine = new SugMaiGppsHousingLine();
                        maiGppsHousingLine.setFLOCK_ID(placementRequest.getFlockID());
                        maiGppsHousingLine.setTXN_DATE(new Date());
                        maiGppsHousingLine.setFARM_CODE(branch_code);
                        maiGppsHousingLine.setSHED_NO(placementRequest.getShedNo());
                        maiGppsHousingLine.setSEX("F");
                        maiGppsHousingLine.setGRADE(sugLineDetails.getGradeNo());
                        maiGppsHousingLine.setOP_QTY(Long.valueOf(sugLineDetails.getFemaleBirdsCount()));
                        maiGppsHousingLine.setLINE_NO(sugLineDetails.getLineNo());
                        maiGppsHousingLine.setCREATED_BY(placementRequest.getUserCode());
                        maiGppsHousingLine.setCREATION_DATE(new Date());
                        maiGppsHousingLine.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                        maiGppsHousingLine.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                        maiGppsHousingLine.setAGE(Long.valueOf(placementRequest.getAge()));
                        maiGppsHousingLine.setSIDE(sugLineDetails.getSide());
                        sugMaiGppsHousingLineRepositories.save(maiGppsHousingLine);
                        housingLineStockService.recordPlacement(maiGppsHousingLine);
                    }
                    if (!sugLineDetails.getMaleBirdsCount().isEmpty()) {
                        SugMaiGppsHousingLine maiGppsHousingLine = new SugMaiGppsHousingLine();
                        maiGppsHousingLine.setFLOCK_ID(placementRequest.getFlockID());
                        maiGppsHousingLine.setTXN_DATE(new Date());
                        maiGppsHousingLine.setFARM_CODE(branch_code);
                        maiGppsHousingLine.setSHED_NO(placementRequest.getShedNo());
                        maiGppsHousingLine.setSEX("M");
                        maiGppsHousingLine.setGRADE((sugLineDetails.getGradeNo()));
                        maiGppsHousingLine.setOP_QTY(Long.valueOf(sugLineDetails.getMaleBirdsCount()));
                        maiGppsHousingLine.setLINE_NO(sugLineDetails.getLineNo());
                        maiGppsHousingLine.setCREATED_BY(placementRequest.getUserCode());
                        maiGppsHousingLine.setCREATION_DATE(new Date());
                        maiGppsHousingLine.setBATCH_ID(Long.valueOf(placementRequest.getBatchID()));
                        maiGppsHousingLine.setBRANCH_ID(Long.valueOf(placementRequest.getBranchID()));
                        maiGppsHousingLine.setAGE(Long.valueOf(placementRequest.getAge()));
                        maiGppsHousingLine.setSIDE(sugLineDetails.getSide());
                        sugMaiGppsHousingLineRepositories.save(maiGppsHousingLine);
                        housingLineStockService.recordPlacement(maiGppsHousingLine);
                    }
                    sugCVBodyWeightDtlRepository.updateentry(placementRequest.getBranchID(),placementRequest.getShedNo(),placementRequest.getAge(),sugLineDetails.getGradeNo());
                   // sugMaiGppsHousingShedRepositories.updateentry(placementRequest.getFlockID(),placementRequest.getReportNum(),branch_code);
                }
            }
        }
        return "200";
    }
    @Override
    public ArrayList<BranchUser.MedicineScheduleDetails> getDailyMedicineSchedule(String branchID,String shedNo,String date) {
        String normalizedDate = normalizeOracleScheduleDateString(date);
        String normalizedShed = shedNo == null ? "" : shedNo.trim();
        Map<String, BranchUser.MedicineScheduleDetails> merged = new LinkedHashMap<>();

        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getdaily_medicinevaccine_sch");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, normalizedShed);
            storedProcedureQuery.setParameter(3, normalizedDate);

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

            while (resultSet.next()) {
                BranchUser.MedicineScheduleDetails medicineScheduleDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.MedicineScheduleDetails.class);
                putDailyMedicineScheduleRow(merged, medicineScheduleDetails);
            }
        } catch (Exception ignored) {
        }

        for (BranchUser.MedicineScheduleDetails row :
                loadDailyMedicineScheduleFromAllocation(branchID, normalizedShed, normalizedDate)) {
            putDailyMedicineScheduleRow(merged, row);
        }
        return new ArrayList<>(merged.values());
    }

    private void putDailyMedicineScheduleRow(
            Map<String, BranchUser.MedicineScheduleDetails> merged,
            BranchUser.MedicineScheduleDetails row) {
        if (row == null) {
            return;
        }
        String key = row.getTransId();
        if (key == null || key.isBlank()) {
            key = String.join("|",
                    row.getItemId() == null ? "" : row.getItemId(),
                    row.getFlockId() == null ? "" : row.getFlockId(),
                    row.getShedNo() == null ? "" : row.getShedNo(),
                    row.getDateFrom() == null ? "" : row.getDateFrom());
        }
        merged.putIfAbsent(key, row);
    }

    private ArrayList<BranchUser.MedicineScheduleDetails> loadDailyMedicineScheduleFromAllocation(
            String branchID, String shedNo, String transDate) {
        ArrayList<BranchUser.MedicineScheduleDetails> rows = new ArrayList<>();
        if (branchID == null || branchID.isBlank() || shedNo == null || shedNo.isBlank()) {
            return rows;
        }
        Date scheduleDate = parseAllocationScheduleDate(transDate);
        if (scheduleDate == null) {
            return rows;
        }
        String shedSuffix = extractShedSuffix(shedNo);
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> queryRows = entityManager.createNativeQuery(
                            "SELECT a.FARM_CODE, a.ITEM_TYPE, a.ITEM_ID, a.FLOCK_ID, a.AGE, a.QTY, "
                                    + "TO_CHAR(a.DATE_FROM, 'DD-Mon-YYYY') AS DATE_FROM, a.UOM, a.SHED_NO, "
                                    + "a.INTAKE_MODE, a.PREPARED_BY, b.DESCRIPTION AS item_name, "
                                    + "b.SEGMENT1 AS item_code, a.TRANS_ID, 'N' AS allocate_status "
                                    + "FROM SUG.SUG_MAI_GPPS_ITEM_ALLOCATION a "
                                    + "LEFT JOIN mtl_system_items_b b "
                                    + "ON b.ORGANIZATION_ID = a.BRANCH_ID AND b.INVENTORY_ITEM_ID = a.ITEM_ID "
                                    + "WHERE a.BRANCH_ID = :branchId "
                                    + "AND UPPER(NVL(a.ITEM_TYPE, 'X')) IN ('MEDICINE', 'VACCINE', 'VACCINES', 'MEDICINES') "
                                    + "AND ( "
                                    + "  ( "
                                    + "    (UPPER(TRIM(NVL(a.SHED_NO, ' '))) = UPPER(TRIM(:shedNo)) "
                                    + "     OR UPPER(TRIM(NVL(a.SHED_NO, ' '))) = UPPER(TRIM(:shedSuffix))) "
                                    + "    AND TRUNC(:scheduleDate) BETWEEN TRUNC(a.DATE_FROM) "
                                    + "        AND TRUNC(NVL(a.DATE_TO, :scheduleDate)) "
                                    + "  ) "
                                    + "  OR ( "
                                    + "    a.PREPARED_BY LIKE 'MASTER_VACCINE|%' "
                                    + "    AND EXISTS ( "
                                    + "      SELECT 1 FROM sug.sug_mai_gpps_housing_shed t "
                                    + "      JOIN sug_organization_mv c ON t.farm_code = c.branch_code "
                                    + "      WHERE c.branch_id = a.BRANCH_ID "
                                    + "      AND t.flock_id = a.FLOCK_ID "
                                    + "      AND UPPER(TRIM(t.shed_no)) = UPPER(TRIM(:shedNo))) "
                                    + "  ) "
                                    + ")")
                    .setParameter("branchId", Long.valueOf(branchID.trim()))
                    .setParameter("scheduleDate", scheduleDate)
                    .setParameter("shedNo", shedNo.trim())
                    .setParameter("shedSuffix", shedSuffix)
                    .getResultList();
            for (Object[] row : queryRows) {
                BranchUser.MedicineScheduleDetails details = new BranchUser.MedicineScheduleDetails();
                details.setFarmCode(row[0] == null ? null : row[0].toString());
                details.setItemType(row[1] == null ? null : row[1].toString());
                details.setItemId(row[2] == null ? null : row[2].toString());
                details.setFlockId(row[3] == null ? null : row[3].toString());
                details.setAge(row[4] == null ? null : row[4].toString());
                details.setQty(row[5] == null ? null : row[5].toString());
                details.setDateFrom(row[6] == null ? null : row[6].toString());
                details.setUom(row[7] == null ? null : row[7].toString());
                details.setShedNo(row[8] == null ? null : row[8].toString());
                details.setIntakeMode(row[9] == null ? null : row[9].toString());
                details.setPreparedBy(row[10] == null ? null : row[10].toString());
                details.setItemName(row[11] == null ? null : row[11].toString());
                details.setItemCode(row[12] == null ? null : row[12].toString());
                details.setTransId(row[13] == null ? null : row[13].toString());
                details.setAllocateStatus(row[14] == null ? "N" : row[14].toString());
                rows.add(details);
            }
        } catch (Exception ignored) {
        }
        return rows;
    }
    @Override
    public String saveDailyMedicineVaccine(BranchRequest branchRequest, List<MultipartFile> imageFile) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        List<BranchRequest.SugMedicineVaccineDetails> data = new ArrayList<>();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugMedicineVaccineDetails details =
                        mapper.convertValue(item, BranchRequest.SugMedicineVaccineDetails.class);
                data.add(details);
            }
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        validateMedicineVaccineAgainstPrescribedAndStock(branchRequest, data);
        if (!data.isEmpty()) {
            for (BranchRequest.SugMedicineVaccineDetails sugMedicineVaccineDetails : data) {
                SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
                maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
                maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
                maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());
                maiGppsConsumptions.setFLOCK_ID(branchRequest.getFlockID());
                maiGppsConsumptions.setITEM_ID(Long.valueOf(sugMedicineVaccineDetails.getItemId()));
                maiGppsConsumptions.setUOM(sugMedicineVaccineDetails.getUom());
                maiGppsConsumptions.setQTY(new BigDecimal(sugMedicineVaccineDetails.getQty()));
                maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                //maiGppsConsumptions.setSEX(sugMortalityDetails.getBirdType());
                maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
                maiGppsConsumptions.setCREATION_DATE(new Date());
                maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
                maiGppsConsumptions.setTXN_TYPE(sugMedicineVaccineDetails.getItemType());
                maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
                sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
                sugMaiGppsItemAllocationRepositories.updateentry(sugMedicineVaccineDetails.getTransId());
            }

            try {String mortalityImage = null;
                if (imageFile != null && !imageFile.isEmpty()) {
                    for (MultipartFile data1 : imageFile) {
                        mortalityImage = fileStorageService.saveImage(data1, gppsObservationBatchDTO.getBRANCH_CODE(), Long.valueOf(branchRequest.getBatchID()), FileStorageCategory.MEDICINE);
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
        }
        return "200";
    }

    /**
     * Daily medicine/vaccine entry may only consume prescribed schedule lines, within primary on-hand stock.
     */
    private void validateMedicineVaccineAgainstPrescribedAndStock(BranchRequest branchRequest,
                                                                  List<BranchRequest.SugMedicineVaccineDetails> data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        String scheduleDate = branchRequest.getEntryDate();
        if (scheduleDate == null || scheduleDate.trim().isEmpty()) {
            scheduleDate = branchRequest.getTransDate();
        }
        ArrayList<BranchUser.MedicineScheduleDetails> prescribed = getDailyMedicineSchedule(
                branchRequest.getBranchID(), branchRequest.getShedNo(), scheduleDate);
        Map<String, BranchUser.MedicineScheduleDetails> prescribedByTransId = new HashMap<>();
        if (prescribed != null) {
            for (BranchUser.MedicineScheduleDetails row : prescribed) {
                if (row.getTransId() != null && !row.getTransId().trim().isEmpty()) {
                    prescribedByTransId.put(row.getTransId().trim(), row);
                }
            }
        }
        Map<Long, BigDecimal> requestedQtyByItemId = new LinkedHashMap<>();
        Map<Long, String> labelByItemId = new LinkedHashMap<>();
        for (BranchRequest.SugMedicineVaccineDetails line : data) {
            if (line.getTransId() == null || line.getTransId().trim().isEmpty()) {
                throw new IllegalArgumentException("Prescribed schedule reference is missing");
            }
            BranchUser.MedicineScheduleDetails scheduleRow = prescribedByTransId.get(line.getTransId().trim());
            if (scheduleRow == null) {
                throw new IllegalArgumentException("Only prescribed medicine/vaccine schedule items can be saved");
            }
            if (scheduleRow.getAllocateStatus() != null
                    && "Y".equalsIgnoreCase(scheduleRow.getAllocateStatus().trim())) {
                String label = scheduleRow.getItemName() != null ? scheduleRow.getItemName() : scheduleRow.getItemDesc();
                throw new IllegalArgumentException("Schedule item already completed for " + label);
            }
            if (line.getItemId() == null || scheduleRow.getItemId() == null
                    || !line.getItemId().trim().equals(scheduleRow.getItemId().trim())) {
                throw new IllegalArgumentException("Item does not match prescribed schedule");
            }
            if (line.getQty() == null || line.getQty().trim().isEmpty()) {
                throw new IllegalArgumentException("Quantity must be greater than zero");
            }
            BigDecimal qty = new BigDecimal(line.getQty().trim());
            if (qty.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero");
            }
            Long itemId = Long.valueOf(line.getItemId().trim());
            requestedQtyByItemId.merge(itemId, qty, BigDecimal::add);
            String label = scheduleRow.getItemName() != null ? scheduleRow.getItemName() : scheduleRow.getItemDesc();
            labelByItemId.putIfAbsent(itemId, label != null ? label : String.valueOf(itemId));
        }
        for (Map.Entry<Long, BigDecimal> entry : requestedQtyByItemId.entrySet()) {
            Float onHandQty = getOnHandStockQty(entry.getKey(), branchRequest.getBranchID());
            BigDecimal onHand = onHandQty == null ? BigDecimal.ZERO : BigDecimal.valueOf(onHandQty.doubleValue());
            if (entry.getValue().compareTo(onHand) > 0) {
                throw new IllegalArgumentException(
                        "Actual dosage cannot exceed on-hand stock for " + labelByItemId.get(entry.getKey())
                                + ". Requested " + strip(entry.getValue()) + ", on-hand " + strip(onHand));
            }
        }
    }

    @Override
    public ArrayList<BranchUser.PlacementInfoShedDetails> getShedReadyshedinfo(String branchID) {
        ArrayList<BranchUser.PlacementInfoShedDetails> shedDetailsArrayList = new ArrayList<BranchUser.PlacementInfoShedDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshedreadyshedinfo");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.PlacementInfoShedDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.PlacementInfoShedDetails.class);
                //shedDetails.setPlacementInfoLineDetails(getplacementlineinfo(branchID,shedDetails.getShedName()));
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public ArrayList<BranchUser.ShedDetailsReport> getShedDetailsReport(String branchID) {
        ArrayList<BranchUser.ShedDetailsReport> shedDetailsArrayList = new ArrayList<BranchUser.ShedDetailsReport>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getsheddetails_rpt");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.ShedDetailsReport shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedDetailsReport.class);
                shedDetails.setPlacementInfoLineDetails(getplacementlineinfo(branchID,shedDetails.getShedName()));
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        return shedDetailsArrayList;
    }

    @Override
    public MasterResultDto getshedready_medicine(String branchId) throws SQLException {
        MasterResultDto masterResultDto=new MasterResultDto();
        MasterResultDto.itemmaster appinfo = new MasterResultDto.itemmaster();
        ArrayList<MasterResultDto.itemmaster> Result = new ArrayList<MasterResultDto.itemmaster>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gpps_mob_pkg.getshedready_medicine");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        //storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branchId);

        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();
        System.out.println(branchId);
        while (resultSet.next()) {
            MasterResultDto.itemmaster pojo = null;
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet, MasterResultDto.itemmaster.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        masterResultDto.setItemmst(Result);
        return masterResultDto;
    }

    @Override
    public String saveEggWeightCapture(ArrayList<EggWeightCaptureDto> eggWeightCaptureDto) {
        try {
            for (EggWeightCaptureDto eggWeightCaptureDto1 : eggWeightCaptureDto) {
                SugGppsEggUnboxingModels sugGppsEggUnboxingModels = new SugGppsEggUnboxingModels();
                sugGppsEggUnboxingModels.setBRANCH_ID(eggWeightCaptureDto1.getBranchId());
                sugGppsEggUnboxingModels.setFLOCK(eggWeightCaptureDto1.getFlock());
                sugGppsEggUnboxingModels.setUNBOXING_DATE(getTxnDateString(eggWeightCaptureDto1.getDate(), fromdateFormat1));
                sugGppsEggUnboxingModels.setCRACK_EGGS(eggWeightCaptureDto1.getCrackEggs());
                sugGppsEggUnboxingModels.setDAMAGE_EGGS(eggWeightCaptureDto1.getDamageEggs());
                sugGppsEggUnboxingModels.setMISSING_EGGS(eggWeightCaptureDto1.getMissingEggs());
                sugGppsEggUnboxingModels.setTOTAL_CHECKED(eggWeightCaptureDto1.getTotalChecked());
                sugGppsEggUnboxingModels.setTOTAL_DEFECTED(eggWeightCaptureDto1.getTotalDefects());
                sugGppsEggUnboxingModels.setCREATED_BY(eggWeightCaptureDto1.getEmpCode());
                sugGppsEggUnboxingModels.setREMARKS(eggWeightCaptureDto1.getRemark());
                sugGppsEggUnboxingModels.setINSPECTOR_NAME(eggWeightCaptureDto1.getInspector());
                eggWeightCaptureRepository.save(sugGppsEggUnboxingModels);
            }
        } catch (Exception e) {
            return "201";
        }
        return "200";
    }

    @Override
    public ArrayList<BranchUser.EggWeightCapturePerson> getEggUnboxingPersonDtls(String branchID) {
        ArrayList<BranchUser.EggWeightCapturePerson> eggWeightCapturePersonArrayList = new ArrayList<BranchUser.EggWeightCapturePerson>();
        try {
            //StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.geteggunboxing_person_details");
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPSMOB_PKG.geteggunboxing_person_details");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.EggWeightCapturePerson eggWeightCapturePerson = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.EggWeightCapturePerson.class);

                eggWeightCapturePersonArrayList.add(eggWeightCapturePerson);
            }
        } catch (Exception e) {

        }
        return eggWeightCapturePersonArrayList;
    }


    public BranchUser.DailyEntryCompletedDetails getDailyShedEntryDetails(String branchID, String batchID, String flock, String shedNo) {
        BranchUser.DailyEntryCompletedDetails standardDetailsArrayList = new BranchUser.DailyEntryCompletedDetails();
        String Standard="";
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

              //  Standard=standardDetails.getFemaleWeight()+"~"+standardDetails.getMaleWeight()+"~"+standardDetails.getFemaleFeedPerWeek()+"~"+standardDetails.getMaleFeedPerWeek();
                return  standardDetails;
            }
        } catch (Exception e) {

        }
        return standardDetailsArrayList;
    }


    @Override
    public String saveEggQualityCapture(ArrayList<BranchRequest.SugEggQualityCaptureDetails> branchRequest) {
        try {
            for (BranchRequest.SugEggQualityCaptureDetails sugEggQualityCaptureDetails : branchRequest) {
                SugMaiEggQualityCapture sugMaiEggQualityCapture = new SugMaiEggQualityCapture();
                sugMaiEggQualityCapture.setPARENT_BRANCH_ID(Long.parseLong(sugEggQualityCaptureDetails.getParent_branch_id()));
                sugMaiEggQualityCapture.setPARENT_BRANCH_NAME(sugEggQualityCaptureDetails.getParent_branch_name());
                sugMaiEggQualityCapture.setBRANCH_ID(Long.parseLong(sugEggQualityCaptureDetails.getBranch_id()));
                sugMaiEggQualityCapture.setBRANCH_NAME(sugEggQualityCaptureDetails.getBranch_name());
                sugMaiEggQualityCapture.setFLOCK(sugEggQualityCaptureDetails.getFlock());
                sugMaiEggQualityCapture.setBREED(sugEggQualityCaptureDetails.getBreed());
                sugMaiEggQualityCapture.setTRANSACTION_DATE(getTxnDateString(sugEggQualityCaptureDetails.getTrans_date(),fromdateFormat1));
                sugMaiEggQualityCapture.setNO_OFSAMPLEEGG(Long.parseLong(sugEggQualityCaptureDetails.getNoofsampleegg()));
                sugMaiEggQualityCapture.setFERTILE(Long.parseLong(sugEggQualityCaptureDetails.getFertile()));
                sugMaiEggQualityCapture.setINFERTILE(Long.parseLong(sugEggQualityCaptureDetails.getInfertile()));
                sugMaiEggQualityCapture.setPRE_INCUBATION(Long.parseLong(sugEggQualityCaptureDetails.getPreincubation()));
                sugMaiEggQualityCapture.setYOLK_MOTTLING(Long.parseLong(sugEggQualityCaptureDetails.getYolkmottling()));
                sugMaiEggQualityCapture.setMEAT_SPOT(Long.parseLong(sugEggQualityCaptureDetails.getMeatspot()));
                sugMaiEggQualityCapture.setBLOOD_SPOT(Long.parseLong(sugEggQualityCaptureDetails.getBloodspot()));
                sugMaiEggQualityCaptureRepository.save(sugMaiEggQualityCapture);
            }
        } catch (Exception e) {
            return "201";
        }
        return "200";
    }

    @Override
    public ArrayList<BranchUser.IfftApprovalHdrDetails> getIfftApprovalHdrDetails(String branchID) {
        ArrayList<BranchUser.IfftApprovalHdrDetails> eggWeightCapturePersonArrayList = new ArrayList<BranchUser.IfftApprovalHdrDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getIfft");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.IfftApprovalHdrDetails eggWeightCapturePerson = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.IfftApprovalHdrDetails.class);
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                // Parse the string into LocalDateTime
                LocalDateTime dateTime = LocalDateTime.parse(eggWeightCapturePerson.getTXN_DATE(), inputFormatter);

                // Example: Convert to another format (ISO or custom)
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
                String formattedDate = dateTime.format(outputFormatter);
                eggWeightCapturePerson.setTXN_DATE(formattedDate);
                eggWeightCapturePerson.setITEMS(getIfftApprovalDtlDetails(eggWeightCapturePerson.getTXN_HEADER_ID(),eggWeightCapturePerson.getDEVICE_ID()));
                eggWeightCapturePersonArrayList.add(eggWeightCapturePerson);
            }
        } catch (Exception e) {

        }
        return eggWeightCapturePersonArrayList;
    }
    public ArrayList<BranchUser.IfftApprovalDtlDetails> getIfftApprovalDtlDetails(String headerId,String deviceId) {
        ArrayList<BranchUser.IfftApprovalDtlDetails> eggWeightCapturePersonArrayList = new ArrayList<BranchUser.IfftApprovalDtlDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getIfftDtl");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, headerId);
            storedProcedureQuery.setParameter(2, deviceId);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.IfftApprovalDtlDetails eggWeightCapturePerson = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.IfftApprovalDtlDetails.class);
                eggWeightCapturePersonArrayList.add(eggWeightCapturePerson);
            }
        } catch (Exception e) {

        }
        return eggWeightCapturePersonArrayList;
    }
    @Override
    public String saveIfftApproval(BranchRequest.SugIfftApprovalDetails branchRequest) {
        String fromdateFormat = "DD-MM-YYYY hh:mm:ss";
        String fromdateFormat1 = "DD-MMM-YYYY";
        String isvalid="";
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gpps_mob_pkg.ifftstaus");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(8, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(9, String.class, ParameterMode.OUT);
            storedProcedureQuery.setParameter(1, branchRequest.getHeader_id());
            storedProcedureQuery.setParameter(2, branchRequest.getOutpass_no());
            storedProcedureQuery.setParameter(3, branchRequest.getDate());
            storedProcedureQuery.setParameter(4,branchRequest.getStatus());
            storedProcedureQuery.setParameter(5,branchRequest.getIn_or_out());
            storedProcedureQuery.setParameter(6,branchRequest.getToFarmId());
            storedProcedureQuery.setParameter(7,branchRequest.getFromFarmId());
            storedProcedureQuery.setParameter(8,branchRequest.getRemarks());
            storedProcedureQuery.execute();
            String output = (String) storedProcedureQuery.getOutputParameterValue(7);
            if (output.trim().equalsIgnoreCase("1")) {
                isvalid = "true";
            } else {
                isvalid = "false";
            }
        } catch (Exception e) {

        }
        return "200";
    }

    @Override
    public ArrayList<BranchUser.ReasonMaster> getReasonMasterDetails(String branchID) {
        ArrayList<BranchUser.ReasonMaster> eggWeightCapturePersonArrayList = new ArrayList<BranchUser.ReasonMaster>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getreasonmaster");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            //storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            //storedProcedureQuery.setParameter(2, deviceId);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.ReasonMaster eggWeightCapturePerson = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ReasonMaster.class);
                eggWeightCapturePersonArrayList.add(eggWeightCapturePerson);
            }
        } catch (Exception e) {

        }
        return eggWeightCapturePersonArrayList;
    }
    @Override
    public String saveOthersEntryDetails(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        BranchRequest.SugCloseDetails data = new BranchRequest.SugCloseDetails();
        List<SugGppsObservationBatchDTO> batchDTOS = getBatchDetails(branchRequest.getBatchID());
        /*if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugFeedAllocationDetails details =
                        mapper.convertValue(item, BranchRequest.SugFeedAllocationDetails.class);
                data.add(details);
            }
        }*/
        if (rawData != null) {
            data = mapper.convertValue(rawData, BranchRequest.SugCloseDetails.class);
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO = batchDTOS.get(0);
        //if (!data.()) {

        SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
        maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
        maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
        maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

        // maiGppsConsumptions.setQTY(Long.valueOf(sugCullingDetails.getMaleBirdsCount()));
        //maiGppsConsumptions.setWEIGHT(BigDecimal.valueOf(Double.parseDouble(sugCullingDetails.getMaleBirdsWeight())));
        maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
        maiGppsConsumptions.setREMARKS(data.getRemarks());
        maiGppsConsumptions.setLIGTHING_START_HRS(data.getLightStartTime());
        maiGppsConsumptions.setLIGTHING_END_HRS(data.getLightEndTime());
        maiGppsConsumptions.setSANITIZATION_START_HRS(data.getSanitizationStartTime());
        maiGppsConsumptions.setSANITIZATION_END_HRS(data.getSanitizationEndTime());
        maiGppsConsumptions.setFEED_START_TIME(data.getFeedStartTime());
        maiGppsConsumptions.setFEED_END_TIME(data.getFeedEndTime());
        maiGppsConsumptions.setLIGHTING_HRS(data.getLightingHrs());
        maiGppsConsumptions.setCLEANING_HRS(data.getCleanUpHrs());
        maiGppsConsumptions.setTEMP_MAX(Double.parseDouble(data.getTempMax()));
        maiGppsConsumptions.setTEMP_MIN(Double.parseDouble(data.getTempMin()));
        maiGppsConsumptions.setCREATION_DATE(new Date());
        maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
        maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
        maiGppsConsumptions.setDEBEAKING(data.getDebeaking());
        maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
        maiGppsConsumptions.setTXN_DATE(getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1));
        maiGppsConsumptions.setTXN_TYPE("OTHERS");
        sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);
        //}

        return "200";
    }

    @Override
    public ArrayList<BranchUser> getTransportBranch(BranchRequest branchRequest) {
        ArrayList<BranchUser> branchUserArrayList = new ArrayList<BranchUser>();
        try {
            //StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.get_transload_branch_dtls");
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPSMOB_PKG.get_transload_branch_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            // storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchRequest.getUserCode());
            //storedProcedureQuery.setParameter(2, branchRequest.getUserType());
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser branchUser = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.class);
                // branchUser.setUserDetails(getRegisteredBranchUsers(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType(), branchUser.getBranchName()));
                // branchUser.setBranchUserDetails(getSupervisorNewDetails(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType()));
               // branchUser.setFlockDetails(getFlockDetails(String.valueOf(branchUser.getBranchID())));
                branchUserArrayList.add(branchUser);
            }
        } catch (Exception e) {

        }
        return branchUserArrayList;
    }

    @Override
    public ArrayList<BranchUser.FarmFlockVaccineDetails> getVaccineScheduleDetails(String branchID) {
        ArrayList<BranchUser.FarmFlockVaccineDetails> eggWeightCapturePersonArrayList = new ArrayList<BranchUser.FarmFlockVaccineDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getfarmflockddtls");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            //storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            //storedProcedureQuery.setParameter(2, deviceId);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.FarmFlockVaccineDetails eggWeightCapturePerson = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.FarmFlockVaccineDetails.class);
                eggWeightCapturePerson.setVaccineDetails(getVaccineDetails(branchID,eggWeightCapturePerson.getAge()));
                eggWeightCapturePersonArrayList.add(eggWeightCapturePerson);
            }
        } catch (Exception e) {

        }
        enrichVaccineScheduleSavedStatus(branchID, eggWeightCapturePersonArrayList);
        return eggWeightCapturePersonArrayList;
    }

    private ArrayList<BranchUser.VaccineDetails> getVaccineDetails(String branchID, String age) {
        ArrayList<BranchUser.VaccineDetails> branchUserArrayList = new ArrayList<BranchUser.VaccineDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.get_vaccine_branch_dtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
             storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, age);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.VaccineDetails branchUser = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.VaccineDetails.class);
                // branchUser.setUserDetails(getRegisteredBranchUsers(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType(), branchUser.getBranchName()));
                // branchUser.setBranchUserDetails(getSupervisorNewDetails(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType()));
                // branchUser.setFlockDetails(getFlockDetails(String.valueOf(branchUser.getBranchID())));
                branchUserArrayList.add(branchUser);
            }
        } catch (Exception e) {

        }
        return branchUserArrayList;
    }
    public FarmResultDto FARMERSERVICECHARGES(String branch_ID) throws SQLException {
        FarmResultDto farmResultDto=new FarmResultDto();
        FarmResultDto.farmerservicecharge appinfo = new FarmResultDto.farmerservicecharge();
        ArrayList<FarmResultDto.farmerservicecharge> Result = new ArrayList<FarmResultDto.farmerservicecharge>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gpps_mob_pkg.farmerservicecharge");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();
        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet, FarmResultDto.farmerservicecharge.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        farmResultDto.setServicechargemst(Result);
        return farmResultDto;
    }

    @Override
    public ArrayList<BranchUser.VaccineGivenDetails> getVaccineGivendtls(String branchID,String flockID) {
        ArrayList<BranchUser.VaccineGivenDetails> branchUserArrayList = new ArrayList<BranchUser.VaccineGivenDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getVaccineGivendtls");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchID);
            storedProcedureQuery.setParameter(2, flockID);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);

            while (resultSet.next()) {
                BranchUser.VaccineGivenDetails branchUser = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.VaccineGivenDetails.class);
                // branchUser.setUserDetails(getRegisteredBranchUsers(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType(), branchUser.getBranchName()));
                // branchUser.setBranchUserDetails(getSupervisorNewDetails(String.valueOf(branchUser.getBranchID()), branchRequest.getUserType()));
                // branchUser.setFlockDetails(getFlockDetails(String.valueOf(branchUser.getBranchID())));
                branchUserArrayList.add(branchUser);
            }
        } catch (Exception e) {

        }
        return branchUserArrayList;
    }

    @Override
    public ArrayList<BranchUser.IssueReturnDetails> getIssueReturndtls(String branchId) {
        ArrayList<BranchUser.IssueReturnDetails> eggWeightCapturePersonArrayList = new ArrayList<BranchUser.IssueReturnDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getIssueReturndtls");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
           // storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, branchId);

            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);

            while (resultSet.next()) {
                BranchUser.IssueReturnDetails eggWeightCapturePerson = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.IssueReturnDetails.class);
                eggWeightCapturePersonArrayList.add(eggWeightCapturePerson);
            }
        } catch (Exception e) {

        }
        return eggWeightCapturePersonArrayList;
    }

    @Override
    public String saveIssueReturnApproval(BranchRequest branchRequest) {
        try {
            sugMaiBreederDailyEntryRepository.updateApprovalEntry(branchRequest.getReportId(),branchRequest.getStatus(),branchRequest.getRemarks()+" - "+branchRequest.getUserCode());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return "200";
    }
    @Override
    public ArrayList<BranchUser.FarmFlockDetails> getDayCloseFlockDetails(String branchID) {
        // BranchUser.FeedAllocationDetails details = new BranchUser.FeedAllocationDetails();
        ArrayList<BranchUser.FarmFlockDetails> shedDetailsArrayList = new ArrayList<BranchUser.FarmFlockDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getfarmdaycloseflockddtls");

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
              //  shedDetails.setFarmShedDetails(getshedwise_birdsdtls(branchID,shedDetails.getFlock()));
                 shedDetails.setFarmDayCloseShedDetails(getfarmdayclosesheddetails(branchID,shedDetails.getFlock(),shedDetails.getEntryDate()));
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        //  details.setFarmFlockDetails(shedDetailsArrayList);
        //  details.setGardeMstDetails(getgrademst(branchID));
        return shedDetailsArrayList;
    }

    private ArrayList<BranchUser.DayCloseShedDetails> getfarmdayclosesheddetails(String branchID, String flock, String entryDate) {
        ArrayList<BranchUser.DayCloseShedDetails> shedDetailsArrayList = new ArrayList<BranchUser.DayCloseShedDetails>();
        try {
            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getfarmdaycloseshedddtls");

            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, entryDate);
            storedProcedureQuery.setParameter(2, branchID);
            storedProcedureQuery.setParameter(3, flock);
            storedProcedureQuery.execute();
            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

            while (resultSet.next()) {
                BranchUser.DayCloseShedDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.DayCloseShedDetails.class);
                shedDetailsArrayList.add(shedDetails);
            }
        } catch (Exception e) {

        }
        //  details.setFarmFlockDetails(shedDetailsArrayList);
        //  details.setGardeMstDetails(getgrademst(branchID));
        return shedDetailsArrayList;
    }
    @Override
    public String saveDayCloseConfirm(BranchRequest branchRequest) {
     /*   List<BranchRequest.SugFeedDetails> data=new ArrayList<>();
        data= (List<BranchRequest.SugFeedDetails>) branchRequest.getData();
*/
        Object rawData = branchRequest.getData();
        BranchRequest.SugCloseDetails data = new BranchRequest.SugCloseDetails();
        List<SugGppsObservationBatchDTO> batchDTOS = new ArrayList<>();
        if (branchRequest.getBatchID() != null && !branchRequest.getBatchID().isEmpty()
                && !"null".equalsIgnoreCase(branchRequest.getBatchID())) {
            try {
                batchDTOS = getBatchDetails(branchRequest.getBatchID());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        /*if (rawData instanceof List<?>) {
            for (Object item : (List<?>) rawData) {
                // Convert each LinkedHashMap into SugFeedDetails
                BranchRequest.SugFeedAllocationDetails details =
                        mapper.convertValue(item, BranchRequest.SugFeedAllocationDetails.class);
                data.add(details);
            }
        }*/
        if (rawData != null) {
            data = mapper.convertValue(rawData, BranchRequest.SugCloseDetails.class);
        }
        SugGppsObservationBatchDTO gppsObservationBatchDTO;
        if (batchDTOS == null || batchDTOS.isEmpty()) {
            gppsObservationBatchDTO = new SugGppsObservationBatchDTO(
                    branchRequest.getFlockID(),
                    branchRequest.getShedNo(),
                    null,
                    null,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO);
        } else {
            gppsObservationBatchDTO = batchDTOS.get(0);
        }
        if (gppsObservationBatchDTO.getFLOCK_NO() == null || gppsObservationBatchDTO.getFLOCK_NO().isEmpty()) {
            gppsObservationBatchDTO.setFLOCK_NO(branchRequest.getFlockID());
        }

        SugMaiGppsConsumptions maiGppsConsumptions = new SugMaiGppsConsumptions();
        maiGppsConsumptions.setFARM_CODE(gppsObservationBatchDTO.getBRANCH_CODE());
        maiGppsConsumptions.setFLOCK_ID(gppsObservationBatchDTO.getFLOCK_NO());
        //maiGppsConsumptions.setSHED_CODE(branchRequest.getShedNo());

        if (branchRequest.getBatchID() != null && !branchRequest.getBatchID().isEmpty()) {
            try {
                maiGppsConsumptions.setBATCH_ID(Long.valueOf(branchRequest.getBatchID()));
            } catch (NumberFormatException ignored) {
            }
        }
        maiGppsConsumptions.setCREATION_DATE(new Date());
        if (branchRequest.getLatitude() != null && !branchRequest.getLatitude().isEmpty()) {
            try {
                maiGppsConsumptions.setLATITUDE(Float.parseFloat(branchRequest.getLatitude()));
            } catch (NumberFormatException ignored) {
            }
        }
        if (branchRequest.getLongitude() != null && !branchRequest.getLongitude().isEmpty()) {
            try {
                maiGppsConsumptions.setLONGITUDE(Float.parseFloat(branchRequest.getLongitude()));
            } catch (NumberFormatException ignored) {
            }
        }
        maiGppsConsumptions.setCREATED_BY(branchRequest.getUserCode());
        if (branchRequest.getBranchID() != null && !branchRequest.getBranchID().isEmpty()) {
            try {
                maiGppsConsumptions.setBRANCH_ID(Long.valueOf(branchRequest.getBranchID()));
            } catch (NumberFormatException ignored) {
            }
        }
        Date txnDate = getTxnDateString(branchRequest.getEntryDate(),fromdateFormat1);
        if (txnDate == null) {
            txnDate = new Date();
        }
        maiGppsConsumptions.setTXN_DATE(txnDate);
        maiGppsConsumptions.setTXN_TYPE("DAY_CLOSE_CONFIRM");
        maiGppsConsumptions.setSTATUS("N");
        long flockAge = getFlockShedAge(gppsObservationBatchDTO.getFLOCK_NO(), branchRequest.getShedNo(), branchRequest);
        maiGppsConsumptions.setAGE(Long.valueOf(branchRequest.getAge()));
        SugMaiGppsConsumptions savedDayClose = sugMaiGppsConsumptionsRepositories.save(maiGppsConsumptions);

        Calendar cal = Calendar.getInstance();
        cal.setTime(txnDate);
        if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
            SugMaiGppsConsumptions wbcConsumptions = new SugMaiGppsConsumptions();
            wbcConsumptions.setFARM_CODE(maiGppsConsumptions.getFARM_CODE());
            wbcConsumptions.setFLOCK_ID(maiGppsConsumptions.getFLOCK_ID());
            wbcConsumptions.setSHED_CODE(maiGppsConsumptions.getSHED_CODE());
            wbcConsumptions.setBATCH_ID(maiGppsConsumptions.getBATCH_ID());
            wbcConsumptions.setLINE_NO(maiGppsConsumptions.getLINE_NO());
            wbcConsumptions.setCREATION_DATE(new Date());
            wbcConsumptions.setLATITUDE(maiGppsConsumptions.getLATITUDE());
            wbcConsumptions.setLONGITUDE(maiGppsConsumptions.getLONGITUDE());
            wbcConsumptions.setCREATED_BY(maiGppsConsumptions.getCREATED_BY());
            wbcConsumptions.setBRANCH_ID(maiGppsConsumptions.getBRANCH_ID());
            wbcConsumptions.setTXN_DATE(txnDate);
            wbcConsumptions.setTXN_TYPE("WBC");
            wbcConsumptions.setSTATUS("N");
            wbcConsumptions.setAGE(maiGppsConsumptions.getAGE());
            sugMaiGppsConsumptionsRepositories.save(wbcConsumptions);
        }
        final Date txnDateToPost = txnDate;
        final long flockAgeToPost = flockAge;
        final String farmCode = maiGppsConsumptions.getFARM_CODE();
        final String flockId = maiGppsConsumptions.getFLOCK_ID();
        final Long batchId = maiGppsConsumptions.getBATCH_ID();
        final String dateStr = branchRequest.getEntryDate() != null && !branchRequest.getEntryDate().isBlank()
                ? branchRequest.getEntryDate()
                : new SimpleDateFormat("dd-MMM-yyyy").format(txnDate);

        CompletableFuture.runAsync(() -> {
            boolean dayCloseSuccess = false;
            boolean adjustmentSuccess = false;

            // 1. Post Day Close Daily Entry
            try {
                StoredProcedureQuery spDayClose = entityManager.createStoredProcedureQuery("sug_mai_gpps_mob_pkg.post_day_close_daily_entry");
                spDayClose.registerStoredProcedureParameter(1, String.class, ParameterMode.OUT);
                spDayClose.registerStoredProcedureParameter(2, String.class, ParameterMode.OUT);
                spDayClose.registerStoredProcedureParameter(3, String.class, ParameterMode.OUT);
                spDayClose.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
                spDayClose.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
                spDayClose.registerStoredProcedureParameter(6, Long.class, ParameterMode.IN);
                spDayClose.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);

                spDayClose.setParameter(4, farmCode);
                spDayClose.setParameter(5, flockId);
                spDayClose.setParameter(6, batchId);
                spDayClose.setParameter(7, dateStr);
                spDayClose.execute();
                dayCloseSuccess = true;
                System.out.println("sug_mai_gpps_mob_pkg.post_day_close_daily_entry executed successfully");
            } catch (Exception ex) {
                System.err.println("Error calling post_day_close_daily_entry: " + ex.getMessage());
                ex.printStackTrace();
            }

            // 2. Post Adjustment Daily Entry (Only if post_day_close_daily_entry succeeded)
            if (dayCloseSuccess) {
                try {
                    StoredProcedureQuery spAdjustment = entityManager.createStoredProcedureQuery("sug_mai_gpps_mob_pkg.post_adjustment_daily_entry");
                    spAdjustment.registerStoredProcedureParameter(1, String.class, ParameterMode.OUT);
                    spAdjustment.registerStoredProcedureParameter(2, String.class, ParameterMode.OUT);
                    spAdjustment.registerStoredProcedureParameter(3, String.class, ParameterMode.OUT);
                    spAdjustment.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
                    spAdjustment.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
                    spAdjustment.registerStoredProcedureParameter(6, Long.class, ParameterMode.IN);
                    spAdjustment.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);

                    spAdjustment.setParameter(4, farmCode);
                    spAdjustment.setParameter(5, flockId);
                    spAdjustment.setParameter(6, batchId);
                    spAdjustment.setParameter(7, dateStr);
                    spAdjustment.execute();
                    adjustmentSuccess = true;
                    System.out.println("sug_mai_gpps_mob_pkg.post_adjustment_daily_entry executed successfully");
                } catch (Exception ex) {
                    System.err.println("Error calling post_adjustment_daily_entry: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }

            // 3. Post Culling Daily Entry (Only if post_adjustment_daily_entry succeeded)
            if (adjustmentSuccess) {
                try {
                    StoredProcedureQuery spCulling = entityManager.createStoredProcedureQuery("sug_mai_gpps_mob_pkg.post_culling_daily_entry");
                    spCulling.registerStoredProcedureParameter(1, String.class, ParameterMode.OUT);
                    spCulling.registerStoredProcedureParameter(2, String.class, ParameterMode.OUT);
                    spCulling.registerStoredProcedureParameter(3, String.class, ParameterMode.OUT);
                    spCulling.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
                    spCulling.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
                    spCulling.registerStoredProcedureParameter(6, Long.class, ParameterMode.IN);
                    spCulling.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);

                    spCulling.setParameter(4, farmCode);
                    spCulling.setParameter(5, flockId);
                    spCulling.setParameter(6, batchId);
                    spCulling.setParameter(7, dateStr);
                    spCulling.execute();
                    System.out.println("sug_mai_gpps_mob_pkg.post_culling_daily_entry executed successfully");
                } catch (Exception ex) {
                    System.err.println("Error calling post_culling_daily_entry: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }

            if (!dayCloseSuccess) {
                try {
                    postSavedDayCloseToDailyEntry(savedDayClose, branchRequest, gppsObservationBatchDTO, txnDateToPost, flockAgeToPost);
                } catch (Exception e) {
                    System.err.println("Error in fallback postSavedDayCloseToDailyEntry: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                markDayClosePosted(savedDayClose.getTRANS_ID());
            }
        });

        return "200";
    }
    public String get_pmlmortality_status(String date,String flockid,String shed) {
        try {
            Object result = entityManager
                    .createNativeQuery("SELECT SUG_MAI_GPPS_MOB_PKG.get_pmlmortality_status(:date,:flockid,:shed) FROM dual")
                    .setParameter("date", date)
                    .setParameter("flockid", flockid)
                    .setParameter("shed", shed)
                    .getSingleResult();
            return result != null ? result.toString() : "N";
        } catch (Exception e) {
            e.printStackTrace();
            return "N";
        }
    }
    public String get_eggdailynotcomplete_status(String date,String flockid,String shed) {
        try {
            Object result = entityManager
                    .createNativeQuery("SELECT SUG_MAI_GPPS_MOB_PKG.get_eggdailynotcomplete_status(:date,:flockid,:shed) FROM dual")
                    .setParameter("date", date)
                    .setParameter("flockid", flockid)
                    .setParameter("shed", shed)
                    .getSingleResult();
            return result != null ? result.toString() : "N";
        } catch (Exception e) {
            e.printStackTrace();
            return "N";
        }
    }

    public String get_hatcheggmant_status(String date,String flockid,String shed) {
        try {
            Object result = entityManager
                    .createNativeQuery("SELECT SUG_MAI_GPPS_MOB_PKG.get_hatcheggmant_status(:date,:flockid,:shed) FROM dual")
                    .setParameter("date", date)
                    .setParameter("flockid", flockid)
                    .setParameter("shed", shed)
                    .getSingleResult();
            return result != null ? result.toString() : "N";
        } catch (Exception e) {
            e.printStackTrace();
            return "N";
        }
    }

    private ArrayList<MortalitySavedBirdsDto> getMortalitySavedBirds(
            String shedCode,
            String txnDate) {

        ArrayList<MortalitySavedBirdsDto> mortalitySavedBirdsDtoArrayList =
                new ArrayList<>();
        try {
            StoredProcedureQuery storedProcedureQuery =
                    entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getMortalityDetails");
            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
            storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
            storedProcedureQuery.setParameter(1, txnDate);
            storedProcedureQuery.setParameter(2, shedCode);
            storedProcedureQuery.execute();
            ResultSet resultSet =
                    (ResultSet) storedProcedureQuery.getOutputParameterValue(3);
            while (resultSet.next()) {
                MortalitySavedBirdsDto details =
                        ResultSetMapper.mapResultSetToObject(
                                resultSet,
                                MortalitySavedBirdsDto.class
                        );
                mortalitySavedBirdsDtoArrayList.add(details);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mortalitySavedBirdsDtoArrayList;
    }

    @Override
    public BranchUser.GetMortalityDetails getMortalityDetails(BranchRequest branchRequest) {
        BranchUser.GetMortalityDetails response =
                new BranchUser.GetMortalityDetails();
        try {
// 1. Get shed-wise bird details
            ArrayList<BranchUser.ShedWiseBirdsDetails> shedWiseBirdsDetails =
                    getshedwise_birdsdtls(branchRequest);
// 2. Get already saved mortality details
            ArrayList<MortalitySavedBirdsDto> mortalitySavedBirdsDetails =
                    getMortalitySavedBirds(
                            branchRequest.getShedNo(),
                            branchRequest.getEntryDate()
                    );
// 3. Set both into single response
            response.setShedWiseBirdsDetails(shedWiseBirdsDetails);
            response.setMortalityBirdsDetails(mortalitySavedBirdsDetails);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return response;
    }

//    @Override
//    public ArrayList<BranchUser.GetMortalityDetails> getMortalityDetails(BranchRequest branchRequest) {
//        ArrayList<BranchUser.ShedWiseFeedBirdsDetails> shedBirsDetailsArrayList = new ArrayList<BranchUser.ShedWiseFeedBirdsDetails>();
//        ArrayList<BranchUser.ShedWiseFeedDetails> shedDetailsArrayList = new ArrayList<BranchUser.ShedWiseFeedDetails>();
//        try {
//            StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("SUG_MAI_GPPS_MOB_PKG.getshedwise_feeddtls");
//            storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
//            storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
//            storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
//            storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
//            storedProcedureQuery.registerStoredProcedureParameter(5, ArrayList.class, ParameterMode.REF_CURSOR);
//            storedProcedureQuery.setParameter(1, branchRequest.getBranchID());
//            storedProcedureQuery.setParameter(2, branchRequest.getShedNo());
//            storedProcedureQuery.setParameter(3, branchRequest.getFlockID());
//            storedProcedureQuery.setParameter(4, branchRequest.getEntryDate());
//            storedProcedureQuery.execute();
//            ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(5);
//
//            while (resultSet.next()) {
//                BranchUser.ShedWiseFeedDetails shedDetails = ResultSetMapper.mapResultSetToObject(resultSet, BranchUser.ShedWiseFeedDetails.class);
//
//                shedDetailsArrayList.add(shedDetails);
//            }
//            // Use a Set to collect unique bird types
//            Set<String> uniqueBirdTypes = new LinkedHashSet<>();
//            for (BranchUser.ShedWiseFeedDetails b : shedDetailsArrayList) {
//                uniqueBirdTypes.add(b.getBirdType());
//            }
//
//            // Convert back to list if needed
//            List<String> uniqueBirdList = new ArrayList<>(uniqueBirdTypes);
//            for (String birdType : uniqueBirdList) {
//                System.out.println("Bird Type: " + birdType);
//                BranchUser.ShedWiseFeedBirdsDetails shedWiseFeedBirdsDetails = new BranchUser.ShedWiseFeedBirdsDetails();
//                shedWiseFeedBirdsDetails.setBirdType(birdType);
//                ArrayList<BranchUser.ShedWiseFeedDetails> shedDetailsArray = new ArrayList<BranchUser.ShedWiseFeedDetails>();
//                for (BranchUser.ShedWiseFeedDetails b : shedDetailsArrayList) {
//
//                    if (b.getBirdType().equalsIgnoreCase(birdType)) {
//                        shedDetailsArray.add(b);
//
//                    }
//                }
//                shedWiseFeedBirdsDetails.setFeedDetails(shedDetailsArray);
//                shedWiseFeedBirdsDetails.setFeedEntryMadeDetails(getShedWiseFeedMadeDetails(branchRequest,shedWiseFeedBirdsDetails.getBirdType()));
//                shedBirsDetailsArrayList.add(shedWiseFeedBirdsDetails);
//
//            }
//
//        } catch (Exception e) {
//
//        }
//        return shedBirsDetailsArrayList;
//    }
}
