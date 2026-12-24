package com.suguna.breeder_revamp.service;

import com.suguna.breeder_revamp.components.FileStorageService;
import com.suguna.breeder_revamp.dto.*;
import com.suguna.breeder_revamp.entities.FeedbackMaster;
import com.suguna.breeder_revamp.entities.ShedReadyHeader;
import com.suguna.breeder_revamp.entities.ShedReadyLines;
import com.suguna.breeder_revamp.enums.FileStorageCategory;
import com.suguna.breeder_revamp.repositories.FeedMstRepositories;
import com.suguna.breeder_revamp.repositories.ShedReadyHeaderRepositories;
import com.suguna.breeder_revamp.repositories.ShedReadyLineRepositories;
import com.suguna.breeder_revamp.response.ApiResponseList;
import com.suguna.breeder_revamp.response.Response;
import com.suguna.breeder_revamp.utils.ResultSetMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class ShedReadyServiceImpl  implements ShedReadyService {
    private final Map<String, ArrayList<ShedReadyDto.itemmaster>> medicineCache = new ConcurrentHashMap<>();
    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    @Autowired
    DataSource dataSource;
    @Autowired
    FeedMstRepositories feedMstRepositories;
    @Autowired
    ShedReadyHeaderRepositories shedReadyHeaderRepositories;
    @Autowired
    ShedReadyLineRepositories shedReadyLineRepositories;
    @Autowired
    FileStorageService fileStorageService;
    @Autowired
    InventoryService inventoryService;

    @Autowired
    EntityManager entityManager;

    @Override
    public ResponseEntity<ApiResponseList<ShedReadyDto>> getShedReadyQuestion(String farmCode, String feedbackRef, String language, String shedCode) {
        // Query the repository (DB/view) using the provided filters
        List<FeedbackMaster> feedbackMasterList = feedMstRepositories.findByFeedbackRefAndLanguage(feedbackRef, language);

        // Current behavior: 404 if nothing found
        if (feedbackMasterList.isEmpty()) {
            return Response.buildSingleResponseList("Failure", HttpStatus.NOT_FOUND, "Not Found", null);
        }

        // Map entities -> DTOs
        List<ShedReadyDto> feedbackMstDtoList = new ArrayList<>();

        ShedReadyHeader shedReadyHeaders = shedReadyHeaderRepositories
                .findByFarmCodeAndFarmerStatusAndShedCode(farmCode, "NO", shedCode);

        if (shedReadyHeaders == null) {
            shedReadyHeaders = shedReadyHeaderRepositories.findByFarmCodeAndFarmerStatusAndManagerStatusAndShedCode(farmCode, "YES", "NO", shedCode);
            if (shedReadyHeaders == null) {
                shedReadyHeaders = shedReadyHeaderRepositories.findByFarmCodeAndFarmerStatusAndManagerStatusAndShedCode(farmCode, "YES", "YES", shedCode);
            }
        }

        // Optimization: Fetch all shed ready lines at once to avoid N+1 DB queries inside the loop
        Map<Long, ShedReadyLines> linesMap = new HashMap<>();
        if (shedReadyHeaders != null) {
            List<ShedReadyLines> linesList = shedReadyLineRepositories.findByTransId(shedReadyHeaders.getTransId());
            if (linesList != null) {
                for (ShedReadyLines line : linesList) {
                    if (line.getActivityId() != null) {
                        linesMap.put(line.getActivityId(), line);
                    }
                }
            }
        }

        // Pre-fetch all medicine details in parallel for missing cache keys (drastically speeds up initial call)
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (FeedbackMaster feedbackMaster : feedbackMasterList) {
            String qId = String.valueOf(feedbackMaster.getQuestionId());
            String key = farmCode + "_" + qId;
            if (!medicineCache.containsKey(key)) {
                futures.add(CompletableFuture.runAsync(() -> {
                    getshedready_question_medicine(farmCode, qId);
                }, executorService));
            }
        }

        if (!futures.isEmpty()) {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }

        for (FeedbackMaster feedbackMaster : feedbackMasterList) {
            boolean isSubmitted = false;
            Date submittedDate = null;
            String status = "";
            String remarks = "";
            String value = "";
            String uom = "";
            if (shedReadyHeaders != null) {
                ShedReadyLines shedReadyLines = linesMap.get((long) feedbackMaster.getQuestionId());
                if (shedReadyLines != null) {
                    isSubmitted = true;
                    submittedDate = shedReadyLines.getCreationDate();
                    status = (shedReadyLines.getManagerStatus().equals("NO") ? "PENDING" : (shedReadyLines.getManagerStatus().equals("A") ? "APPROVED" : "REJECTED"));
                    remarks = shedReadyLines.getManagerComments();
                    value = String.valueOf(shedReadyLines.getValue());
                    uom = shedReadyLines.getUom();
                }
            }

            feedbackMstDtoList.add(
                    ShedReadyDto.builder()
                            .ledgerId(feedbackMaster.getLedgerId())
                            .categoryId(feedbackMaster.getCategoryId())
                            .category(feedbackMaster.getCategory())
                            .userType(feedbackMaster.getUserType())
                            .feedbackRef(feedbackMaster.getFeedbackRef())
                            .question(feedbackMaster.getQuestion())
                            .questionId(feedbackMaster.getQuestionId())
                            .questionSeq(feedbackMaster.getQuestionSeq())
                            .submitted(isSubmitted)
                            .submittedDate(submittedDate)
                            .status(status)
                            .remarks(remarks)
                            .value(value)
                            .uom(uom)
                            .inputMandatory(feedbackMaster.getInputMandatory())
                            .medicine_details(getshedready_question_medicine(farmCode, String.valueOf(feedbackMaster.getQuestionId())))
                            .build()
            );
        }

        String message = "Found";
        if (shedReadyHeaders != null && shedReadyHeaders.getFarmerStatus().equals("YES") && shedReadyHeaders.getManagerStatus().equals("NO"))
            message = "Waiting for Manager Confirmation";
        // Success response with list
        return Response.buildSingleResponseList("Success", HttpStatus.OK, message, feedbackMstDtoList);
    }

    @Transactional
    public ResponseEntity<ShedReadyResponseDto<Object>> saveShedReadyLine(ShedReadyLineDto shedReadyLineDto, List<MultipartFile> imageFile) {

        List<FeedbackMaster> feedbackMasterList = feedMstRepositories.findByFeedbackRefAndLanguage("BREEDER_SHED_ACTIVITY", "en");
        //List<FeedbackMaster> feedbackMaster = feedbackMstRepositories.findByFeedbackRefAndLanguageAndQuestionId("FARMER_SHED_ACTIVITY", "en", Integer.parseInt(String.valueOf(shedReadyLineDto.getActivityId())));
        if (feedbackMasterList.isEmpty())
            return Response.buildSingleResponse("Failure", HttpStatus.NOT_FOUND, "Question Not Found", null);

        boolean isQuestionAvailable = false;
        for (FeedbackMaster data : feedbackMasterList) {
            if (data.getQuestionId() == shedReadyLineDto.getActivityId()) {
                isQuestionAvailable = true;
                break;
            }
        }

        if (!isQuestionAvailable) {
            return Response.buildSingleResponse("Failure", HttpStatus.NOT_FOUND, "Question Not Found", null);
        }

        // Check if header exists (your business logic seems to check YES, but your comment says NO)
        // Adjusted based on your code (find by YES)
        ShedReadyHeader shedReadyHeaders = shedReadyHeaderRepositories
                .findByFarmCodeAndFarmerStatusAndShedCode(shedReadyLineDto.getFarmCode(), "NO", shedReadyLineDto.getShedCode());

        Long transId;
        if (shedReadyHeaders != null) {
            transId = shedReadyHeaders.getTransId();
        } else {
            // Create new header
            ShedReadyHeader shedHeaders = ShedReadyHeader.builder()
                    .orgId(shedReadyLineDto.getOrgId())
                    .farmCode(shedReadyLineDto.getFarmCode())
                    .farmerStatus("NO")
                    .postedFlag("N")
                    .managerStatus("NO")
                    .creationDate(new Date())
                    .shedCode(shedReadyLineDto.getShedCode())
                    .build();
            ShedReadyHeader optHeaders = shedReadyHeaderRepositories.save(shedHeaders);
            transId = optHeaders.getTransId();
        }

        // Save images if present
        String imageUrl = null;
        String voiceUrl = null;

        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                List<String> imageUrls = new ArrayList<>();
                for (MultipartFile file : imageFile) {
                    if (file != null && !file.isEmpty()) {
                        imageUrls.add(fileStorageService.saveImage(file, shedReadyLineDto.getFarmCode(), shedReadyLineDto.getActivityId(), FileStorageCategory.SHED_READY));
                    }
                }
                if (!imageUrls.isEmpty()) {
                    imageUrl = String.join(",", imageUrls);
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            // Decide whether to fail the whole transaction or continue without image
            // Here we fail to keep data consistent
            return Response.buildSingleResponse("Failed", HttpStatus.BAD_REQUEST, ex.getMessage(), null);
        }
        ShedReadyLines shedReadyLines = shedReadyLineRepositories.findByTransIdAndActivityId(transId, shedReadyLineDto.getActivityId());
        if (shedReadyLines == null) {


            ShedReadyLines.ShedReadyLinesBuilder builder = ShedReadyLines.builder()
                    .transId(transId)
                    .activityId(shedReadyLineDto.getActivityId())
                    .farmerStatus("YES")
                    .managerStatus("NO")
                    .creationDate(new Date())
                    .updationDate(new Date())
                    .imagePath(imageUrl)
                    .audioPath(voiceUrl)
                    .remarks(shedReadyLineDto.getRemarks())
                    .uom(shedReadyLineDto.getUom());
            // .itemID(Float.valueOf(shedReadyLineDto.getItemId()));
            if (shedReadyLineDto.getItemId() != null && !shedReadyLineDto.getItemId().isEmpty()) {
                builder.itemID(Float.valueOf(shedReadyLineDto.getItemId()));
            }
            if (shedReadyLineDto.getValue() != null && !shedReadyLineDto.getValue().isEmpty()) {
                builder.value(Float.valueOf(shedReadyLineDto.getValue()));
            }

            shedReadyLines = builder.build();


            /*shedReadyLines = ShedReadyLines.builder()
                    .transId(transId)
                    .activityId(shedReadyLineDto.getActivityId())
                    .farmerStatus("YES")
                    .managerStatus("NO")
                    .creationDate(new Date())
                    .updationDate(new Date())
                    .imagePath(imageUrl)
                    .audioPath(voiceUrl)
                    .remarks(shedReadyLineDto.getRemarks())
                   //// if(shedReadyLineDto.getValue() != null && !shedReadyLineDto.getValue().isEmpty()) {
                        .value(Float.valueOf(shedReadyLineDto.getValue()))
                   // }
                    .uom(shedReadyLineDto.getUom())
                    .itemID(Float.valueOf(shedReadyLineDto.getItemId()))
                    .build();*/
        } else {
            shedReadyLines.setUpdationDate(new Date());
            shedReadyLines.setFarmerStatus("YES");
            shedReadyLines.setManagerStatus("NO");
            shedReadyLines.setRemarks(shedReadyLineDto.getRemarks());
            shedReadyLines.setUom(shedReadyLineDto.getUom());
            if (shedReadyLineDto.getItemId() != null && !shedReadyLineDto.getItemId().isEmpty()) {
                shedReadyLines.setItemID(Float.valueOf(shedReadyLineDto.getItemId()));
            }
            if (shedReadyLineDto.getValue() != null && !shedReadyLineDto.getValue().isEmpty()) {
                shedReadyLines.setValue(Float.valueOf(shedReadyLineDto.getValue()));
            }
            if (imageUrl != null && !imageUrl.isEmpty()) {
                shedReadyLines.setImagePath(imageUrl);
            }
        }
        ShedReadyLines savedLine = shedReadyLineRepositories.save(shedReadyLines);

        if (shedReadyLineDto.getItemId() != null && !shedReadyLineDto.getItemId().isEmpty()) {
            saveItemConsumption(shedReadyLineDto);
        }

        // Prepare response DTO
        ShedReadyLineDto responseDto = new ShedReadyLineDto();
        responseDto.setOrgId(shedReadyLineDto.getOrgId());
        responseDto.setFarmCode(shedReadyLineDto.getFarmCode());
        responseDto.setActivityId(savedLine.getActivityId());
        responseDto.setImagePath(savedLine.getImagePath());

        List<ShedReadyLines> lines = shedReadyLineRepositories.findByTransId(transId);
        if (lines.size() == feedbackMasterList.size()) {
            Optional<ShedReadyHeader> headers = shedReadyHeaderRepositories.findById(transId);
            if (headers.isPresent()) {
                ShedReadyHeader shedReadyHeaders1 = headers.get();
                shedReadyHeaders1.setFarmerStatus("YES");
                shedReadyHeaderRepositories.save(shedReadyHeaders1);
            }
        }

        return Response.buildSingleResponse("Success", HttpStatus.OK, "Saved", responseDto);

    }

    private void saveItemConsumption(ShedReadyLineDto shedReadyLineDto) {
        Date now = new Date();
        SimpleDateFormat transDateFormat = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);
        SimpleDateFormat entryDateFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss", Locale.ENGLISH);

        SaveSugMaterialConsumptionDto consumptionDto = new SaveSugMaterialConsumptionDto();
        consumptionDto.setDevice_id(String.valueOf(123456));
        consumptionDto.setBranch_id(String.valueOf(shedReadyLineDto.getOrgId()));
        consumptionDto.setInventory_item_id(shedReadyLineDto.getItemId());
        consumptionDto.setInventory_item_code(shedReadyLineDto.getItemCode());
        consumptionDto.setItem_description(shedReadyLineDto.getItemDescription());
        consumptionDto.setTrans_type(shedReadyLineDto.getItemType());
        consumptionDto.setQuantity(
                shedReadyLineDto.getValue() != null && !shedReadyLineDto.getValue().isEmpty()
                        ? shedReadyLineDto.getValue()
                        : "0"
        );
        consumptionDto.setUom(shedReadyLineDto.getUom());
        consumptionDto.setTransdate(transDateFormat.format(now));
        consumptionDto.setEntry_creation_date(entryDateFormat.format(now));

        ArrayList<SaveSugMaterialConsumptionDto> entries = new ArrayList<>();
        entries.add(consumptionDto);
        inventoryService.SaveSugMaterialConsumption(entries);
    }

    @Override
    public ResponseEntity<ApiResponseList<ShedReadyLineDto>> fetchShedReadyLine(String farmCode, String shed_code) {

        List<FeedbackMaster> feedbackMasterList = feedMstRepositories.findByFeedbackRefAndLanguage("BREEDER_SHED_ACTIVITY", "en");
        //List<FeedbackMaster> feedbackMaster = feedbackMstRepositories.findByFeedbackRefAndLanguageAndQuestionId("FARMER_SHED_ACTIVITY", "en", Integer.parseInt(String.valueOf(shedReadyLineDto.getActivityId())));
        if (feedbackMasterList.isEmpty())
            return Response.buildSingleResponseList("Failure", HttpStatus.NOT_FOUND, "Question Not Found", null);

        ShedReadyHeader shedReadyHeaders = shedReadyHeaderRepositories
                .findByFarmCodeAndFarmerStatusAndShedCode(farmCode, "NO", shed_code);

        Long transId;
        if (shedReadyHeaders == null) {

            shedReadyHeaders = shedReadyHeaderRepositories.findByFarmCodeAndFarmerStatusAndManagerStatusAndShedCode(farmCode, "YES", "NO", shed_code);
            if (shedReadyHeaders == null) {
                shedReadyHeaders = shedReadyHeaderRepositories.findByFarmCodeAndFarmerStatusAndManagerStatusAndShedCode(farmCode, "YES", "YES", shed_code);
                if (shedReadyHeaders == null)
                    return Response.buildSingleResponseList("Failure", HttpStatus.NOT_FOUND, "No Entries Found", null);
            }
        }
        transId = shedReadyHeaders.getTransId();
        List<ShedReadyLines> lines = shedReadyLineRepositories.findByTransId(transId);
        List<ShedReadyLineDto> dtoList = new ArrayList<>();
        for (ShedReadyLines data : lines) {
            dtoList.add(
                    ShedReadyLineDto.builder()
                            .orgId(shedReadyHeaders.getOrgId())
                            .activityId(data.getActivityId())
                            .imagePath(data.getImagePath())
                            .transId(data.getTransId())
                            .transLineId(data.getTransLineId())
                            .farmerStatus(data.getFarmerStatus())
                            .managerStatus(data.getManagerStatus())
                            .farmCode(shedReadyHeaders.getFarmCode())
                            .shedCode(shedReadyHeaders.getShedCode())
                            .build()
            );
        }

        return Response.buildSingleResponseList("Success", HttpStatus.OK, "Found", dtoList);
    }

    @Override
    public ResponseEntity<ApiResponseList<ShedReadyLineDto>> updateShedAcknowledge(String farmCode, String shed_code) {
        List<ShedReadyLineDto> dtoList = new ArrayList<>();
        shedReadyHeaderRepositories.updateFarmerStatus(shed_code,farmCode);
        return Response.buildSingleResponseList("Success", HttpStatus.OK, "Found", dtoList);
    }

    public ArrayList<ShedReadyDto.itemmaster> getshedready_question_medicine(String branchId, String questionId) {
        String cacheKey = branchId + "_" + questionId;
        if (medicineCache.containsKey(cacheKey)) {
            return medicineCache.get(cacheKey);
        }

        ArrayList<ShedReadyDto.itemmaster> Result = new ArrayList<>();
        String sql = "{call sug_mai_gpps_mob_pkg.getshedready_question_medicine(?, ?, ?)}";

        try (Connection conn = dataSource.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setString(1, branchId);
            stmt.setString(2, questionId);
            stmt.registerOutParameter(3, Types.REF_CURSOR);
            stmt.execute();

            try (ResultSet resultSet = (ResultSet) stmt.getObject(3)) {
                while (resultSet != null && resultSet.next()) {
                    ShedReadyDto.itemmaster appinfo = ResultSetMapper.mapResultSetToObject(resultSet, ShedReadyDto.itemmaster.class);
                    if (appinfo != null) {
                        Result.add(appinfo);
                    }
                }
            }
            medicineCache.put(cacheKey, Result);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Result;
    }

}
