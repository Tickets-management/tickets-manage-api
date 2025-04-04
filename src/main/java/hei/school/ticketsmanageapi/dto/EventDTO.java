package hei.school.ticketsmanageapi.dto;

import hei.school.ticketsmanageapi.model.enums.EventStatus;

import java.sql.Date;
import java.sql.Time;
import java.time.Instant;

public class EventDTO {
    private Long eventId;
    private Date date;
    private String description;
    private String location;
    private Time time;
    private EventStatus status;
    private String title;
    private String organizerName;
    private Instant createdAt;

    public EventDTO(Long eventId, Date date, String description, String location, Time time,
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
    public Date getDate() { return date; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public Time getTime() { return time; }
    public EventStatus getStatus() { return status; }
    public String getTitle() { return title; }
    public String getOrganizerName() { return organizerName; }
    public Instant getCreatedAt() { return createdAt; }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setTime(Time time) {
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
