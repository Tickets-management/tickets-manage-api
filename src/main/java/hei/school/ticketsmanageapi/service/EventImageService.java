package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.EventImage;
import hei.school.ticketsmanageapi.repository.EventImageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EventImageService {
    private final EventImageRepository eventImageRepository;

    public EventImageService(EventImageRepository eventImageRepository) {
        this.eventImageRepository = eventImageRepository;
    }

    public Page<EventImage> findAllEventImages(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EventImage> pageResult = eventImageRepository.findAll(pageable);

        // Log pour vérifier le contenu
        pageResult.getContent().forEach(image -> System.out.println("EventImage: " + image.getImageUrl()));

        return pageResult;
    }


    public Optional<EventImage> findEventImageById(Long id) {
        return eventImageRepository.findByImageId(id);
    }

    public EventImage saveImage(EventImage image) {
        return eventImageRepository.save(image);
    }

    public void deleteImage(Long id) {
        eventImageRepository.deleteById(id);
    }
}
