package com.hostel.controller;

import com.hostel.config.AppConstants;
import com.hostel.dto.StudentForm;
import com.hostel.exception.BusinessException;
import com.hostel.exception.DbErrorHelper;
import com.hostel.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pages:
 *   GET  /students              list + search
 *   GET  /students/new          empty form
 *   GET  /students/{id}/edit    filled form
 *   POST /students/save         add or update
 *   POST /students/{id}/delete  delete
 */
@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("students", studentService.search(q));
        model.addAttribute("q", q);
        return "students/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(studentService.newForm(), model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            return showForm(studentService.toForm(id), model);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/students";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("studentForm") StudentForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);   // show the form again with error messages
        }
        try {
            boolean isNew = (form.getId() == null);
            studentService.save(form);
            redirect.addFlashAttribute("successMessage",
                    isNew ? "Student added successfully." : "Student updated successfully.");
            return "redirect:/students";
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
            studentService.delete(id);
            redirect.addFlashAttribute("successMessage", "Student and his/her fee records deleted.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", DbErrorHelper.message(ex));
        }
        return "redirect:/students";
    }

    /** put the form and the dropdown lists in the model */
    private String showForm(StudentForm form, Model model) {
        model.addAttribute("studentForm", form);
        model.addAttribute("rooms", studentService.roomsForForm(form.getRoomId()));
        model.addAttribute("genders", AppConstants.GENDERS);
        model.addAttribute("departments", AppConstants.DEPARTMENTS);
        return "students/form";
    }
}
