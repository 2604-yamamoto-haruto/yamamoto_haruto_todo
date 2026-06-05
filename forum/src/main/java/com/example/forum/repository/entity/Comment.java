package com.example.forum.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "comment")
@Getter
@Setter
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String content;

    @Column(name = "updatedate")
    private LocalDateTime updateDate;

    @ManyToOne
    @JoinColumn(name = "report_id", updatable = false)
    private Report report;

    @PreUpdate
    public void preUpdate(){
        this.updateDate = LocalDateTime.now();
    }

}
