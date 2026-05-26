package it.tennisconnect.backend.mappers;

import it.tennisconnect.backend.dto.*;
import it.tennisconnect.backend.entities.*;
import it.tennisconnect.backend.entities.publication.Article;
import it.tennisconnect.backend.entities.publication.Video;

/**
 * Utility statiche per la conversione entity → DTO.
 * Stessa struttura di Ridfix MapperUtils.
 */
public final class MapperUtils {
    private MapperUtils() {}

    public static UserDTOs.UserResponse userToResponse(User u) {
        return new UserDTOs.UserResponse(
                u.getId(),
                u.getEmail(),
                u.getFirstName(),
                u.getLastName(),
                u.getProfileImageUrl(),
                u.getRegistrationDate(),
                u.getRole()
        );
    }

    public static ArticleDTOs.ArticleResponse articleToResponse(Article a, long commentsCount) {
        return new ArticleDTOs.ArticleResponse(
                a.getId(),
                a.getTitle(),
                a.getContent(),
                a.getReadTime(),
                a.getCategory(),
                a.getCreatedAt(),
                a.getAuthor().getFirstName() + " " + a.getAuthor().getLastName(),
                commentsCount
        );
    }

    public static VideoDTOs.VideoResponse videoToResponse(Video v) {
        return new VideoDTOs.VideoResponse(
                v.getId(),
                v.getTitle(),
                v.getVideoUrl(),
                v.getDurationSeconds(),
                v.getCreatedAt(),
                v.getAuthor().getFirstName() + " " + v.getAuthor().getLastName()
        );
    }

    public static CommentDTOs.CommentResponse commentToResponse(Comment c) {
        return new CommentDTOs.CommentResponse(
                c.getId(),
                c.getText(),
                c.getCreatedAt(),
                c.getUser().getFirstName() + " " + c.getUser().getLastName(),
                c.getPublication().getId()
        );
    }

    public static PlayerDTOs.PlayerResponse playerToResponse(Player p) {
        return new PlayerDTOs.PlayerResponse(
                p.getId(),
                p.getFirstName(),
                p.getLastName(),
                p.getRanking(),
                p.getCountry(),
                p.getFlag(),
                p.getAge(),
                p.getHeight(),
                p.getDominantHand(),
                p.getTitles(),
                p.getGrandSlams(),
                p.getImageUrl()
        );
    }

    public static TournamentDTOs.TournamentResponse tournamentToResponse(Tournament t, long matchesCount) {
        return new TournamentDTOs.TournamentResponse(
                t.getId(),
                t.getName(),
                t.getLocation(),
                t.getSurface(),
                t.getYear(),
                matchesCount
        );
    }

    public static MatchDTOs.MatchResponse matchToResponse(Match m) {
        return new MatchDTOs.MatchResponse(
                m.getId(),
                m.getTournament().getId(),
                m.getTournament().getName(),
                playerToResponse(m.getPlayer1()),
                playerToResponse(m.getPlayer2()),
                m.getScore(),
                m.getMatchDate(),
                m.getRound()
        );
    }
}
