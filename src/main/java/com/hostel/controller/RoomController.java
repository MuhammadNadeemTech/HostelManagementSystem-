package com.hostel.controller;

import com.hostel.config.AppConstants;
import com.hostel.dto.RoomForm;
import com.hostel.entity.RoomOccupancy;
import com.hostel.exception.BusinessException;
import com.hostel.exception.DbErrorHelper;
import com.hostel.service.RoomService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /** filter: all / available / full / empty */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "all") String filter, Model model) {
        List<RoomOccupancy> rooms = roomService.search(q, filter);
        model.addAttribute("rooms", rooms);
        model.addAttribute("q", q);
        model.addAttribute("filter", filter);
        model.addAttribute("totalBeds", rooms.stream().mapToInt(RoomOccupancy::getCapacity).sum());
        model.addAttribute("freeBeds", rooms.stream().mapToInt(RoomOccupancy::getAvailable).sum());
        return "rooms/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(roomService.newForm(), model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            return showForm(roomService.toForm(id), model);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/rooms";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("roomForm") RoomForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, model);
        }
        try {
            boolean isNew = (form.getId() == null);
            roomService.save(form);
            redirect.addFlashAttribute("successMessage",
                    isNew ? "Room added successfully." : "Room updated successfully.");
            return "redirect:/rooms";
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
            long students = roomService.delete(id);
            String message = "Room deleted.";
            if (students > 0) {
                message += " " + students + " student(s) are now 'Not Allocated'.";
            }
            redirect.addFlashAttribute("successMessage", message);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", DbErrorHelper.message(ex));
        }
        return "redirect:/rooms";
    }

    private String showForm(RoomForm form, Model model) {
        model.addAttribute("roomForm", form);
        model.addAttribute("blocks", roomService.allBlocks());
        model.addAttribute("roomTypes", AppConstants.ROOM_TYPES);
        return "rooms/form";
    }
}
