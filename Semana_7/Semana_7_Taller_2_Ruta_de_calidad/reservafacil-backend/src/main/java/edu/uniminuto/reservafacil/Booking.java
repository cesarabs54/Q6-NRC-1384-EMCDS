package edu.uniminuto.reservafacil;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "bookings")
class Booking {
    enum Status { ACTIVE, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @ManyToOne(optional = false)
    @JoinColumn(name = "slot_id", nullable = false)
    private Slot slot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    protected Booking() {
    }

    Booking(String name, String email, Slot slot) {
        this.name = name;
        this.email = email;
        this.slot = slot;
        this.status = Status.ACTIVE;
    }

    Long getId() { return id; }
    String getName() { return name; }
    String getEmail() { return email; }
    Slot getSlot() { return slot; }
    Status getStatus() { return status; }
    void cancel() { status = Status.CANCELLED; }
}
