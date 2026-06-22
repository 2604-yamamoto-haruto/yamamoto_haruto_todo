package com.example.yamamoto_haruto.controller;

import com.example.yamamoto_haruto.controller.form.TodoForm;
import com.example.yamamoto_haruto.repository.entity.Todo;
import com.example.yamamoto_haruto.service.TodoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class FormController {
    @Autowired
    private TodoService todoService;

    @GetMapping
    public ModelAndView top(){
        ModelAndView mav = new ModelAndView();
        List<TodoForm> todo = todoService.findAll();
        mav.setViewName("/top");
        mav.addObject("todo", todo);
        return mav;
    }
    @GetMapping("/new")
    public ModelAndView newtodo(HttpSession session) {
        String todoerror = (String) session.getAttribute("todoerror");
        session.removeAttribute("todoerror");
        ModelAndView mav = new ModelAndView();
        // form用の空のentityを準備
        TodoForm todoForm = new TodoForm();
        // 画面遷移先を指定
        mav.setViewName("/new");
        mav.addObject("todoerror", todoerror);
        // 準備した空のFormを保管
        mav.addObject("formModel", todoForm);
        return mav;
    }
    @DeleteMapping("/delete/{id}")
    public ModelAndView deleteTodo(@PathVariable Integer id) {
        // 投稿をテーブルに格納
        todoService.deleteTodo(id);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }
    @GetMapping("/date")
    public  ModelAndView dateContent(
            @RequestParam(value= "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value= "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate, Sort sort) {
        LocalDateTime endDateTime = endDate.atTime(23,59);
        LocalDateTime startDateTime = endDate.atTime(00,00);


        ModelAndView mav = new ModelAndView();
        // 日付指定で投稿を全件取得
        List<Todo> todoData = todoService.findAllTodoTime(startDateTime,endDateTime);
        // 画面遷移先を指定
        mav.setViewName("/top");
        // 投稿データオブジェクトを保管
        mav.addObject("todoDate", todoData);
        return mav;
    }
}