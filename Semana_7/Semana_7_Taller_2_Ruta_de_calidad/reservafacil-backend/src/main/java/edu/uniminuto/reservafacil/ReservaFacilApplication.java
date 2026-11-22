package edu.uniminuto.reservafacil;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ReservaFacilApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReservaFacilApplication.class, args);
    }

    @Bean
    CommandLineRunner seedSlots(SlotRepository slots) {
        return args -> {
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            for (int day = 0; day < 14; day++) {
                for (int hour = 0; hour < 2; hour++) {
                    int number = 101 + day * 2 + hour;
                    slots.save(new Slot("slot-" + number,
                            tomorrow.plusDays(day).atTime(LocalTime.of(9 + hour, 0))));
                }
            }
        };
    }
}
