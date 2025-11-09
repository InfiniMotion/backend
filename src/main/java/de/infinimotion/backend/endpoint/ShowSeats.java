package de.infinimotion.backend.endpoint;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

import java.util.*;

@ApplicationScoped
@Path("/show-seats")
public class ShowSeats {

    @Inject
    RequestReply requester;

    @GET
    @Path("/{show}")
    public Map<String, List<Sitzplatz>> getShowSeats(@PathParam("show") int showId) throws Exception {
        CommandGetVorstellung requestShow = new CommandGetVorstellung(showId);
        CommandWrapper requestShowWrapper = requestShow.serialize().generateIds();
        Vorstellung show = CommandGetVorstellungResponse.deserialize(requester.request(requestShowWrapper)).getVorstellung();

        CommandListSitzplatz requestSeats = new CommandListSitzplatz(List.of("eq;row.hall.id;int;" + show.getHall().getId()));
        CommandWrapper requestSeatsWrapper = requestSeats.serialize().tx(requestShowWrapper);
        List<Sitzplatz> seats = CommandListSitzplatzResponse.deserialize(requester.request(requestSeatsWrapper)).getList();

        CommandListEintrittskarte requestTickets = new CommandListEintrittskarte(List.of("eq;show.id;int;" + showId));
        CommandWrapper requestTicketsWrapper = requestTickets.serialize().tx(requestShowWrapper).commit();
        List<Eintrittskarte> tickets = CommandListEintrittskarteResponse.deserialize(requester.request(requestTicketsWrapper)).getList();

        List<Sitzplatz> reservedSeats = tickets.stream()
                .filter(ticket -> ticket.getOrder().getCancelled() == null && ticket.getOrder().getReserved() != null)
                .map(Eintrittskarte::getSeat).toList();
        List<Sitzplatz> bookedSeats = tickets.stream()
                .filter(ticket -> ticket.getOrder().getCancelled() == null && ticket.getOrder().getBooked() != null)
                .map(Eintrittskarte::getSeat).toList();

        return Map.of("seats", seats, "reserved", reservedSeats, "booked", bookedSeats);
    }

}
