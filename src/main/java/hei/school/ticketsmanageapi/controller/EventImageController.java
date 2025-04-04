package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.EventImage;
import hei.school.ticketsmanageapi.service.EventImageService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/images")
public class EventImageController {
    private final EventImageService eventImageService;

    public EventImageController(EventImageService eventImageService) {
        this.eventImageService = eventImageService;
    }

    @GetMapping("/event/paginate")
    public ResponseEntity<Page<EventImage>> getAllEventImages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "imageUrl") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventImageService.findAllEventImages(page, size, sortBy, direction));
    }

    @GetMapping("/image/{id}")
    public ResponseEntity<EventImage> getEventImageById(@PathVariable Long id) {
        return eventImageService.findEventImageById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/admin")
    public ResponseEntity<EventImage> uploadEventImage(@RequestBody EventImage image) {
        EventImage savedImage = eventImageService.saveImage(image);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedImage);
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> deleteEventImage(@PathVariable Long id) {
        if (eventImageService.findEventImageById(id).isPresent()) {
            eventImageService.deleteImage(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
