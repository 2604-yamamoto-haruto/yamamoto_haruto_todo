package com.example.forum.controller.form;

import jakarta.persistence.Column;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class CommentForm {
    private Integer reportId;
    private String content;
}
