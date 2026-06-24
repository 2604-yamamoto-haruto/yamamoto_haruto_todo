package com.example.yamamoto_haruto.controller;

import com.example.yamamoto_haruto.controller.form.TodoForm;
import com.example.yamamoto_haruto.repository.entity.Todo;
import com.example.yamamoto_haruto.service.TodoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class FormController {
    @Autowired
    private TodoService todoService;

    @GetMapping("/")
    public ModelAndView top(HttpSession session){
        session.invalidate();
        ModelAndView mav = new ModelAndView();
        List<TodoForm> todo = todoService.findAll();

        mav.setViewName("top");

        mav.addObject("todo", todo);

        mav.addObject("today", LocalDate.now());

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
    @PostMapping("/add")
    public ModelAndView addTodo(@ModelAttribute("formModel") TodoForm todoForm, HttpSession session){
        if(!StringUtils.hasText(todoForm.getContent())){
            session.setAttribute("todoerror", "投稿内容を記入してください");
            return new ModelAndView("/new");
        }else if (todoForm.getContent().length() > 255) {
            session.setAttribute("todoerror", "投稿内容は255文字以内で入力してください");
            return new ModelAndView("/new");
        }else if(todoForm.getLimitDate().isBlank()){
            session.setAttribute("todoerror", "期限を入力してください");
            return new ModelAndView("/new");
        }

        // 投稿をテーブルに格納
        todoService.saveTodo(todoForm);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }
    @GetMapping("/delete/{id}")
    public ModelAndView deleteTodo(@PathVariable Integer id) {
        // 投稿をテーブルに格納
        todoService.deleteTodo(id);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }
    @GetMapping("/date")
    public ModelAndView dateContent(
            @RequestParam(name = "startDate", required = false) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) LocalDate endDate,
            @RequestParam(name = "status", required = false )Integer status,
            @RequestParam(name = "content", required = false) String content,
            HttpSession session
    ) {
        if (startDate == null) {
            startDate = LocalDate.of(2000, 1, 1);
        }
        if (endDate == null) {
            endDate = LocalDate.of(2099, 12, 31);
        }

        LocalDateTime startDateTime = startDate.atTime(0, 0);
        LocalDateTime endDateTime = endDate.atTime(23, 59);

        ModelAndView mav = new ModelAndView();
        mav.addObject("start", startDate.getYear() == 2000 ? "" : startDate);
        mav.addObject("end", endDate.getYear() == 2099 ? "" : endDate);

        List<Todo> todoData = todoService.findAllTodoTime(startDateTime, endDateTime, status, content);

        mav.setViewName("top");

        mav.addObject("todo", todoData);

        mav.addObject("today", LocalDate.now());

        return mav;
    }
    @PostMapping("/status/update/{id}")
    public ModelAndView updateStatus(
            @PathVariable("id") Integer id,
            @RequestParam("status") Integer statusId
    ) {
        TodoForm todo = todoService.findById(id);
        // UrlParameterのidを更新するentityにセット
        todoService.updateStatus(id, statusId);
        return new ModelAndView("redirect:/");
    }

    @GetMapping("/edit/{id}")
    public ModelAndView editContent(@PathVariable Integer id, HttpSession session) {
        String todoerror = (String) session.getAttribute("todoerror");
        session.removeAttribute("todoerror");
        ModelAndView mav = new ModelAndView();
        // 編集する投稿を取得
        TodoForm todo = todoService.editTodo(id);
        // 編集する投稿をセット
        mav.addObject("formModel", todo);
        // 画面遷移先を指定
        mav.setViewName("/edit");
        return mav;
    }
    @PostMapping("/update/{id}")
    public ModelAndView updateContent (
            @PathVariable Integer id,
            @ModelAttribute("formModel") TodoForm todo,
            HttpSession session
    ) {

        if (todo.getLimitDate() == null || todo.getLimitDate().isBlank()) {
            session.setAttribute("todoerror", "期限を入力してください");
            return new ModelAndView("redirect:/edit/" + id);
        }

        if (!StringUtils.hasText(todo.getContent())) {
            session.setAttribute("todoerror", "投稿内容を記入してください");
            return new ModelAndView("redirect:/edit/" + id);
        }

        if (todo.getContent().length() > 255) {
            session.setAttribute("todoerror", "投稿内容は255文字以内で入力してください");
            return new ModelAndView("redirect:/edit/" + id);
        }

        todo.setId(id);
        todoService.updateTodo(todo);
        return new ModelAndView("redirect:/");
    }
    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ModelAndView handleTypeMismatchException(HttpSession session) {
        session.setAttribute("todoerror", "不正なパラメータです。");
        return new ModelAndView("redirect:/");
    }
}