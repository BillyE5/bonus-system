package com.billye5.bonus.organization.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    public Department(String name) {
        this.name = name;
    }

    public void rename(String name) {        // 不開 setter，用有意義的方法名修改
        this.name = name;
    }
}