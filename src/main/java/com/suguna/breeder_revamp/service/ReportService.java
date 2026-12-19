package com.suguna.breeder_revamp.service;

import com.suguna.breeder_revamp.dto.FarmResultDto;
import com.suguna.breeder_revamp.dto.ReportDto;
import com.suguna.breeder_revamp.dto.ReportResultDto;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface ReportService {
    ReportResultDto COOLROOMSTOCKS(String branch_ID) throws SQLException;

    ReportResultDto DAILYMONITORING(String branch_ID) throws SQLException;

    ReportResultDto GPPSCANDLINGREPORT(String branch_ID) throws SQLException;

    ReportResultDto GPPSHATCHINGREPORT(String branch_ID) throws SQLException;

    ReportResultDto GPPSHATCHINGREPORTAGEWISE(String branch_ID) throws SQLException;

    ReportResultDto EGGGRADINGREPORTS(String branch_ID) throws SQLException;

    ArrayList<FarmResultDto.feedstock> getFeedstock(String branchid)throws SQLException;

    ReportResultDto EGGUNBOXINGREPORT(String branchId, String fromMonth, String toMonth) throws SQLException;

    ReportDto getGppsperformance(String branch_id) throws SQLException;

    public FarmResultDto DAILYENTRYCONSUMPTIONDATA(String branch_ID) throws SQLException;

    public FarmResultDto DAILYENTRYPRODUCTIONDATA(String branch_ID) throws SQLException;

    public FarmResultDto DAILYENTRYLIVEBIRDDATA(String branch_ID) throws SQLException;
    public FarmResultDto DAILYENTRYTRANSFERINS(String branch_ID) throws SQLException;
    public  FarmResultDto DAILYENTRYTRANSFEROUTS(String branch_ID) throws SQLException;

    List<Map<String, Object>> getbodywtreport(String branchid, String location, String age, String filter_by, String m_std, String f_std) throws SQLException;

    List<Map<String, Object>> getbodywtreportdtls(String branchid, String location, String age, String filter_by, String filter, String birdType) throws SQLException;
}
