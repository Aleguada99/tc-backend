package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.publication.Video;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VideoRepository extends JpaRepository<Video, UUID> {

    List<Video> findAllByOrderByCreatedAtDesc();
}
