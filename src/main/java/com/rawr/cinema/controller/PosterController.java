package com.rawr.cinema.controller;

import com.rawr.cinema.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posters")
public class PosterController {
    
    @Autowired
    private MovieService movieService;
    
    @GetMapping("/{movieId}")
    public ResponseEntity<byte[]> getMoviePoster(@PathVariable Long movieId) {
        byte[] posterData = movieService.getMoviePoster(movieId);
        
        if (posterData == null) {
            return ResponseEntity.notFound().build();
        }
        
        String contentType = movieService.getPosterContentType(movieId);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentLength(posterData.length);
        headers.setCacheControl("max-age=86400"); // Cache for 24 hours
        
        return new ResponseEntity<>(posterData, headers, HttpStatus.OK);
    }
}