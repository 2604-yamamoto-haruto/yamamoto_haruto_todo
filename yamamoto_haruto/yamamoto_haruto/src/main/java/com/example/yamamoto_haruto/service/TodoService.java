package com.example.yamamoto_haruto.service;

import com.example.yamamoto_haruto.controller.form.TodoForm;
import com.example.yamamoto_haruto.mapper.TodoMapper;
import com.example.yamamoto_haruto.repository.entity.Todo;
import jakarta.transaction.Transactional;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Mapper
@Transactional
public class TodoService {
    @Autowired
    private TodoMapper todoMapper;


    public List<TodoForm> findAll(){
        List<Todo> results = todoMapper.findAll();
        List<TodoForm> todo = setTodoForm(results);
        return todo;
    }

    private List<TodoForm> setTodoForm(List<Todo> results) {
        List<TodoForm> reports = new ArrayList<>();

        for (int i = 0; i < results.size(); i++) {
            TodoForm report = new TodoForm();
            Todo result = results.get(i);
            report.setId(result.getId());
            report.setContent(result.getContent());
            reports.add(report);
        }
        return reports;
    }

    public void insertTodo(Todo todo){
        todoMapper.insertTodo(todo);
    }
    public void deleteTodo(Integer id){
        todoMapper.deleteTodo(id);
    }
    public void updateTodo(Todo todo){
        todoMapper.updateTodo(todo);
    }
    public List<Todo> findAllReportTime(LocalDateTime startDate, LocalDateTime endDate){
        List<Todo> result = todoMapper.findAllTodoTime(startDate, endDate);
        return result;
    }
}
