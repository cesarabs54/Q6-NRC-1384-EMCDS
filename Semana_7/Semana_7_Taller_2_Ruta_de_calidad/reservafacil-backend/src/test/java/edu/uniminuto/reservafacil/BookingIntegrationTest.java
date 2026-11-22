package edu.uniminuto.reservafacil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@AutoConfigureMockMvc
class BookingIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired SlotRepository slots;
    @Autowired BookingService service;

    @BeforeEach
    void reset() {
        jdbc.update("DELETE FROM bookings");
        slots.save(new Slot("past", LocalDateTime.now().minusDays(1)));
    }

    @Test
    void fullBookingLifecycleAndPersistence() throws Exception {
        String tomorrow = LocalDate.now().plusDays(1).toString();
        mvc.perform(get("/api/slots").param("date", tomorrow))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("slot-101"))
                .andExpect(jsonPath("$[0].available").value(true));

        String body = mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ana Pérez","email":"ana@example.com","slotId":"slot-101"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();

        assertThat(jdbc.queryForObject("SELECT count(*) FROM bookings WHERE id = ? AND status = 'ACTIVE'",
                Integer.class, id)).isEqualTo(1);
        mvc.perform(get("/api/bookings/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.slotId").value("slot-101"));
        mvc.perform(get("/api/slots").param("date", tomorrow))
                .andExpect(jsonPath("$[0].id").value("slot-102"));
        mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Luis","email":"luis@example.com","slotId":"slot-101"}
                                """))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/bookings/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/bookings/{id}", id)).andExpect(jsonPath("$.status").value("CANCELLED"));
        mvc.perform(get("/api/slots").param("date", tomorrow))
                .andExpect(jsonPath("$[0].id").value("slot-101"));
        mvc.perform(delete("/api/bookings/{id}", id)).andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidInputAndMissingEntities() throws Exception {
        for (String body : List.of(
                "{\"name\":\"A\",\"email\":\"ana@example.com\",\"slotId\":\"slot-101\"}",
                "{\"name\":\"" + "A".repeat(81) + "\",\"email\":\"ana@example.com\",\"slotId\":\"slot-101\"}",
                "{\"name\":\"Ana\",\"email\":\"invalido\",\"slotId\":\"slot-101\"}",
                "{\"name\":\"Ana\",\"email\":\"ana@example.com\"}",
                "{\"name\":\"Ana\",\"email\":\"ana@example.com\",\"slotId\":\"past\"}")) {
            mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        }
        mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"ana@example.com\",\"slotId\":\"missing\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/bookings/999999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/bookings/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/slots").param("date", "no-fecha")).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM bookings", Integer.class)).isZero();
    }

    @Test
    void acceptsNameBoundaries() throws Exception {
        for (String name : List.of("An", "A".repeat(80))) {
            String body = json.writeValueAsString(
                    new CreateBookingRequest(name, "ana@example.com", "slot-101"));
            String response = mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            long id = json.readTree(response).get("id").asLong();
            mvc.perform(delete("/api/bookings/{id}", id)).andExpect(status().isNoContent());
        }
    }

    @Test
    void concurrentRequestsCannotBookSameSlot() throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        var start = new CountDownLatch(1);
        try {
            var task = (java.util.concurrent.Callable<Integer>) () -> {
                start.await();
                try {
                    service.create(new CreateBookingRequest("Ana", "ana@example.com", "slot-101"));
                    return 201;
                } catch (ResponseStatusException ex) {
                    return ex.getStatusCode().value();
                }
            };
            Future<Integer> first = executor.submit(task);
            Future<Integer> second = executor.submit(task);
            start.countDown();
            assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(201, 409);
            assertThat(jdbc.queryForObject(
                    "SELECT count(*) FROM bookings WHERE slot_id = 'slot-101' AND status = 'ACTIVE'",
                    Integer.class)).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }
}
