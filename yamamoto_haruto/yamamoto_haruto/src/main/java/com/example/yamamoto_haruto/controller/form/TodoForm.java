package com.example.yamamoto_haruto.controller.form;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@Data
public class TodoForm {
    private LocalDateTime Date;
    private Integer id;
    private LocalDateTime updateDate;
    private LocalDateTime limitDate;
    private String content;
    private String status;
}
