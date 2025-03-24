package hei.school.ticketsmanageapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ticketSales")
public class TicketSales implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "ticketSalesId", nullable = false)
    private Long ticketSalesId;

    @Column(name = "soldQuantity", nullable = false, columnDefinition = "INT DEFAULT 0")
    private int soldQuantity;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "createdAt", nullable = false)
    private Timestamp createdAt;

    @ManyToOne
    @JoinColumn(name = "ticketsId")
    private Ticket ticket;
}
