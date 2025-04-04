package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.model.EventImage;
import hei.school.ticketsmanageapi.model.TicketSales;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventImageRepository extends JpaRepository<EventImage, Long> {
    Page<EventImage> findAll(Pageable pageable);
    Optional<EventImage> findByImageId(Long imageId);

    @Query("select count(i) from EventImage i")
    int getTotalImages(Long imageId);
}
