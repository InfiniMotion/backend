package de.infinimotion.backend.endpoint;

import de.infinimotion.model.backend.OmdbMovie;
import de.infinimotion.model.backend.OmdbSearch;
import io.quarkus.rest.client.reactive.ClientQueryParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/")
@RegisterRestClient(configKey = "omdb-api")
@ClientQueryParam(name = "apikey", value = "${omdb.api-key}")
public interface OmdbApi {

    @GET
    OmdbSearch searchByTitle(@QueryParam("s") String title);

    @GET
    @ClientQueryParam(name = "plot", value = "full")
    OmdbMovie getById(@QueryParam("i") String id);

    @GET
    @ClientQueryParam(name = "plot", value = "full")
    OmdbMovie getByTitle(@QueryParam("t") String title);

}
