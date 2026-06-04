package com.example.forum.repository;

import com.example.forum.repository.entity.Report;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer>{
    public List<Report> findAllByOrderByIdDesc();
    @Query(value = "select r FROM Report r left JOIN  fetch r.comments")
    List<Report> findAllWithCommentsOrderByIdDesc();
}

