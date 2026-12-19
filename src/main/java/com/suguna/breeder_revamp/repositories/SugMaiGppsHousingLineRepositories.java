package com.suguna.breeder_revamp.repositories;

import com.suguna.breeder_revamp.model.SugMaiGppsHousingLine;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SugMaiGppsHousingLineRepositories extends JpaRepository<SugMaiGppsHousingLine,Long> {

    @Query(value = "DELETE FROM SUG.SUG_MAI_GPPS_HOUSING_LINE " +
                   "WHERE FLOCK_ID = :flockID " +
                   "  AND BATCH_ID = :batchID " +
                   "  AND BRANCH_ID = :branchID " +
                   "  AND SHED_NO = :shedNo", nativeQuery = true)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    int deleteExistingHousingLines(@Param("flockID") String flockID,
                                   @Param("batchID") Long batchID,
                                   @Param("branchID") Long branchID,
                                   @Param("shedNo") String shedNo);
}
