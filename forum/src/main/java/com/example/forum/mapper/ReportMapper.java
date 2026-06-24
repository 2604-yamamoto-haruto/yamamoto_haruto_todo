package com.example.forum.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.forum.controller.form.CommentForm;
import com.example.forum.repository.entity.Comment;
import com.example.forum.repository.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface ReportMapper {

    List<Report> findAll();

    List<Comment> findAllComment();

    void insertReport(Report saveReport);

    void insertComment(Comment saveComment);

    void deleteReport(Integer id);

    void deleteComment(Integer id);

    List<Report> findAllReportTime(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<CommentForm> findAllCommentTime(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    Optional<Report> findByReportId(Integer id);

    Optional<Comment> findByCommentId(Integer id);

    void updateReport(Report report);

    void updateComment(Comment comment);
}