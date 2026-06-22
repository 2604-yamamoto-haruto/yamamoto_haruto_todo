package com.example.yamamoto_haruto.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "todo")
@Getter
@Setter
public class Todo {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column
    private String content;

    @Column(name = "updateDate")
    private LocalDateTime updateDate;

    @PreUpdate
    public void preUpdate(){
        this.updateDate = LocalDateTime.now();
    }
    @Column
    private LocalDateTime limitDate;

}
