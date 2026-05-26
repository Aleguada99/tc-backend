package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.VideoDTOs;
import it.tennisconnect.backend.services.VideoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videos;

    public VideoController(VideoService videos) {
        this.videos = videos;
    }

    @GetMapping
    public List<VideoDTOs.VideoResponse> list() {
        return videos.findAll();
    }

    @GetMapping("/{id}")
    public VideoDTOs.VideoResponse getById(@PathVariable UUID id) {
        return videos.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public VideoDTOs.VideoResponse create(@Valid @RequestBody VideoDTOs.VideoRequest req) {
        return videos.create(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public void delete(@PathVariable UUID id) {
        videos.delete(id);
    }
}
