package com.suguna.breeder_revamp.repositories;

import com.suguna.breeder_revamp.entities.FeedbackMaster;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedMstRepositories extends JpaRepository<FeedbackMaster,Integer> {

    @Query(value = "select * from SUG_FEEDBACK_MST a  where a.FEEDBACK_REF=:feedbackRef and a.LANGUAGE=:language", nativeQuery = true)
    List<FeedbackMaster> findByFeedbackRefAndLanguage(String feedbackRef, String language);


}
