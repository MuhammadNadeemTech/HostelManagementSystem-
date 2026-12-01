package com.hostel.service;

import com.hostel.dto.EmployeeForm;
import com.hostel.entity.Block;
import com.hostel.entity.Employee;
import com.hostel.exception.BusinessException;
import com.hostel.repository.BlockRepository;
import com.hostel.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final BlockRepository blockRepository;

    public EmployeeService(EmployeeRepository employeeRepository, BlockRepository blockRepository) {
        this.employeeRepository = employeeRepository;
        this.blockRepository = blockRepository;
    }

    /** designation = null or "" means all designations */
    @Transactional(readOnly = true)
    public List<Employee> search(String q, String designation) {
        return employeeRepository.search(q == null ? "" : q.trim(),
                designation == null ? "" : designation);
    }

    @Transactional(readOnly = true)
    public Employee findById(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Employee not found."));
    }

    public EmployeeForm newForm() {
        EmployeeForm form = new EmployeeForm();
        form.setDesignation("Warden");
        form.setShift("Morning");
        form.setSalary(new BigDecimal("30000"));
        form.setJoiningDate(LocalDate.now());
        return form;
    }

    @Transactional(readOnly = true)
    public EmployeeForm toForm(Integer id) {
        Employee e = findById(id);
        EmployeeForm form = new EmployeeForm();
        form.setId(e.getId());
        form.setFullName(e.getFullName());
        form.setCnic(e.getCnic());
        form.setPhone(e.getPhone());
        form.setDesignation(e.getDesignation());
        form.setShift(e.getShift());
        form.setBlockId(e.getBlock().getId());
        form.setSalary(e.getSalary());
        form.setJoiningDate(e.getJoiningDate());
        return form;
    }

    @Transactional
    public void save(EmployeeForm form) {
        int currentId = (form.getId() == null) ? 0 : form.getId();

        if (employeeRepository.existsByCnicAndIdNot(form.getCnic(), currentId)) {
            throw new BusinessException("An employee with CNIC " + form.getCnic() + " already exists.");
        }

        Block block = blockRepository.findById(form.getBlockId())
                .orElseThrow(() -> new BusinessException("Selected block was not found."));

        Employee employee = (form.getId() == null) ? new Employee() : findById(form.getId());
        employee.setFullName(form.getFullName().trim());
        employee.setCnic(form.getCnic());
        employee.setPhone(form.getPhone());
        employee.setDesignation(form.getDesignation());
        employee.setShift(form.getShift());
        employee.setBlock(block);
        employee.setSalary(form.getSalary());
        employee.setJoiningDate(form.getJoiningDate());
        employeeRepository.save(employee);
    }

    @Transactional
    public void delete(Integer id) {
        employeeRepository.delete(findById(id));
    }

    /** total monthly salary of a list of employees */
    public BigDecimal totalSalary(List<Employee> employees) {
        return employees.stream()
                .map(Employee::getSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
