package de.infinimotion.backend.endpoint;

import de.infinimotion.model.backend.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
@Path("/order-transaction")
public class OrderTx {

    @Inject
    RequestReply requester;

    @POST
    @Path("/create")
    public OrderTransaction createOrderTransaction(OrderTransaction orderTransaction) throws Exception {
        CommandWrapper orderRequest = new CommandCreateBestellung(orderTransaction.getOrder()).serialize().generateIds();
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

}
