package com.billye5.bonus.organization.repository;

import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.EmployeeStatus;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByDepartmentId(Long departmentId);   // 依 employee.department.id 判斷，Spring Data 自動產生 SQL

    boolean existsByEmployeeNo(String employeeNo);

    // 條件都是「選填」：參數是 null 就等於不篩選這個條件
    // keyword 要 CAST：null 放進 CONCAT 時 Hibernate 猜不出型別，會用 bytea 傳給 PostgreSQL → 型別不符報錯
    @Query(value = """
            SELECT e FROM Employee e
            JOIN FETCH e.department d
            JOIN FETCH e.jobGrade
            WHERE (:departmentId IS NULL OR d.id = :departmentId)
              AND (:status IS NULL OR e.status = :status)
              AND (:keyword IS NULL
                   OR e.name LIKE CONCAT('%', CAST(:keyword AS String), '%')
                   OR e.employeeNo LIKE CONCAT('%', CAST(:keyword AS String), '%'))
            """,
           countQuery = """
            SELECT COUNT(e) FROM Employee e
            WHERE (:departmentId IS NULL OR e.department.id = :departmentId)
              AND (:status IS NULL OR e.status = :status)
              AND (:keyword IS NULL
                   OR e.name LIKE CONCAT('%', CAST(:keyword AS String), '%')
                   OR e.employeeNo LIKE CONCAT('%', CAST(:keyword AS String), '%'))
            """)                                            // 算總筆數用：不需要 JOIN FETCH
    Page<Employee> search(Long departmentId, EmployeeStatus status, String keyword, Pageable pageable);

    // 批次計算用：一次拿到員工＋職級，避免迴圈裡每個人再查一次職級（N+1）
    @Query("SELECT e FROM Employee e JOIN FETCH e.jobGrade WHERE e.status = :status ORDER BY e.employeeNo")
    List<Employee> findAllWithJobGradeByStatus(EmployeeStatus status);
}
