package com.example.forum.controller;

import com.example.forum.controller.form.CommentForm;
import com.example.forum.controller.form.ReportForm;
import com.example.forum.repository.CommentRepository;
import com.example.forum.repository.ReportRepository;
import com.example.forum.repository.entity.Comment;
import com.example.forum.repository.entity.Report;
import com.example.forum.service.ReportService;
import jakarta.servlet.http.HttpSession;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.springframework.data.domain.ScrollPosition.forward;
import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Controller
public class ForumController {
    @Autowired
    private ReportService reportService;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private ReportRepository reportRepository;
    @Autowired
    private SessionFactory session;


    /*
     * 投稿内容表示処理
     */
    @GetMapping
    public ModelAndView top() {
        ModelAndView mav = new ModelAndView();
        // 投稿を全件取得
        List<ReportForm> contentData = reportService.findAllReport();
        List<Report> report = reportRepository.findAllWithCommentsOrderByUpdateDateDesc();
        // 画面遷移先を指定
        mav.setViewName("/top");
        // 投稿データオブジェクトを保管
        mav.addObject("contents", contentData);
        mav.addObject("report", report);
        return mav;
    }

    /*
     * 新規投稿画面表示
     */
    @GetMapping("/new")
    public ModelAndView newContent(HttpSession session) {
        String tweeterror = (String) session.getAttribute("tweeterror");
        session.removeAttribute("tweeterror");
        ModelAndView mav = new ModelAndView();
        // form用の空のentityを準備
        ReportForm reportForm = new ReportForm();
        // 画面遷移先を指定
        mav.setViewName("/new");
        mav.addObject("tweeterror", tweeterror);
        // 準備した空のFormを保管
        mav.addObject("formModel", reportForm);
        return mav;
    }

    @GetMapping("/date")
    public  ModelAndView dateContent(
            @RequestParam(value= "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value= "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate, Sort sort) {
        LocalDateTime endDateTime = endDate.atTime(23,59);
        LocalDateTime startDateTime = endDate.atTime(00,00);


        ModelAndView mav = new ModelAndView();
        // 日付指定で投稿を全件取得
        List<Report> contentData = reportRepository.findAllCommentsDateByOrderByUpdateDateDesc(startDateTime,endDateTime, Sort.by(Sort.Direction.DESC, "updatedDate"));
        List<Report> report = reportRepository.findAllDateByOrderByUpdateDateDesc(startDateTime,endDateTime, Sort.by(Sort.Direction.DESC, "updatedDate"));
        // 画面遷移先を指定
        mav.setViewName("/top");
        // 投稿データオブジェクトを保管
        mav.addObject("contents", contentData);
        mav.addObject("report", report);
        return mav;
    }
    /*
     * 新規投稿処理
     */
    @PostMapping("/add")
    public ModelAndView addContent(@ModelAttribute("formModel") ReportForm reportForm, HttpSession session){
        if(!StringUtils.hasText(reportForm.getContent())){
            session.setAttribute("tweeterror", "投稿内容を記入してください");
            return new ModelAndView("/new");
        }
        // 投稿をテーブルに格納
        reportService.saveReport(reportForm);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }

    @PostMapping("/comment/add")
    public ModelAndView addComment(@ModelAttribute CommentForm commentForm, HttpSession session){
        if (commentForm.getReportId() == null || commentForm.getContent() == null) {
            return new ModelAndView("redirect:/");
        }
        if(!StringUtils.hasText(commentForm.getContent())){
            session.setAttribute("tweeterror", "投稿内容を記入してください");
            session.setAttribute("reportId",commentForm.getReportId());
            return new ModelAndView("redirect:/");
        }
        Report report = reportRepository.findById(commentForm.getReportId()).orElse(null);

        if(report == null){
            return new ModelAndView();
        }

        Comment comment = new Comment();
        comment.setContent(commentForm.getContent());
        comment.setReport(report);

        commentRepository.save(comment);

        return new ModelAndView("redirect:/");
    }
    @DeleteMapping("/delete/{id}")
    public ModelAndView deleteContent(@PathVariable Integer id) {
        // 投稿をテーブルに格納
        reportService.deleteReport(id);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }

    @DeleteMapping("/commentDelete/{id}")
    public ModelAndView deleteComment(@PathVariable Integer id) {
        // 投稿をテーブルに格納
        reportService.deleteComment(id);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }

    @GetMapping("/edit/{id}")
    public ModelAndView editContent(@PathVariable Integer id, HttpSession session) {
        String tweeterror = (String) session.getAttribute("tweeterror");
        session.removeAttribute("tweeterror");
        ModelAndView mav = new ModelAndView();
        // 編集する投稿を取得
        ReportForm report = reportService.editReport(id);
        reportService.saveReport(report);
        // 編集する投稿をセット
        mav.addObject("formModel", report);
        // 画面遷移先を指定
        mav.setViewName("/edit");
        return mav;
    }

    @GetMapping("/commentEdit/{id}")
    public ModelAndView editComment(@PathVariable Integer id, HttpSession session){
        String tweeterror = (String) session.getAttribute("tweeterror");
        session.removeAttribute("tweeterror");
        ModelAndView mav = new ModelAndView();
        CommentForm comment = reportService.editComment(id);
        reportService.saveComment(comment);
        mav.addObject("formModel", comment);
        mav.setViewName("/commentEdit");
        return mav;
    }

    @PutMapping("/update/{id}")
    public ModelAndView updateContent (@PathVariable Integer id,
                                       @ModelAttribute("formModel") ReportForm report, HttpSession session) {
        if(!StringUtils.hasText(report.getContent())){
            session.setAttribute("tweeterror", "投稿内容を記入してください");
            return new ModelAndView("/edit");
        }
        // UrlParameterのidを更新するentityにセット
        report.setId(id);
        // 編集した投稿を更新
        reportService.saveReport(report);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }

    @PutMapping("/commentUpdate/{id}")
    public ModelAndView updateCmment (@PathVariable Integer id,
                                       @ModelAttribute("formModel") CommentForm comment, HttpSession seetion) {
        if(!StringUtils.hasText(comment.getContent())){
            seetion.setAttribute("tweeterror", "投稿内容を記入してください");
            return new ModelAndView("/commentEdit");
        }
        // UrlParameterのidを更新するentityにセット
        comment.setReportId(id);
        // 編集した投稿を更新
        reportService.saveComment(comment);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }
}
