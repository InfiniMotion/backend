package de.infinimotion.backend;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.reactive.messaging.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

@ApplicationScoped
@Path("/request")
public class RequestResource {

    @Inject
    BetterRequestReply requester;

    @GET
    @Path("/kinosaal")
    public List<Kinosaal> listKinosaal() throws IOException, ExecutionException, InterruptedException {
        CommandListKinosaal request = new CommandListKinosaal();

        CommandWrapper response = requester.request(request.serialize().generateIds());
        return CommandListKinosaalResponse.deserialize(response).getList();
    }

    @GET
    @Path("/kinosaal/create")
    public Kinosaal createKinosaal(@QueryParam("name") String name) throws IOException, ExecutionException, InterruptedException {
        CommandCreateKinosaal request = new CommandCreateKinosaal();
        request.setName(name);

        CommandWrapper response = requester.request(request.serialize().generateIds());
        return CommandCreateKinosaalResponse.deserialize(response).getHall();
    }

}
