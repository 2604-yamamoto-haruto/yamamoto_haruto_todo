package com.example.yamamoto_haruto.service;

import com.example.yamamoto_haruto.controller.form.TodoForm;
import com.example.yamamoto_haruto.mapper.TodoMapper;
import com.example.yamamoto_haruto.repository.entity.Todo;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.transaction.Transactional;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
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
            report.setStatus(result.getStatus());
            report.setContent(result.getContent());
            report.setLimitDate(report.getLimitDate());
            reports.add(report);
        }
        return reports;
    }

    public void deleteTodo(Integer id){
        todoMapper.deleteTodo(id);
    }

    public List<Todo> findAllTodoTime(LocalDateTime start, LocalDateTime end, Integer status, String content) {
        return todoMapper.findAllTodoTime(start, end, status, content);
    }

    public TodoForm findById(Integer id) {
        List<Todo> results = new ArrayList<>();
        results.add((Todo) todoMapper.findById(id).orElse(null));
        List<TodoForm> reports = setTodoForm(results);
        return reports.get(0);
    }

    public void updateStatus(Integer id, Integer statusId) {
        todoMapper.updateTodo(id, statusId);
    }

    private Todo setTodoEntity(TodoForm reqTodo) {
        Todo todo = new Todo();
        todo.setId(reqTodo.getId());
        todo.setContent(reqTodo.getContent());
        todo.setStatus(todo.getStatus());
        if (StringUtils.hasText(reqTodo.getLimitDate())) {
            todo.setLimitDate(LocalDate.parse(reqTodo.getLimitDate()).atStartOfDay());
        } else {
            todo.setLimitDate(null); // 入力がない場合はnull
        }
        return todo;
    }

    public void saveTodo(TodoForm reqTodo) {
        Todo saveTodo = setTodoEntity(reqTodo);

        if (saveTodo.getLimitDate() != null) {
            java.time.LocalDate dateOnly = saveTodo.getLimitDate().toLocalDate();
            saveTodo.setLimitDate(dateOnly.atTime(23, 59, 59));
        }

        todoMapper.insertTodo(saveTodo);
    }

    public TodoForm editTodo(Integer id) {
        List<Todo> results = new ArrayList<>();
        results.add((Todo) todoMapper.findById(id).orElse(null));
        List<TodoForm> reports = setTodoForm(results);
        return reports.get(0);
    }

    public void updateTodo(TodoForm todo) {
        Todo report = setTodoEntity(todo);
        todoMapper.updateTodoContent(report);
    }
}
