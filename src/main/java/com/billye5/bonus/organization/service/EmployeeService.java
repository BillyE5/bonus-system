package com.billye5.bonus.organization.service;

import com.billye5.bonus.organization.dto.EmployeeRequest;
import com.billye5.bonus.organization.dto.EmployeeResponse;
import com.billye5.bonus.organization.dto.EmployeeUpdateRequest;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.EmployeeStatus;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.organization.repository.EmployeeRepository;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.billye5.bonus.common.BadRequestException;
import com.billye5.bonus.common.DuplicateNameException;
import com.billye5.bonus.common.NotFoundException;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final DepartmentService departmentService;
    private final JobGradeService jobGradeService;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentService departmentService,
                           JobGradeService jobGradeService) {
        this.employeeRepository = employeeRepository;
        this.departmentService = departmentService;
        this.jobGradeService = jobGradeService;
    }

    private static final Set<String> SORTABLE = Set.of("employeeNo", "name", "hireDate");   // 允許排序的欄位（白名單）

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> search(Long departmentId, EmployeeStatus status, String keyword, Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new BadRequestException("不支援的排序欄位：" + order.getProperty() + "，可用：" + SORTABLE);
            }
        }
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.strip();   // 空字串當作沒填
        return employeeRepository.search(departmentId, status, kw, pageable)
                .map(EmployeeResponse::from);           // Page 也有 map()：轉換內容，分頁資訊保留
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(getById(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByEmployeeNo(request.employeeNo())) {
            throw new DuplicateNameException("員工編號已存在");
        }
        Department department = departmentService.getById(request.departmentId());   // 找不到 → 404
        JobGrade jobGrade = jobGradeService.getById(request.jobGradeId());
        Employee employee = new Employee(request.employeeNo(), request.name(),
                department, jobGrade, request.hireDate());
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = getById(id);
        Department department = departmentService.getById(request.departmentId());
        JobGrade jobGrade = jobGradeService.getById(request.jobGradeId());
        employee.changeAssignment(request.name(), department, jobGrade);
        return EmployeeResponse.from(employee);         // dirty checking，不用 save()
    }

    @Transactional
    public EmployeeResponse resign(Long id) {
        Employee employee = getById(id);
        employee.resign();                              // 已離職 → 409
        return EmployeeResponse.from(employee);
    }

    public Employee getById(Long id) {                        // 給考績、計算模組取 Entity 用
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("找不到員工 id=" + id));
    }
}
