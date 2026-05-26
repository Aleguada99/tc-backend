package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.VideoDTOs;
import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.entities.publication.Video;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.VideoRepository;
import it.tennisconnect.backend.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class VideoService {

    private final VideoRepository videos;

    public VideoService(VideoRepository videos) {
        this.videos = videos;
    }

    public List<VideoDTOs.VideoResponse> findAll() {
        return videos.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(MapperUtils::videoToResponse)
                .toList();
    }

    public VideoDTOs.VideoResponse findById(UUID id) {
        Video v = videos.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Video non trovato: " + id));
        return MapperUtils.videoToResponse(v);
    }

    @Transactional
    public VideoDTOs.VideoResponse create(VideoDTOs.VideoRequest req) {
        User author = SecurityUtils.currentUser();
        Video video = new Video();
        video.setTitle(req.title());
        video.setVideoUrl(req.videoUrl());
        video.setDurationSeconds(req.durationSeconds());
        video.setAuthor(author);
        videos.save(video);
        return MapperUtils.videoToResponse(video);
    }

    @Transactional
    public void delete(UUID id) {
        Video video = videos.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Video non trovato: " + id));
        User current = SecurityUtils.currentUser();
        if (!video.getAuthor().getId().equals(current.getId())
                && !current.getRole().name().equals("ROLE_ADMIN")) {
            throw new ApiExceptions.Forbidden("Puoi eliminare solo i tuoi video");
        }
        videos.delete(video);
    }
}
