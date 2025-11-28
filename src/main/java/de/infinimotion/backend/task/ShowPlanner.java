package de.infinimotion.backend.task;

import de.infinimotion.model.backend.*;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@ApplicationScoped
public class ShowPlanner {

    private static final ReentrantLock LOCK = new ReentrantLock();

    @Inject
    RequestReply requester;

    @Scheduled(every = "1h", delay = 10, delayUnit = TimeUnit.SECONDS)
    public void planShows() throws Exception {
        LOCK.lock();
        try {
            LocalDateTime today = LocalDateTime.now();
            LocalDateTime todayPlus14 = LocalDateTime.now().plusDays(14);

            List<String> planFilter = List.of("le;first;date;" + todayPlus14);
            CommandWrapper requestPlans = new CommandListPlan(planFilter).serialize().generateIds();
            List<Plan> plans = CommandListPlanResponse.deserialize(requester.request(requestPlans)).getList();

            List<String> showFilter = List.of("ge;start;date;" + today.minusDays(1), "le;start;date;" + todayPlus14.plusDays(1));
            CommandWrapper requestShows = new CommandListVorstellung(showFilter).serialize().tx(requestPlans);
            List<Vorstellung> shows = CommandListVorstellungResponse.deserialize(requester.request(requestShows)).getList();

            for (Plan plan : plans) {
                for (int i = 0; i < 14; i++) {
                    LocalDate day = LocalDate.now().plusDays(i);
                    if (day.getDayOfWeek().getValue() != plan.getWeekday()) continue;

                    boolean exists = shows.stream().anyMatch(show -> show.getHall().getId().equals(plan.getHall().getId())
                            //&& show.getMovie().getId().equals(plan.getMovie().getId()) // nicht notwendige Überprüfung!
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
                }
            }

            CommandWrapper commit = new CommandListVorstellung().serialize().tx(requestPlans).commit();
            CommandListVorstellungResponse.deserialize(requester.request(commit));
        } finally {
            LOCK.unlock();
        }
    }

}
