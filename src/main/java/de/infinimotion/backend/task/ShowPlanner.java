package de.infinimotion.backend.task;

import de.infinimotion.model.backend.*;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class ShowPlanner {

    @Inject
    RequestReply requester;

    @Scheduled(every = "1h", delay = 10, delayUnit = TimeUnit.SECONDS)
    void planShows() throws Exception {
        CommandWrapper requestPlans = new CommandListPlan().serialize().generateIds();
        List<Plan> plans = CommandListPlanResponse.deserialize(requester.request(requestPlans)).getList();

        CommandWrapper requestShows = new CommandListVorstellung().serialize().tx(requestPlans);
        List<Vorstellung> shows = CommandListVorstellungResponse.deserialize(requester.request(requestShows)).getList();

        boolean changed = false;
        LocalDate todayPlus14 = LocalDate.now().plusDays(14);
        for (Plan plan : plans) {
            if (plan.getFirst().isAfter(todayPlus14)) continue;

            for (int i = 0; i < 14; i++) {
                LocalDate day = LocalDate.now().plusDays(i);
                if (day.getDayOfWeek().getValue() != plan.getWeekday()) continue;

                boolean exists = shows.stream().anyMatch(show -> show.getHall().getId().equals(plan.getHall().getId())
                        && show.getMovie().getId().equals(plan.getMovie().getId())
                        && show.getStart().toLocalTime().equals(plan.getTime())
                        && show.getStart().toLocalDate().equals(day));
                if (exists) continue;

                Vorstellung show = new Vorstellung();
                show.setHall(plan.getHall());
                show.setMovie(plan.getMovie());
                show.setStart(LocalDateTime.of(day, plan.getTime()));

                CommandCreateVorstellung requestNewShow = new CommandCreateVorstellung();
                requestNewShow.setVorstellung(show);
                Vorstellung newShow = CommandCreateVorstellungResponse.deserialize(requester.request(requestNewShow.serialize().tx(requestPlans))).getVorstellung();
                System.out.println("Creating show: " + newShow);
                changed = true;
            }
        }

        if (changed) {
            CommandWrapper commit = new CommandListVorstellung().serialize().tx(requestPlans).commit();
            CommandListVorstellungResponse.deserialize(requester.request(commit));
            System.out.println("Committed");
        }
    }

}
