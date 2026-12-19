package com.suguna.breeder_revamp.service;

import com.suguna.breeder_revamp.dto.FarmResultDto;
import com.suguna.breeder_revamp.dto.ReportDto;
import com.suguna.breeder_revamp.dto.ReportResultDto;
import com.suguna.breeder_revamp.utils.ResultSetMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService{
    @Autowired
    EntityManager entityManager;

    @Override
    public ReportResultDto COOLROOMSTOCKS(String branch_ID) throws SQLException {
        ReportResultDto reportResultDto=new ReportResultDto();
        ReportResultDto.coolroomstock appinfo = new ReportResultDto.coolroomstock();
        ArrayList<ReportResultDto.coolroomstock> Result = new ArrayList<ReportResultDto.coolroomstock>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getcoolroomstocks");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();

        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet,ReportResultDto.coolroomstock.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        reportResultDto.setCoolroommst(Result);
        return reportResultDto;
    }

    @Override
    public ReportResultDto DAILYMONITORING(String branch_ID) throws SQLException{
        ReportResultDto reportResultDto=new ReportResultDto();
        ReportResultDto.dailymonitoring appinfo = new ReportResultDto.dailymonitoring();
        ArrayList<ReportResultDto.dailymonitoring> Result = new ArrayList<ReportResultDto.dailymonitoring>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getdailymonitoring");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();

        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet,ReportResultDto.dailymonitoring.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        reportResultDto.setDailymonitoringmst(Result);
        return reportResultDto;
    }

    public ReportResultDto GPPSCANDLINGREPORT(String branch_ID) throws SQLException{
        ReportResultDto reportResultDto=new ReportResultDto();
        ReportResultDto.gppscandlingreport appinfo = new ReportResultDto.gppscandlingreport();
        ArrayList<ReportResultDto.gppscandlingreport> Result = new ArrayList<ReportResultDto.gppscandlingreport>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getgppscandlingreport");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();

        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet,ReportResultDto.gppscandlingreport.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        reportResultDto.setCandlingreportmst(Result);
        return reportResultDto;
    }

    public ReportResultDto GPPSHATCHINGREPORT(String branch_ID) throws SQLException{
        ReportResultDto reportResultDto=new ReportResultDto();
        ReportResultDto.gppshatchingreport appinfo = new ReportResultDto.gppshatchingreport();
        ArrayList<ReportResultDto.gppshatchingreport> Result = new ArrayList<ReportResultDto.gppshatchingreport>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getgppshatchingreport");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();

        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet,ReportResultDto.gppshatchingreport.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        reportResultDto.setHatchingreportmst(Result);
        return reportResultDto;
    }

    public ReportResultDto GPPSHATCHINGREPORTAGEWISE(String branch_ID) throws SQLException{
        ReportResultDto reportResultDto=new ReportResultDto();
        ReportResultDto.gppshatchingreport appinfo = new ReportResultDto.gppshatchingreport();
        ArrayList<ReportResultDto.gppshatchingreport> Result = new ArrayList<ReportResultDto.gppshatchingreport>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getgppshatchingreportagewise");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();

        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet,ReportResultDto.gppshatchingreport.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        reportResultDto.setHatchingreportmst(Result);
        return reportResultDto;
    }

    public ReportResultDto EGGGRADINGREPORTS(String branch_ID) throws SQLException{
        ReportResultDto reportResultDto=new ReportResultDto();
        ReportResultDto.egggradingreport appinfo = new ReportResultDto.egggradingreport();
        ArrayList<ReportResultDto.egggradingreport> Result = new ArrayList<ReportResultDto.egggradingreport>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getegggradingreport");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();

        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet,ReportResultDto.egggradingreport.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        reportResultDto.setEgggradingreportmst(Result);
        return reportResultDto;
    }

    public ArrayList<FarmResultDto.feedstock> getFeedstock(String branchid) throws SQLException {
        ArrayList<FarmResultDto.feedstock> result = new ArrayList<>();
        result.addAll(loadOnHandStock("SUG_MAI_GPPS_MOB_PKG.getfeeditemmaster", branchid));
        result.addAll(loadOnHandStock("SUG_MAI_GPPS_MOB_PKG.getmedivaccinemaster", branchid));
        return result;
    }

    private ArrayList<FarmResultDto.feedstock> loadOnHandStock(String procedureName, String branchId)
            throws SQLException {
        ArrayList<FarmResultDto.feedstock> rows = new ArrayList<>();
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery(procedureName);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        query.setParameter(1, branchId);
        query.execute();
        ResultSet resultSet = (ResultSet) query.getOutputParameterValue(2);
        while (resultSet.next()) {
            rows.add(ResultSetMapper.mapResultSetToObject(resultSet, FarmResultDto.feedstock.class));
        }
        return rows;
    }

    @Override
    public ReportResultDto EGGUNBOXINGREPORT(String branchId, String fromMonth, String toMonth) throws SQLException {

        ReportResultDto reportResultDto = new ReportResultDto();
        ReportResultDto.eggunboxing appinfo = new ReportResultDto.eggunboxing();

        ArrayList<ReportResultDto.eggunboxing> result = new ArrayList<>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getEggUnboxingReport");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(4, ArrayList.class, ParameterMode.REF_CURSOR);

        storedProcedureQuery.setParameter(1, branchId);
        storedProcedureQuery.setParameter(2, fromMonth);
        storedProcedureQuery.setParameter(3, toMonth);

        storedProcedureQuery.execute();

        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(4);

        while (resultSet.next()) {
            appinfo = ResultSetMapper.mapResultSetToObject(resultSet, ReportResultDto.eggunboxing.class);
            result.add(appinfo);
        }
        reportResultDto.setEggunboxingmst(result);

        return reportResultDto;
    }

    public ReportDto getGppsperformance(String branch_id) throws SQLException {
        ReportDto reportDto=new ReportDto();
        ReportDto.gppsPerformanceResultDto api = new ReportDto.gppsPerformanceResultDto();
        ArrayList<ReportDto.gppsPerformanceResultDto> Result = new ArrayList<ReportDto.gppsPerformanceResultDto>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getgppsperformance");

//        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("Sug_Mai_Gppsmob_Pkg.getgppsperformance");
//        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
//        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(3, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, "1");
        storedProcedureQuery.setParameter(2, branch_id);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(3);
        storedProcedureQuery.execute();

        while (resultSet.next()) {
            try {
                api = ResultSetMapper.mapResultSetToObject(resultSet, ReportDto.gppsPerformanceResultDto.class);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            Result.add(api);
        }
        reportDto.setPerformance(Result);
        return reportDto;
    }

    public FarmResultDto DAILYENTRYCONSUMPTIONDATA(String branch_ID) throws SQLException {
        FarmResultDto farmResultDto=new FarmResultDto();
        FarmResultDto.dailyentrymst appinfo = new FarmResultDto.dailyentrymst();
        ArrayList<FarmResultDto.dailyentrymst> Result = new ArrayList<FarmResultDto.dailyentrymst>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getdailyentryconsumptiondata");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();
        while (resultSet.next()) {
            FarmResultDto.dailyentrymst pojo = null;
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet, FarmResultDto.dailyentrymst.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        farmResultDto.setDailyentrymst(Result);

        return farmResultDto;
    }

    public FarmResultDto DAILYENTRYPRODUCTIONDATA(String branch_ID) throws SQLException {
        FarmResultDto farmResultDto=new FarmResultDto();
        FarmResultDto.dailyentrymst appinfo = new FarmResultDto.dailyentrymst();
        ArrayList<FarmResultDto.dailyentrymst> Result = new ArrayList<FarmResultDto.dailyentrymst>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getdailyentryproductiondata");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();
        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet, FarmResultDto.dailyentrymst.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        farmResultDto.setDailyentrymst(Result);
        return farmResultDto;
    }

    public FarmResultDto DAILYENTRYLIVEBIRDDATA(String branch_ID) throws SQLException {
        FarmResultDto farmResultDto=new FarmResultDto();
        FarmResultDto.dailyentrymst appinfo = new FarmResultDto.dailyentrymst();
        ArrayList<FarmResultDto.dailyentrymst> Result = new ArrayList<FarmResultDto.dailyentrymst>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getdailyentrylivebirddata");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();
        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet, FarmResultDto.dailyentrymst.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        farmResultDto.setDailyentrymst(Result);
        return farmResultDto;
    }

    public FarmResultDto DAILYENTRYTRANSFERINS(String branch_ID) throws SQLException {
        FarmResultDto farmResultDto=new FarmResultDto();
        FarmResultDto.dailyentrymst appinfo = new FarmResultDto.dailyentrymst();
        ArrayList<FarmResultDto.dailyentrymst> Result = new ArrayList<FarmResultDto.dailyentrymst>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getdailyentrytransferin");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();
        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet, FarmResultDto.dailyentrymst.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        farmResultDto.setDailyentrymst(Result);
        return farmResultDto;
    }

    public FarmResultDto DAILYENTRYTRANSFEROUTS(String branch_ID) throws SQLException {
        FarmResultDto farmResultDto=new FarmResultDto();
        FarmResultDto.dailyentrymst appinfo = new FarmResultDto.dailyentrymst();
        ArrayList<FarmResultDto.dailyentrymst> Result = new ArrayList<FarmResultDto.dailyentrymst>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getdailyentrytransferout");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, ArrayList.class, ParameterMode.REF_CURSOR);
        storedProcedureQuery.setParameter(1, branch_ID);
        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(2);
        storedProcedureQuery.execute();
        while (resultSet.next()) {
            try {
                appinfo = ResultSetMapper.mapResultSetToObject(resultSet, FarmResultDto.dailyentrymst.class);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Result.add(appinfo);
        }
        farmResultDto.setDailyentrymst(Result);
        return farmResultDto;
    }

    @Override
    public List<Map<String, Object>> getbodywtreport(String branchid, String location, String age, String filter_by, String m_std, String f_std) throws SQLException {
        List<Map<String, Object>> resultList = new ArrayList<>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getbodywtreport");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(7, ArrayList.class, ParameterMode.REF_CURSOR);

        storedProcedureQuery.setParameter(1, branchid);
        storedProcedureQuery.setParameter(2, location);
        storedProcedureQuery.setParameter(3, age);
        storedProcedureQuery.setParameter(4, filter_by);
        storedProcedureQuery.setParameter(5, m_std);
        storedProcedureQuery.setParameter(6, f_std);

        storedProcedureQuery.execute();

        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(7);
        if (resultSet != null) {
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            while (resultSet.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnLabel(i);
                    row.put(columnName, resultSet.getObject(i));
                }
                resultList.add(row);
            }
        }
        return resultList;
    }

    @Override
    public List<Map<String, Object>> getbodywtreportdtls(String branchid, String location, String age, String filter_by, String filter, String birdType) throws SQLException {
        List<Map<String, Object>> resultList = new ArrayList<>();
        StoredProcedureQuery storedProcedureQuery = entityManager.createStoredProcedureQuery("sug_mai_gppsmob_pkg.getbodywtreportdtls");
        storedProcedureQuery.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        storedProcedureQuery.registerStoredProcedureParameter(7, ArrayList.class, ParameterMode.REF_CURSOR);

        storedProcedureQuery.setParameter(1, branchid);
        storedProcedureQuery.setParameter(2, location);
        storedProcedureQuery.setParameter(3, age);
        storedProcedureQuery.setParameter(4, filter_by);
        storedProcedureQuery.setParameter(5, filter);
        storedProcedureQuery.setParameter(6, birdType);

        storedProcedureQuery.execute();

        ResultSet resultSet = (ResultSet) storedProcedureQuery.getOutputParameterValue(7);
        if (resultSet != null) {
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            while (resultSet.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnLabel(i);
                    row.put(columnName, resultSet.getObject(i));
                }
                resultList.add(row);
            }
        }
        return resultList;
    }
}
