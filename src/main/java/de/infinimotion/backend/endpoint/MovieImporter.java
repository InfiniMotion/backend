package de.infinimotion.backend.endpoint;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.Arrays;
import java.util.List;

@ApplicationScoped
@Path("/importer")
public class MovieImporter {

    /*
    Schnittstelle Abfrage für Vorstellung: Liste mit allen Sitzplätzen mit gebucht/reserviert/frei
     */

    @Inject
    RequestReply requester;

    @RestClient
    OmdbApi omdbApi;

    @POST
    @Path("/import")
    public Film importMovie(@QueryParam("id") String id) throws Exception {
        OmdbMovie omdbMovie = omdbApi.getById(id);
        Film film = new Film();
        film.setTitle(omdbMovie.getTitle());
        film.setImage(omdbMovie.getPoster());

        CommandWrapper requestCategories = new CommandListFilmkategorie().serialize().generateIds();
        CommandWrapper responseCategories = requester.request(requestCategories);
        List<Filmkategorie> categories = CommandListFilmkategorieResponse.deserialize(responseCategories).getList();
        String[] splitGenres = omdbMovie.getGenre().split(",");
        List<String> genres = Arrays.stream(splitGenres).map(String::toLowerCase).toList();
        Filmkategorie category = categories.stream().filter(c -> genres.contains(c.getName().toLowerCase())).findFirst().orElse(null);

        if (category == null) {
            CommandCreateFilmkategorie requestNewCategory = new CommandCreateFilmkategorie();
            Filmkategorie newCategory = new Filmkategorie();
            newCategory.setName(splitGenres[0]);
            requestNewCategory.setFilmkategorie(newCategory);

            CommandWrapper responseNewCategory = requester.request(requestNewCategory.serialize().tx(requestCategories));
            category = CommandCreateFilmkategorie.deserialize(responseNewCategory).getFilmkategorie();
        }

        film.setCategory(category);
        film.setDuration(Integer.parseInt(omdbMovie.getRuntime().split(" ")[0]));
        film.setDescription(omdbMovie.getPlot());
        short rating = switch (omdbMovie.getRated()) {
            case "G" -> 0;
            case "PG" -> 6;
            case "PG-13", "TV-14" -> 12;
            case "R" -> 16;
            case "NC-17" -> 18;
            default -> 0;
        };
        film.setRating(rating);

        CommandCreateFilm requestNewFilm = new CommandCreateFilm();
        requestNewFilm.setFilm(film);
        CommandWrapper responseNewFilm = requester.request(requestNewFilm.serialize().tx(requestCategories).commit());
        return CommandCreateFilm.deserialize(responseNewFilm).getFilm();
    }

    @GET
    @Path("/search")
    public OmdbSearch search(@QueryParam("title") String title) {
        return omdbApi.searchByTitle(title);
    }

    @GET
    @Path("/id")
    public OmdbMovie getById(@QueryParam("id") String id) {
        return omdbApi.getById(id);
    }

    @GET
    @Path("/title")
    public OmdbMovie getByTitle(@QueryParam("title") String title) {
        return omdbApi.getByTitle(title);
    }

}
