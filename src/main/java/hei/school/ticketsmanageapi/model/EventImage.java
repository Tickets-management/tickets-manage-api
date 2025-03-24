package hei.school.ticketsmanageapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "eventImage")
public class EventImage implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "imageId" , nullable = false)
    private Long imageId;

    @Column(name = "imageUrl" , nullable = false)
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "eventId")
    private Event event;
}
