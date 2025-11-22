package de.infinimotion.backend.endpoint;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
@Path("/order-transaction")
public class OrderTx {

    @Inject
    RequestReply requester;

    @POST
    @Path("/create")
    public OrderTransaction createOrderTransaction(OrderTransaction orderTransaction) throws Exception {
        int showId = orderTransaction.getTickets().stream().findAny().map(Eintrittskarte::getShow).map(Vorstellung::getId).orElse(-1);
        if (orderTransaction.getTickets().stream().anyMatch(ticket -> ticket.getShow().getId() != showId)) {
            throw new IllegalArgumentException("tickets for different show ids");
        } else if (orderTransaction.getTickets().getFirst().getShow().getStart().isBefore(LocalDateTime.ofInstant(Instant.now(), ZoneId.systemDefault()))) {
            throw new IllegalStateException("show already started");
        }

        List<String> notCancelledTicketsFilter = List.of("eq;show.id;int;" + showId, "null;order.cancelled;date;1970-01-01T00:00:00");
        CommandWrapper listTicketsRequest = new CommandListEintrittskarte(notCancelledTicketsFilter).serialize().generateIds();
        List<Eintrittskarte> listTickets = CommandListEintrittskarteResponse.deserialize(requester.request(listTicketsRequest)).getList();
        if (checkDuplicateTickets(listTickets, orderTransaction.getTickets())) {
            requester.request(new CommandRollback().serialize().tx(listTicketsRequest));
            throw new IllegalArgumentException("duplicate: ticket for already reserved/booked seat");
        }

        CommandWrapper orderRequest = new CommandCreateBestellung(orderTransaction.getOrder()).serialize().tx(listTicketsRequest);
        Bestellung orderResponse = CommandCreateBestellungResponse.deserialize(requester.request(orderRequest)).getBestellung();

        AtomicInteger countDown = new AtomicInteger(orderTransaction.getTickets().size());
        List<Eintrittskarte> ticketResponses = orderTransaction.getTickets().stream().map(ticket -> {
            try {
                ticket.setOrder(orderResponse);
                CommandWrapper ticketRequest = new CommandCreateEintrittskarte(ticket).serialize().tx(orderRequest);
                if (countDown.decrementAndGet() == 0) {
                    ticketRequest.commit();
                }
                return CommandCreateEintrittskarteResponse.deserialize(requester.request(ticketRequest)).getEintrittskarte();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).toList();

        orderTransaction.setOrder(orderResponse);
        orderTransaction.setTickets(ticketResponses);
        return orderTransaction;
    }

    private boolean checkDuplicateTickets(List<Eintrittskarte> existingTickets, List<Eintrittskarte> newTickets) {
        List<Eintrittskarte> tickets = new LinkedList<>(existingTickets);
        tickets.addAll(newTickets);

        return newTickets.stream().anyMatch(ticket -> tickets.stream()
                .anyMatch(otherTicket ->
                        ticket != otherTicket && Objects.equals(ticket.getSeat().getId(), otherTicket.getSeat().getId())));
    }

}
