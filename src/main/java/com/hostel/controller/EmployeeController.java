package com.hostel.controller;

import com.hostel.config.AppConstants;
import com.hostel.dto.EmployeeForm;
import com.hostel.entity.Employee;
import com.hostel.exception.BusinessException;
import com.hostel.exception.DbErrorHelper;
import com.hostel.service.EmployeeService;
import com.hostel.service.RoomService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Only ADMIN can open these pages (see SecurityConfig).
 */
@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final RoomService roomService;   // only used for the block list

    public EmployeeController(EmployeeService employeeService, RoomService roomService) {
        this.employeeService = employeeService;
        this.roomService = roomService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "") String designation, Model model) {
        List<Employee> employees = employeeService.search(q, designation);
        model.addAttribute("employees", employees);
        model.addAttribute("totalSalary", employeeService.totalSalary(employees));
        model.addAttribute("q", q);
        model.addAttribute("designation", designation);
        model.addAttribute("designations", AppConstants.DESIGNATIONS);
        return "employees/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(employeeService.newForm(), model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            return showForm(employeeService.toForm(id), model);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/employees";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("employeeForm") EmployeeForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            boolean isNew = (form.getId() == null);
            employeeService.save(form);
            redirect.addFlashAttribute("successMessage",
                    isNew ? "Employee added successfully." : "Employee updated successfully.");
            return "redirect:/employees";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", DbErrorHelper.message(ex));
        }
        return showForm(form, model);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            employeeService.delete(id);
            redirect.addFlashAttribute("successMessage", "Employee deleted.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", DbErrorHelper.message(ex));
        }
        return "redirect:/employees";
    }

    private String showForm(EmployeeForm form, Model model) {
        model.addAttribute("employeeForm", form);
        model.addAttribute("blocks", roomService.allBlocks());
        model.addAttribute("designations", AppConstants.DESIGNATIONS);
        model.addAttribute("shifts", AppConstants.SHIFTS);
        return "employees/form";
    }
}
