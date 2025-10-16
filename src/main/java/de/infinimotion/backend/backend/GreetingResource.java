package de.infinimotion.backend.backend;

import de.infinimotion.backend.Eintrittskarte;
import io.smallrye.reactive.messaging.annotations.Incomings;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import java.util.logging.Logger;

@ApplicationScoped
@Path("/hello")
public class GreetingResource {

    @GET
    public Eintrittskarte hello() {
        Eintrittskarte ticket = new Eintrittskarte();
        ticket.setId(123456);
        ticket.setCode("ABCDEF");
        return ticket;
    }

    @Incoming("test")
    public void consume(final String test) {
        System.out.println(test);
    }

}
