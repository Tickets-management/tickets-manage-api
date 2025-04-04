package hei.school.ticketsmanageapi.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.sql.Timestamp;

@Entity
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ticketSales")
public class TicketSales implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "ticket_sales_id", nullable = false)
    private Long ticketSalesId;

    @Column(name = "sold_quantity", nullable = false, columnDefinition = "INT DEFAULT 0")
    private int soldQuantity;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @ManyToOne
    @JoinColumn(name = "tickets_id")
    @JsonBackReference
    private Ticket ticket;

    public Long getTicketSalesId() {
        return ticketSalesId;
    }

    public void setTicketSalesId(Long ticketSalesId) {
        this.ticketSalesId = ticketSalesId;
    }

    public int getSoldQuantity() {
        return soldQuantity;
    }

    public void setSoldQuantity(int soldQuantity) {
        this.soldQuantity = soldQuantity;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }
}
