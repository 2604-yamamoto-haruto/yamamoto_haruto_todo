package com.example.forum.repository;

import com.example.forum.repository.entity.Report;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer>{
    public List<Report> findAllByOrderByUpdateDateDesc();
    @Query(value = "select r FROM Report r left JOIN  fetch r.comments")
    List<Report> findAllWithCommentsOrderByUpdateDateDesc();
    @Query(value = "SELECT r FROM Report r left JOIN  fetch r.comments WHERE r.updateDate BETWEEN :startDateTime AND :endDateTime")
    List<Report> findAllDateByOrderByUpdateDateDesc(@Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);
    @Query(value = "SELECT r FROM Report r WHERE r.updateDate BETWEEN :startDateTime AND :endDateTime")
    List<Report> findAllCommentsDateByOrderByUpdateDateDesc(@Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);


}

