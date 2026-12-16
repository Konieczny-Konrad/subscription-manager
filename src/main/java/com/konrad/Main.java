package com.konrad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        SubscriptionDAO dao = new SubscriptionDAO();
        SubscriptionService service = new SubscriptionService();

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson(mapper, false));
            config.bundledPlugins.enableCors(cors->{cors.addRule(it->it.allowHost("http://localhost:5173"));
            });
        }).start(8080);


        app.get("/subscriptions", ctx -> {
            List<Subscription> subs = dao.getAllSubscription();
            service.updateOverdueDates(subs, dao);
            ctx.json(subs);
        });

        app.get("/subscriptions/{id}", ctx ->{
            int id = Integer.parseInt(ctx.pathParam("id"));
            Subscription sub = dao.getSubscriptionById(id);
            if(sub != null){
                ctx.json(sub);
            }else{
                ctx.status(404).result("Nie znaleziono subskrypcji");
            }
        });

        app.post("/subscriptions", ctx ->{
            try {
                Subscription newSub = ctx.bodyAsClass(Subscription.class);
                service.validate(newSub);
                dao.addSubscription(newSub);
                ctx.status(201).json(newSub);
            }catch(IllegalArgumentException e)
            {
                ctx.status(400).result(e.getMessage());
            }
        });

        app.delete("/subscriptions/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            dao.deleteSubscription(id);
            ctx.status(204);
        });

        app.put("/subscriptions/{id}", ctx ->{
            try {
                int id = Integer.parseInt(ctx.pathParam("id"));
                Subscription updateSub = ctx.bodyAsClass(Subscription.class);
                updateSub.setId(id);
                service.validate(updateSub);
                dao.updateSubscription(updateSub);
                ctx.status(200).json(updateSub);
            }catch(IllegalArgumentException e)
            {
                ctx.status(400).result(e.getMessage());
            }
        });

        app.get("/summary", ctx ->{
            List<Subscription> all = dao.getAllSubscription();
            service.updateOverdueDates(all, dao);
            ctx.json(Map.of(
                    "monthlyCost", service.calculateMonthlyTotal(all),
                    "yearlyCost", service.calculateYearlyTotal(all),
                    "upcomingPayments", service.getUpcomingPayments(all, 7)
            ));
        });


    }
}