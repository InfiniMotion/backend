package de.infinimotion.backend;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

@ApplicationScoped
@Path("/kinosaal")
public class KinosaalResource {

    @Inject
    BetterRequestReply requester;

    @GET
    public List<Kinosaal> listKinosaal() throws IOException, ExecutionException, InterruptedException {
        CommandListKinosaal request = new CommandListKinosaal();
        CommandWrapper response = requester.request(request.serialize().generateIds().commit());
        return CommandListKinosaalResponse.deserialize(response).getList();
    }

    @GET
    @Path("/{id}")
    public Kinosaal getKinosaal(@PathParam("id") Integer id) throws IOException, ExecutionException, InterruptedException {
        CommandGetKinosaal request = new CommandGetKinosaal();
        request.setId(id);

        CommandWrapper response = requester.request(request.serialize().generateIds().commit());
        return CommandGetKinosaalResponse.deserialize(response).getHall();
    }

    @POST
    public Kinosaal createKinosaal(Kinosaal hall) throws IOException, ExecutionException, InterruptedException {
        CommandCreateKinosaal request = new CommandCreateKinosaal();
        request.setName(hall.getName());

        CommandWrapper response = requester.request(request.serialize().generateIds().commit());
        return CommandCreateKinosaalResponse.deserialize(response).getHall();
    }

    @PUT
    public Kinosaal updateKinosaal(Kinosaal hall) throws IOException, ExecutionException, InterruptedException {
        CommandUpdateKinosaal request = new CommandUpdateKinosaal();
        request.setHall(hall);

        CommandWrapper response = requester.request(request.serialize().generateIds().commit());
        return CommandUpdateKinosaal.deserialize(response).getHall();
    }

    @DELETE
    public Kinosaal deleteKinosaal(Kinosaal hall) throws IOException, ExecutionException, InterruptedException {
        CommandDeleteKinosaal request = new CommandDeleteKinosaal();
        request.setHall(hall);

        CommandWrapper response = requester.request(request.serialize().generateIds().commit());
        return CommandDeleteKinosaalResponse.deserialize(response).getHall();
    }

}
