package com.billye5.bonus.organization.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

import com.billye5.bonus.common.InvalidStateException;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String employeeNo;

    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private JobGrade jobGrade;

    private LocalDate hireDate;

    @Enumerated(EnumType.STRING)
    private EmployeeStatus status;

    public Employee(String employeeNo, String name, Department department, JobGrade jobGrade, LocalDate hireDate) {
        this.employeeNo = employeeNo;
        this.name = name;
        this.department = department;
        this.jobGrade = jobGrade;
        this.hireDate = hireDate;
        this.status = EmployeeStatus.ACTIVE;   // 新進員工一定是在職
    }

    public void changeAssignment(String name, Department department, JobGrade jobGrade) {   // 改名、調部門、調職級
        this.name = name;
        this.department = department;
        this.jobGrade = jobGrade;
    }

    public void resign() {                     // 離職：不刪資料，只改狀態
        if (this.status == EmployeeStatus.RESIGNED) {
            throw new InvalidStateException("員工已離職");
        }
        this.status = EmployeeStatus.RESIGNED;
    }
}
