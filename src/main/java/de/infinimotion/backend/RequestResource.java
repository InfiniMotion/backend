package de.infinimotion.backend;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.reactive.messaging.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

@ApplicationScoped
@Path("/")
public class RequestResource {

    @Inject
    BetterRequestReply requester;

    @GET
    @Path("/kinosaal")
    public List<Kinosaal> listKinosaal() throws IOException, ExecutionException, InterruptedException {
        CommandListKinosaal request = new CommandListKinosaal();
        CommandWrapper response = requester.request(request.serialize().generateIds().commit());
        return CommandListKinosaalResponse.deserialize(response).getList();
    }

    @POST
    @Path("/kinosaal/create")
    public Kinosaal createKinosaal(Kinosaal hall) throws IOException, ExecutionException, InterruptedException {
        CommandCreateKinosaal request = new CommandCreateKinosaal();
        request.setName(hall.getName());

        CommandWrapper response = requester.request(request.serialize().generateIds().commit());
        return CommandCreateKinosaalResponse.deserialize(response).getHall();
    }

}
