package hei.school.ticketsmanageapi.model;

import hei.school.ticketsmanageapi.model.enums.TicketType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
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
}
