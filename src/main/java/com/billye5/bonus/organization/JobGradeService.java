package com.billye5.bonus.organization;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.billye5.bonus.common.DuplicateNameException;
import com.billye5.bonus.common.NotFoundException;

@Service
public class JobGradeService {
    private final JobGradeRepository jobGradeRepository;

    public JobGradeService(JobGradeRepository jobGradeRepository) {
        this.jobGradeRepository = jobGradeRepository;
    }

    @Transactional(readOnly = true)
    public List<JobGradeResponse> findAll() {
        return jobGradeRepository.findAll().stream()
                .map(JobGradeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobGradeResponse findById(Long id) {
        return JobGradeResponse.from(getById(id));
    }

    JobGrade getById(Long id) {                               // 給同 package 的 EmployeeService 用
        return jobGradeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("找不到職級 id=" + id));
    }

    @Transactional
    public JobGradeResponse create(String name) {
        if (jobGradeRepository.existsByName(name)) {
            throw new DuplicateNameException("職級名稱已存在");
        }
        return JobGradeResponse.from(jobGradeRepository.save(new JobGrade(name)));
    }
}
