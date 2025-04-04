package hei.school.ticketsmanageapi.dto;

import hei.school.ticketsmanageapi.model.Ticket;

import java.util.List;

public class EventWithTicketsDTO {
    private Long eventId;
    private String title;
    private List<Ticket> tickets;

    public EventWithTicketsDTO(Long eventId, String title, List<Ticket> tickets) {
        this.eventId = eventId;
        this.title = title;
        this.tickets = tickets;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }
}
