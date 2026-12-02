package com.billye5.bonus.organization.service;

import com.billye5.bonus.organization.dto.EmployeeRequest;
import com.billye5.bonus.organization.dto.EmployeeResponse;
import com.billye5.bonus.organization.dto.EmployeeUpdateRequest;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.organization.repository.EmployeeRepository;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAllWithDepartmentAndJobGrade().stream()
                .map(EmployeeResponse::from)            // DTO 轉換要在交易內做，否則 LAZY 欄位讀不到
                .toList();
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

    private Employee getById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("找不到員工 id=" + id));
    }
}
