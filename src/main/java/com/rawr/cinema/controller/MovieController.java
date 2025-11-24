package com.rawr.cinema.controller;

import com.rawr.cinema.entity.Movie;
import com.rawr.cinema.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Optional;

@Controller
@RequestMapping("/admin/movies")
public class MovieController {
    
    @Autowired
    private MovieService movieService;
    
    @GetMapping
    public String listMovies(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        return "admin/movies/list";
    }
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("movie", new Movie());
        model.addAttribute("isEdit", false);  // Explicitly set to false
        return "admin/movies/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Movie> movie = movieService.getMovieById(id);
        if (movie.isPresent()) {
            model.addAttribute("movie", movie.get());
            model.addAttribute("isEdit", true);  // Explicitly set to true
            return "admin/movies/form";
        } else {
            redirectAttributes.addFlashAttribute("error", "Movie not found");
            return "redirect:/admin/movies";
        }
    }
    
    @PostMapping("/save")
    public String saveMovie(@ModelAttribute Movie movie,
                           @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
                           RedirectAttributes redirectAttributes) {
        try {
            if (posterFile != null && !posterFile.isEmpty()) {
                movieService.saveMovieWithPoster(movie, posterFile);
            } else {
                movieService.saveMovie(movie);
            }
            redirectAttributes.addFlashAttribute("success", "Movie saved successfully");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save movie: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/admin/movies";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            movieService.deleteMovie(id);
            redirectAttributes.addFlashAttribute("success", "Movie deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete movie: " + e.getMessage());
        }
        return "redirect:/admin/movies";
    }
    
    @GetMapping("/view/{id}")
    public String viewMovie(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Movie> movie = movieService.getMovieById(id);
        if (movie.isPresent()) {
            model.addAttribute("movie", movie.get());
            return "admin/movies/view";
        } else {
            redirectAttributes.addFlashAttribute("error", "Movie not found");
            return "redirect:/admin/movies";
        }
    }
}