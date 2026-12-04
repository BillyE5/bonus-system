package com.billye5.bonus.organization.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.billye5.bonus.organization.dto.EmployeeRequest;
import com.billye5.bonus.organization.dto.EmployeeResponse;
import com.billye5.bonus.organization.dto.EmployeeUpdateRequest;
import com.billye5.bonus.organization.entity.EmployeeStatus;
import com.billye5.bonus.organization.service.EmployeeService;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@PreAuthorize("hasRole('HR')")             // 整個 Controller 只有 HR 能用
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping                                      // 例：/api/employees?departmentId=2&keyword=王&page=0&size=5&sort=hireDate,desc
    public PagedModel<EmployeeResponse> search(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) EmployeeStatus status,
            @RequestParam(required = false) String keyword,
            @ParameterObject                         // 讓 Swagger 把 page、size、sort 顯示成三個欄位
            @PageableDefault(size = 20, sort = "employeeNo") Pageable pageable) {   // 沒傳時的預設值
        return new PagedModel<>(employeeService.search(departmentId, status, keyword, pageable));   // 包成穩定的 JSON 格式
    }

    @GetMapping("/{id}")
    public EmployeeResponse findById(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.create(request);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        return employeeService.update(id, request);
    }

    @PostMapping("/{id}/resign")                      // 動作型 API：不是 DELETE，員工資料要留著
    public EmployeeResponse resign(@PathVariable Long id) {
        return employeeService.resign(id);
    }
}
