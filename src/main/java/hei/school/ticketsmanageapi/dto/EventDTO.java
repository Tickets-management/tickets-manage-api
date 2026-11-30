package hei.school.ticketsmanageapi.dto;

import hei.school.ticketsmanageapi.model.enums.EventStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Instant;

public class EventDTO {
    private Long eventId;
    private LocalDate date;
    private String description;
    private String location;
    private LocalTime time;
    private EventStatus status;
    private String title;
    private String organizerName;
    private Instant createdAt;

    public EventDTO(Long eventId, LocalDate date, String description, String location, LocalTime time,
                    EventStatus status, String title, String organizerName, Instant createdAt) {
        this.eventId = eventId;
        this.date = date;
        this.description = description;
        this.location = location;
        this.time = time;
        this.status = status;
        this.title = title;
        this.organizerName = organizerName;
        this.createdAt = createdAt;
    }

    public Long getEventId() { return eventId; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public LocalTime getTime() { return time; }
    public EventStatus getStatus() { return status; }
    public String getTitle() { return title; }
    public String getOrganizerName() { return organizerName; }
    public Instant getCreatedAt() { return createdAt; }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setOrganizerName(String organizerName) {
        this.organizerName = organizerName;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
