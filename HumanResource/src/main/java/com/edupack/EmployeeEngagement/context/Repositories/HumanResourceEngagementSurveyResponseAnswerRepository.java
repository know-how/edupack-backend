package com.edupack.EmployeeEngagement.context.Repositories;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSurveyResponseAnswer;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Repositories
 * @DATE : 09/20/2025-21:24
 */
@Repository
public interface HumanResourceEngagementSurveyResponseAnswerRepository extends BaseDao<HumanResourceEngagementSurveyResponseAnswer> {
    @Query("SELECT sra.answerText FROM HumanResourceEngagementSurveyResponseAnswer sra " +
            "JOIN sra.question q " +
            "JOIN sra.surveyResponse sr " +
            "WHERE sr.survey.id = :surveyId AND q.type = 'OPEN_ENDED' AND sra.answerText IS NOT NULL")
    List<String> findOpenEndedAnswersBySurveyId(@Param("surveyId") Long surveyId);
}
