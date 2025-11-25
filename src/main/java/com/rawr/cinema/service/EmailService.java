package com.rawr.cinema.service;

import com.rawr.cinema.entity.Booking;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private TemplateEngine templateEngine;
    
    @Value("${cinema.name:Rawr Cinema}")
    private String cinemaName;
    
    @Value("${cinema.email:noreply@rawrcinema.com}")
    private String cinemaEmail;
    
    @Value("${cinema.phone:+679 123 4567}")
    private String cinemaPhone;
    
    @Value("${cinema.address:123 Cinema Street, Suva, Fiji}")
    private String cinemaAddress;
    
    @Value("${cinema.website:https://rawrcinema.com}")
    private String cinemaWebsite;
    
    public void sendBookingConfirmation(Booking booking) throws MessagingException, UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        // Set email properties
        helper.setTo(booking.getEmail());
        helper.setFrom(cinemaEmail, cinemaName);
        helper.setSubject("🎬 Booking Confirmation - " + booking.getBookingReference());
        
        // Create template context
        Context context = createEmailContext(booking);
        
        // Process the email template
        String htmlContent = templateEngine.process("email/booking-confirmation", context);
        helper.setText(htmlContent, true);
        
        // Send the email
        mailSender.send(message);
    }
    
    public void sendBookingCancellation(Booking booking, String reason) throws MessagingException, UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setTo(booking.getEmail());
        helper.setFrom(cinemaEmail, cinemaName);
        helper.setSubject("❌ Booking Cancelled - " + booking.getBookingReference());
        
        Context context = createEmailContext(booking);
        context.setVariable("reason", reason);
        
        String htmlContent = templateEngine.process("email/booking-cancellation", context);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }
    
    private Context createEmailContext(Booking booking) {
        Context context = new Context();
        context.setVariable("booking", booking);
        context.setVariable("cinemaName", cinemaName);
        context.setVariable("cinemaEmail", cinemaEmail);
        context.setVariable("cinemaPhone", cinemaPhone);
        context.setVariable("cinemaAddress", cinemaAddress);
        context.setVariable("cinemaWebsite", cinemaWebsite);
        
        // Format dates and times for display
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        
        context.setVariable("formattedShowDate", booking.getShow().getShowDate().format(dateFormatter));
        context.setVariable("formattedStartTime", booking.getShow().getStartTime().format(timeFormatter));
        
        if (booking.getShow().getEndTime() != null) {
            context.setVariable("formattedEndTime", booking.getShow().getEndTime().format(timeFormatter));
        }
        
        // Calculate booking details
        int numberOfSeats = booking.getBookingItems() != null ? booking.getBookingItems().size() : 1;
        BigDecimal pricePerSeat = booking.getShow().getTicketPrice();
        
        context.setVariable("numberOfSeats", numberOfSeats);
        context.setVariable("pricePerSeat", pricePerSeat);
        
        return context;
    }
}