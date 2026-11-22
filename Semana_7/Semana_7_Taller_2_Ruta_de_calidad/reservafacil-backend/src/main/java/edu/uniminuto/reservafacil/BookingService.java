package edu.uniminuto.reservafacil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class BookingService {
    private final SlotRepository slots;
    private final BookingRepository bookings;

    BookingService(SlotRepository slots, BookingRepository bookings) {
        this.slots = slots;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    List<SlotResponse> availableSlots(LocalDate date) {
        return slots.findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAt(
                        date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream()
                .filter(slot -> slot.getStartsAt().isAfter(LocalDateTime.now()))
                .filter(slot -> !bookings.existsBySlotIdAndStatus(slot.getId(), Booking.Status.ACTIVE))
                .map(slot -> new SlotResponse(slot.getId(), slot.getStartsAt(), true))
                .toList();
    }

    @Transactional
    BookingResponse create(CreateBookingRequest request) {
        String name = request.name().trim();
        if (name.length() < 2 || name.length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre debe tener entre 2 y 80 caracteres");
        }
        Slot slot = slots.findByIdForUpdate(request.slotId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Horario no encontrado"));
        if (!slot.getStartsAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El horario debe ser futuro");
        }
        if (bookings.existsBySlotIdAndStatus(slot.getId(), Booking.Status.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El horario ya está reservado");
        }
        return BookingResponse.from(bookings.save(new Booking(name, request.email(), slot)));
    }

    @Transactional(readOnly = true)
    BookingResponse get(Long id) {
        return BookingResponse.from(findBooking(id));
    }

    @Transactional
    void cancel(Long id) {
        Booking booking = bookings.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
        // Serialize cancellation with creation for the same slot.
        slots.findByIdForUpdate(booking.getSlot().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Horario no encontrado"));
        if (booking.getStatus() != Booking.Status.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya fue cancelada");
        }
        booking.cancel();
    }

    private Booking findBooking(Long id) {
        return bookings.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }
}
