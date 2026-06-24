package com.example.yamamoto_haruto.mapper;

import com.example.yamamoto_haruto.repository.entity.Todo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoMapper {

    List<Todo> findAll();

    void insertTodo(Todo todo);

    void deleteTodo(Integer Id);

    void updateTodo(@Param("id") Integer id, @Param("status") Integer status);

    List<Todo> findAllTodoTime(@Param("startDate") LocalDateTime startDate,
                               @Param("endDate") LocalDateTime endDate,
                               @Param("status") Integer status,
                               @Param("content") String content);

    Optional<Todo> findById(Integer id);

    void updateTodoContent(Todo report);
}
