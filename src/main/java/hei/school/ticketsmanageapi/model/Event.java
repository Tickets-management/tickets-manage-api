package hei.school.ticketsmanageapi.model;

import hei.school.ticketsmanageapi.model.enums.EventStatus.EventStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.time.Instant;
import java.util.List;

@Data
@Entity
@Table(name = "events")
@NoArgsConstructor
@AllArgsConstructor
public class Event implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "eventId", nullable = false)
    private Long eventId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Temporal(TemporalType.DATE)
    @Column(name = "date", nullable = false, columnDefinition = "DATE DEFAULT CURRENT_DATE")
    private Date date;

    @Temporal(TemporalType.TIME)
    @Column(name = "time", nullable = false, columnDefinition = "TIME DEFAULT CURRENT_TIME")
    private Time time;

    @Column(name = "location", nullable = false, length = 200)
    private String location;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @ManyToOne
    @JoinColumn(name = "id_organizer", nullable = false)
    private User id_organizer;

    @Column(name = "created-at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private Instant created_at;

    @OneToMany(mappedBy = "event")
    private List<Ticket> ticket;

    @OneToMany(mappedBy = "event")
    private List<Reservation> reservations;

    @ManyToOne
    @JoinColumn(name = "userId")
    private User user;

    @OneToMany(mappedBy = "event")
    private List<EventImage> images;
}
