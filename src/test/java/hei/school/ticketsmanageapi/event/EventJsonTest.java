package hei.school.ticketsmanageapi.event;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.User;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** La fiche publique d'un événement ne doit révéler aucun client. */
class EventJsonTest {
    private final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();

    @Test
    void public_event_json_does_not_expose_reservations() {
        User client = new User();
        client.setName("Client confidentiel");
        client.setEmail("client@example.com");
        Reservation reservation = new Reservation();
        reservation.setUser(client);

        Event event = new Event();
        event.setTitle("Concert");
        event.setReservations(List.of(reservation));

        String json = mapper.writeValueAsString(event);

        assertThat(json).contains("Concert").doesNotContain("reservations").doesNotContain("client@example.com");
    }
}
