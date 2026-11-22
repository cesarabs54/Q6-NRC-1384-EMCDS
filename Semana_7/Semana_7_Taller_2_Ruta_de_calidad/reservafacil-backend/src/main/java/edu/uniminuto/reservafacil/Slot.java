package edu.uniminuto.reservafacil;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "slots")
class Slot {
    @Id
    private String id;

    @Column(nullable = false)
    private LocalDateTime startsAt;

    protected Slot() {
    }

    Slot(String id, LocalDateTime startsAt) {
        this.id = id;
        this.startsAt = startsAt;
    }

    String getId() {
        return id;
    }

    LocalDateTime getStartsAt() {
        return startsAt;
    }
}
