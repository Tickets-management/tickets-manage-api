package hei.school.ticketsmanageapi.model;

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
    @Column(name = "ticketId" , nullable = false)
    private Long ticketId;

    @Enumerated(EnumType.STRING)
    private TicketType type;

    @Column(name = "price", nullable = false)
    private double price;

    @Column(name = "availableQuantity", nullable = false)
    private int availableQuantity;

    @Column(name = "maxPerUser")
    private int maxPerUser;

    @ManyToOne
    @JoinColumn(name = "eventId")
    private Event event;

    @OneToMany(mappedBy = "ticket")
    private List<Reservation> reservation;

    @OneToMany(mappedBy = "ticket")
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
