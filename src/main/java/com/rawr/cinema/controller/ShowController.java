package com.rawr.cinema.controller;

import com.rawr.cinema.entity.CinemaHall;
import com.rawr.cinema.entity.Movie;
import com.rawr.cinema.entity.Show;
import com.rawr.cinema.service.CinemaHallService;
import com.rawr.cinema.service.MovieService;
import com.rawr.cinema.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/shows")
public class ShowController {
    
    @Autowired
    private ShowService showService;
    @Autowired
    private MovieService movieService;
    @Autowired
    private CinemaHallService cinemaHallService;
    
    
    @GetMapping
    public String listShows(Model model) {
        model.addAttribute("shows", showService.getAllShows());
        model.addAttribute("upcomingShows", showService.getUpcomingShows());
        model.addAttribute("activeShowsCount", showService.getActiveShowsCount());
        return "admin/shows/list";
    }
    
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("show", new Show());
        model.addAttribute("movies", showService.getAllActiveMovies());
        model.addAttribute("halls", showService.getAllActiveHalls());
        model.addAttribute("isEdit", false);
        return "admin/shows/form";
    }
    
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Show> show = showService.getShowById(id);
        if (show.isPresent()) {
            model.addAttribute("show", show.get());
            model.addAttribute("movies", showService.getAllActiveMovies());
            model.addAttribute("halls", showService.getAllActiveHalls());
            model.addAttribute("isEdit", true);
            return "admin/shows/form";
        } else {
            redirectAttributes.addFlashAttribute("error", "Show not found");
            return "redirect:/admin/shows";
        }
    }
    
    @PostMapping("/save")
public String saveShow(@ModelAttribute Show show,
                      @RequestParam("movie.id") Long movieId,
                      @RequestParam("cinemaHall.id") Long cinemaHallId,
                      @RequestParam(value = "isEdit", required = false) Boolean isEdit,
                      RedirectAttributes redirectAttributes) {
    try {
        // Debug logging
        System.out.println("=== Show Save Debug ===");
        System.out.println("Movie ID: " + movieId);
        System.out.println("Cinema Hall ID: " + cinemaHallId);
        System.out.println("Show Date: " + show.getShowDate());
        System.out.println("Start Time: " + show.getStartTime());
        System.out.println("Base Price: " + show.getBasePrice());
        System.out.println("Ticket Price: " + show.getTicketPrice());
        System.out.println("Available Seats (before): " + show.getAvailableSeats());
        
        // Fetch the movie and cinema hall entities
        Movie movie = movieService.getMovieById(movieId)
            .orElseThrow(() -> new Exception("Movie not found with ID: " + movieId));
        CinemaHall cinemaHall = cinemaHallService.getHallById(cinemaHallId)
            .orElseThrow(() -> new Exception("Cinema Hall not found with ID: " + cinemaHallId));
        
        // Set the relationships
        show.setMovie(movie);
        show.setCinemaHall(cinemaHall);
        
        // Explicitly set available_seats to hall capacity if not set
        if (show.getAvailableSeats() == null) {
            show.setAvailableSeats(cinemaHall.getTotalSeats());
            System.out.println("Set available seats to: " + cinemaHall.getTotalSeats());
        }
        
        // Ensure base price and ticket price are set
        if (show.getBasePrice() == null && show.getTicketPrice() != null) {
            show.setBasePrice(show.getTicketPrice());
        }
        if (show.getTicketPrice() == null && show.getBasePrice() != null) {
            show.setTicketPrice(show.getBasePrice());
        }
        
        // Ensure boolean fields are set
        if (show.getIsActive() == null) {
            show.setIsActive(true);
        }
        if (show.getIsDeleted() == null) {
            show.setIsDeleted(false);
        }
        
        System.out.println("Available Seats (after): " + show.getAvailableSeats());
        System.out.println("Cinema Hall Total Seats: " + cinemaHall.getTotalSeats());
        
        if (Boolean.TRUE.equals(isEdit) && show.getId() != null) {
            showService.updateShow(show.getId(), show);
            redirectAttributes.addFlashAttribute("success", "Show updated successfully");
        } else {
            showService.createShow(show);
            redirectAttributes.addFlashAttribute("success", "Show created successfully");
        }
        
    } catch (Exception e) {
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("error", "Failed to save show: " + e.getMessage());
    }
    return "redirect:/admin/shows";
}
    
    @GetMapping("/delete/{id}")
    public String deleteShow(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            showService.deleteShow(id);
            redirectAttributes.addFlashAttribute("success", "Show deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete show: " + e.getMessage());
        }
        return "redirect:/admin/shows";
    }
    
    @GetMapping("/view/{id}")
    public String viewShow(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Show> show = showService.getShowById(id);
        if (show.isPresent()) {
            model.addAttribute("show", show.get());
            return "admin/shows/view";
        } else {
            redirectAttributes.addFlashAttribute("error", "Show not found");
            return "redirect:/admin/shows";
        }
    }
    
    @PostMapping("/toggle-status/{id}")
    public String toggleShowStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Show> showOptional = showService.getShowById(id);
            if (showOptional.isPresent()) {
                Show show = showOptional.get();
                show.setIsActive(!show.getIsActive());
                showService.saveShow(show);
                String status = show.getIsActive() ? "activated" : "deactivated";
                redirectAttributes.addFlashAttribute("success", "Show " + status + " successfully");
            } else {
                redirectAttributes.addFlashAttribute("error", "Show not found");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update show status: " + e.getMessage());
        }
        return "redirect:/admin/shows";
    }
}