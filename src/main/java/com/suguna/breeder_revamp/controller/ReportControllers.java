package com.suguna.breeder_revamp.controller;

import com.suguna.breeder_revamp.dto.FarmResultDto;
import com.suguna.breeder_revamp.dto.ReportDto;
import com.suguna.breeder_revamp.dto.ReportResultDto;
import com.suguna.breeder_revamp.service.ReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Tag(name = "Report APIs", description = "All reporting related endpoints")
@RestController
@RequestMapping("/api/report")
public class ReportControllers {
    @Autowired
    ReportService reportService;

    public ReportControllers(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "Cool Room Stock Report")
    @GetMapping("/getcoolroom/{branch_ID}")
    public ReportResultDto COOLROOMSTOCKS(@PathVariable String branch_ID) throws Exception{
        return reportService.COOLROOMSTOCKS(branch_ID);
    }

    @Operation(summary = "Daily Monitoring Report")
    @GetMapping("/getDailyMonitoring/{branch_ID}")
    public ReportResultDto DAILYMONITORING(@PathVariable String branch_ID) throws Exception{
        return reportService.DAILYMONITORING(branch_ID);
    }

    @Operation(summary = "GPPS Candling Report")
    @GetMapping("/getGppsCandlingReport/{branch_ID}")
    public ReportResultDto GPPSCANDLINGREPORT(@PathVariable String branch_ID) throws Exception{
        return reportService.GPPSCANDLINGREPORT(branch_ID);
    }

    @Operation(summary = "GPPS Hatching Report")
    @GetMapping("/getGppsHatchingReport/{branch_ID}")
    public ReportResultDto GPPSHATCHINGREPORT(@PathVariable String branch_ID) throws Exception{
        return reportService.GPPSHATCHINGREPORT(branch_ID);
    }

    @Operation(summary = "GPPS Hatching Age Wise Report")
    @GetMapping("/getGppsHatchingReportAgewise/{branch_ID}")
    public ReportResultDto GPPSHATCHINGREPORTAGEWISE(@PathVariable String branch_ID) throws Exception{
        return reportService.GPPSHATCHINGREPORTAGEWISE(branch_ID);
    }

    @Operation(summary = "Get Egg Grading Report")
    @GetMapping("/getEggGradingReport/{branch_ID}")
    public ReportResultDto EGGGRADINGREPORTS(@PathVariable String branch_ID) throws Exception{
        return reportService.EGGGRADINGREPORTS(branch_ID);
    }

    @Operation(summary = "Farm on-hand stock (feed, medicine, vaccine, consumables)")
    @GetMapping("/feedstock/{branchid}")
    public ArrayList<FarmResultDto.feedstock> getFeedstock(@PathVariable String branchid) throws Exception{
        return reportService.getFeedstock(branchid);
    }

    @Operation(summary = "Egg Unboxing Report")
    @GetMapping("/eggUnboxing/{branchId}/{fromMonth}/{toMonth}")
    public ReportResultDto EGGUNBOXINGREPORT(@PathVariable String branchId, @PathVariable String fromMonth, @PathVariable String toMonth) throws Exception {
        return reportService.EGGUNBOXINGREPORT(branchId, fromMonth, toMonth);
    }

    @Operation(summary = "Get GPPS Performance")
    @GetMapping("/getgppsperformance/{branch_id}")
    public ReportDto getGppsperformance(@PathVariable String branch_id) throws Exception{
        return reportService.getGppsperformance(branch_id);
    }

    @GetMapping("/getDailyentryConsumptionData/{branch_ID}")
    public FarmResultDto DAILYENTRYCONSUMPTIONDATA(@PathVariable String branch_ID) throws Exception {
        return reportService.DAILYENTRYCONSUMPTIONDATA(branch_ID);
    }

    @GetMapping("/getDailyentryProductionData/{branch_ID}")
    public FarmResultDto DAILYENTRYPRODUCTIONDATA(@PathVariable String branch_ID) throws Exception {
        return reportService.DAILYENTRYPRODUCTIONDATA(branch_ID);
    }

    @GetMapping("/getDailyentryLiveBirdData/{branch_ID}")
    public FarmResultDto DAILYENTRYLIVEBIRDDATA(@PathVariable String branch_ID) throws Exception {
        return reportService.DAILYENTRYLIVEBIRDDATA(branch_ID);
    }

    @GetMapping("/getDailyEntryTransferIN/{branch_ID}")
    public FarmResultDto DAILYENTRYTRANSFERINS(@PathVariable String branch_ID) throws Exception {
        return reportService.DAILYENTRYTRANSFERINS(branch_ID);
    }

    @GetMapping("/getDailyEntryTransferOUT/{branch_ID}")
    public FarmResultDto DAILYENTRYTRANSFEROUTS(@PathVariable String branch_ID) throws Exception {
        return reportService.DAILYENTRYTRANSFEROUTS(branch_ID);
    }

    @GetMapping("/getbodywtreport/{branchid}/{location}/{age}/{filter_by}/{m_std}/{f_std}")
    public List<Map<String, Object>> getbodywtreport(
            @PathVariable String branchid,
            @PathVariable String location,
            @PathVariable String age,
            @PathVariable String filter_by,
            @PathVariable String m_std,
            @PathVariable String f_std) throws Exception {
        return reportService.getbodywtreport(branchid, location, age, filter_by, m_std, f_std);
    }

    @GetMapping("/getbodywtreportdtls/{branchid}/{location}/{age}/{filter_by}/{filter}/{birdType}")
    public List<Map<String, Object>> getbodywtreportdtls(
            @PathVariable String branchid,
            @PathVariable String location,
            @PathVariable String age,
            @PathVariable String filter_by,
            @PathVariable String filter,
            @PathVariable String birdType) throws Exception {
        return reportService.getbodywtreportdtls(branchid, location, age, filter_by, filter, birdType);
    }
}
