package com.rawr.cinema.controller;

import com.rawr.cinema.entity.CinemaHall;
import com.rawr.cinema.service.CinemaHallService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/halls")
public class CinemaHallController {
    
    @Autowired
    private CinemaHallService cinemaHallService;
    
    @GetMapping
    public String listHalls(Model model) {
        model.addAttribute("halls", cinemaHallService.getAllHalls());
        model.addAttribute("activeHallsCount", cinemaHallService.getActiveHallsCount());
        model.addAttribute("totalCapacity", cinemaHallService.getTotalSeatsCapacity());
        return "admin/halls/list";
    }
    
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("hall", new CinemaHall());
        model.addAttribute("hallTypes", CinemaHall.HallType.values());
        model.addAttribute("isEdit", false);
        return "admin/halls/form";
    }
    
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<CinemaHall> hall = cinemaHallService.getHallById(id);
        if (hall.isPresent()) {
            model.addAttribute("hall", hall.get());
            model.addAttribute("hallTypes", CinemaHall.HallType.values());
            model.addAttribute("isEdit", true);
            return "admin/halls/form";
        } else {
            redirectAttributes.addFlashAttribute("error", "Hall not found");
            return "redirect:/admin/halls";
        }
    }
    
    @PostMapping("/save")
    public String saveHall(@ModelAttribute CinemaHall hall,
                          @RequestParam(value = "isEdit", required = false) Boolean isEdit,
                          RedirectAttributes redirectAttributes) {
        try {
            if (Boolean.TRUE.equals(isEdit) && hall.getId() != null) {
                cinemaHallService.updateHall(hall.getId(), hall);
                redirectAttributes.addFlashAttribute("success", "Hall updated successfully");
            } else {
                cinemaHallService.createHall(hall);
                redirectAttributes.addFlashAttribute("success", "Hall created successfully");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save hall: " + e.getMessage());
        }
        return "redirect:/admin/halls";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteHall(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            cinemaHallService.deleteHall(id);
            redirectAttributes.addFlashAttribute("success", "Hall deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete hall: " + e.getMessage());
        }
        return "redirect:/admin/halls";
    }
    
    @GetMapping("/view/{id}")
    public String viewHall(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<CinemaHall> hall = cinemaHallService.getHallById(id);
        if (hall.isPresent()) {
            model.addAttribute("hall", hall.get());
            return "admin/halls/view";
        } else {
            redirectAttributes.addFlashAttribute("error", "Hall not found");
            return "redirect:/admin/halls";
        }
    }
    
    @PostMapping("/toggle-status/{id}")
    public String toggleHallStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<CinemaHall> hallOptional = cinemaHallService.getHallById(id);
            if (hallOptional.isPresent()) {
                CinemaHall hall = hallOptional.get();
                hall.setIsActive(!hall.getIsActive());
                cinemaHallService.saveHall(hall);
                String status = hall.getIsActive() ? "activated" : "deactivated";
                redirectAttributes.addFlashAttribute("success", "Hall " + status + " successfully");
            } else {
                redirectAttributes.addFlashAttribute("error", "Hall not found");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update hall status: " + e.getMessage());
        }
        return "redirect:/admin/halls";
    }
}