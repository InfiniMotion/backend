package de.infinimotion.backend.endpoint;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@ApplicationScoped
@Path("/statistics")
public class Statistics {

    @Inject
    RequestReply requester;

    @GET
    @Path("/list")
    public StatisticsReduced list() throws Exception {
        CommandListStatistics request = new CommandListStatistics();
        CommandWrapper requestWrapper = request.serialize().generateIds().commit();
        CommandListStatisticsResponse response = CommandListStatisticsResponse.deserialize(requester.request(requestWrapper));

        StatisticsReduced stats = new StatisticsReduced();
        stats.setMovies(response.getMovies().stream().map(movieStats -> {
            StatisticsFilmReduced reduced = new StatisticsFilmReduced();
            reduced.setMovie(movieStats.getMovie());
            reduced.setTickets(movieStats.getTickets().size());
            reduced.setEarnings(movieStats.getEarnings());
            return reduced;
        }).toList());
        stats.setShows(response.getShows().stream().map(showStats -> {
            StatisticsVorstellungReduced reduced = new StatisticsVorstellungReduced();
            reduced.setShow(showStats.getShow());
            reduced.setTickets(showStats.getTickets().size());
            reduced.setEarnings(showStats.getEarnings());
            return reduced;
        }).toList());
        return stats;
    }

}
