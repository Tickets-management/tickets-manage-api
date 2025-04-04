package hei.school.ticketsmanageapi.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import hei.school.ticketsmanageapi.model.enums.TicketType;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@ToString
@EqualsAndHashCode
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tickets")
public class Ticket implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "ticket_id" , nullable = false)
    private Long ticketId;

    @Enumerated(EnumType.STRING)
    private TicketType type;

    @Column(name = "price", nullable = false)
    private double price;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "max_per_user")
    private int maxPerUser;

    @ManyToOne
    @JoinColumn(name = "event_id")
    @JsonBackReference
    private Event event;

    @OneToMany(mappedBy = "ticket")
    @JsonIgnore
    private List<Reservation> reservation;

    @OneToMany(mappedBy = "ticket")
    @JsonManagedReference
    private List<TicketSales> ticketSales;

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public TicketType getType() {
        return type;
    }

    public void setType(TicketType type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public int getMaxPerUser() {
        return maxPerUser;
    }

    public void setMaxPerUser(int maxPerUser) {
        this.maxPerUser = maxPerUser;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public List<Reservation> getReservation() {
        return reservation;
    }

    public void setReservation(List<Reservation> reservation) {
        this.reservation = reservation;
    }

    public List<TicketSales> getTicketSales() {
        return ticketSales;
    }

    public void setTicketSales(List<TicketSales> ticketSales) {
        this.ticketSales = ticketSales;
    }
}
