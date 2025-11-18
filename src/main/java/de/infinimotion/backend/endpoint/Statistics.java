package de.infinimotion.backend.endpoint;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import java.util.List;

@ApplicationScoped
@Path("/statistics")
public class Statistics {

    @Inject
    RequestReply requester;

    @GET
    @Path("/movies")
    public List<StatisticsFilm> listMovies() throws Exception {
        CommandListStatistics request = new CommandListStatistics();
        request.setMovies(true);
        CommandWrapper requestWrapper = request.serialize().generateIds().commit();
        return CommandListStatisticsResponse.deserialize(requester.request(requestWrapper)).getMovies();
    }

    @GET
    @Path("/shows")
    public List<StatisticsVorstellung> listShows() throws Exception {
        CommandListStatistics request = new CommandListStatistics();
        request.setShows(true);
        CommandWrapper requestWrapper = request.serialize().generateIds().commit();
        return CommandListStatisticsResponse.deserialize(requester.request(requestWrapper)).getShows();
    }

}
