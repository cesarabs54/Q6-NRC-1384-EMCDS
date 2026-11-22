package edu.uniminuto.reservafacil;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class BookingController {
    private final BookingService service;

    BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/slots")
    List<SlotResponse> slots(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.availableSlots(date);
    }

    @PostMapping("/bookings")
    ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        BookingResponse result = service.create(request);
        return ResponseEntity.created(URI.create("/api/bookings/" + result.id())).body(result);
    }

    @GetMapping("/bookings/{id}")
    BookingResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @DeleteMapping("/bookings/{id}")
    ResponseEntity<Void> cancel(@PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }
}

record CreateBookingRequest(
        @NotBlank String name,
        @NotBlank @Size(max = 254) @Email
        @Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") String email,
        @NotBlank String slotId) {
}

record SlotResponse(String id, LocalDateTime startsAt, boolean available) {
}

record BookingResponse(Long id, String name, String email, String slotId, Booking.Status status) {
    static BookingResponse from(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getName(), booking.getEmail(),
                booking.getSlot().getId(), booking.getStatus());
    }
}
