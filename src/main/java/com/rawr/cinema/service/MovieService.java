package com.rawr.cinema.service;

import com.rawr.cinema.entity.Movie;
import com.rawr.cinema.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class MovieService {
    
    @Autowired
    private MovieRepository movieRepository;
    
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
    
    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }
    
    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }
    
    public Movie saveMovieWithPoster(Movie movie, MultipartFile posterFile) throws IOException {
        if (posterFile != null && !posterFile.isEmpty()) {
            // Validate file type
            String contentType = posterFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("File must be an image");
            }
            
            // Validate file size (5MB limit)
            if (posterFile.getSize() > 5 * 1024 * 1024) {
                throw new IllegalArgumentException("File size must not exceed 5MB");
            }
            
            movie.setPosterData(posterFile.getBytes());
            movie.setPosterContentType(posterFile.getContentType());
            movie.setPosterFilename(posterFile.getOriginalFilename());
        }
        return movieRepository.save(movie);
    }
    
    public void deleteMovie(Long id) {
        movieRepository.deleteById(id);
    }
    
    public byte[] getMoviePoster(Long movieId) {
        Optional<Movie> movie = movieRepository.findById(movieId);
        return movie.map(Movie::getPosterData).orElse(null);
    }
    
    public String getPosterContentType(Long movieId) {
        Optional<Movie> movie = movieRepository.findById(movieId);
        return movie.map(Movie::getPosterContentType).orElse("image/jpeg");
    }
}