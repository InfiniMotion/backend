package de.infinimotion.backend.util;

import de.infinimotion.backend.task.ShowPlanner;
import de.infinimotion.model.backend.CommandCreatePlanResponse;
import de.infinimotion.model.backend.CommandException;
import de.infinimotion.model.backend.CommandWrapper;
import de.infinimotion.model.backend.RequestReply;
import io.quarkus.scheduler.Scheduler;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicReference;

@ApplicationScoped
public class BetterRequestReply implements RequestReply {

    @Channel("command")
    Emitter<CommandWrapper> emitter;

    private static final Map<String, AtomicReference<CommandWrapper>> RESPONSES = new ConcurrentHashMap<>();

    @Incoming("command-replies")
    void processReply(CommandWrapper wrapper) {
        AtomicReference<CommandWrapper> responseRef = RESPONSES.get(wrapper.getRequest());
        if (responseRef == null) {
            return;
        }

        synchronized (responseRef) {
            responseRef.set(wrapper);
            responseRef.notifyAll();
        }
    }

    @Override
    public CommandWrapper request(CommandWrapper wrapper) throws ExecutionException, InterruptedException, IOException {
        wrapper.setRequest(UUID.randomUUID().toString());

        AtomicReference<CommandWrapper> responseRef = new AtomicReference<>();
        synchronized (responseRef) {
            RESPONSES.put(wrapper.getRequest(), responseRef);
            try {
                emitter.send(wrapper).toCompletableFuture().get();

                CommandWrapper response;
                do {
                    responseRef.wait();
                    response = responseRef.get();
                } while (response == null);

                if (CommandException.isType(response)) {
                    throw new RuntimeException(CommandException.deserialize(response).getException());
                }
                intercept(response);
                return response;
            } finally {
                RESPONSES.remove(wrapper.getRequest());
            }
        }
    }

    @Inject
    ShowPlanner showPlanner;

    private void intercept(CommandWrapper response) {
        if (response.getType().equals(CommandCreatePlanResponse.class.getSimpleName())) {
            new Thread(() -> {
                try {
                    showPlanner.planShows();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
    }

}
