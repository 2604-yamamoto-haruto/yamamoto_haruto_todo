package com.example.yamamoto_haruto.mapper;

import com.example.yamamoto_haruto.repository.entity.Todo;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoMapper {

    List<Todo> findAll();

    void insertTodo(Todo todo);

    void deleteTodo(Integer Id);

    void updateTodo(Todo todo) ;

    List<Todo> findAllTodoTime(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
