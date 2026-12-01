package com.hostel.controller;

import com.hostel.config.AppConstants;
import com.hostel.dto.FeeForm;
import com.hostel.entity.Fee;
import com.hostel.exception.BusinessException;
import com.hostel.exception.DbErrorHelper;
import com.hostel.service.FeeService;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Extra pages besides CRUD:
 *   POST /fees/{id}/pay   mark one fee as paid   (stored procedure)
 *   POST /fees/generate   create fees for a month (stored procedure)
 */
@Controller
@RequestMapping("/fees")
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    /** filter: all / paid / unpaid / overdue */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "all") String filter, Model model) {
        List<Fee> fees = feeService.search(q, filter);
        model.addAttribute("fees", fees);
        model.addAttribute("pendingAmount", feeService.pendingAmount(fees));
        model.addAttribute("q", q);
        model.addAttribute("filter", filter);
        model.addAttribute("currentMonth", YearMonth.now().toString());
        return "fees/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(feeService.newForm(), model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            return showForm(feeService.toForm(id), model);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/fees";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("feeForm") FeeForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            boolean isNew = (form.getId() == null);
            feeService.save(form);
            redirect.addFlashAttribute("successMessage",
                    isNew ? "Fee record added successfully." : "Fee record updated successfully.");
            return "redirect:/fees";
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
            feeService.delete(id);
            redirect.addFlashAttribute("successMessage", "Fee record deleted.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", DbErrorHelper.message(ex));
        }
        return "redirect:/fees";
    }

    @PostMapping("/{id}/pay")
    public String markPaid(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            if (feeService.markPaid(id)) {
                redirect.addFlashAttribute("successMessage", "Fee marked as paid (today's date).");
            } else {
                redirect.addFlashAttribute("errorMessage", "This fee is already paid.");
            }
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", DbErrorHelper.message(ex));
        }
        return "redirect:/fees";
    }

    /** month comes from <input type="month">, e.g. "2024-05" */
    @PostMapping("/generate")
    public String generate(@RequestParam String month, RedirectAttributes redirect) {
        try {
            int created = feeService.generateMonthlyFees(month);
            redirect.addFlashAttribute("successMessage",
                    created + " fee record(s) created for " + month + ". Students who already had a fee were skipped.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", "Could not generate fees. Please select a valid month.");
        }
        return "redirect:/fees";
    }

    private String showForm(FeeForm form, Model model) {
        model.addAttribute("feeForm", form);
        model.addAttribute("students", feeService.studentsForForm());
        model.addAttribute("statuses", AppConstants.FEE_STATUSES);
        return "fees/form";
    }
}
