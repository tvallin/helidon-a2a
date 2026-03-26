package io.helidon.extensions.a2a.examples.demo.travelmanager;

import io.helidon.service.registry.Service;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;

@Service.Singleton
final class TravelManagerService implements HttpService {

    private final TravelManagerChat chat;

    @Service.Inject
    public TravelManagerService(TravelManagerChat chat) {
        this.chat = chat;
    }

    @Override
    public void routing(HttpRules rules) {
        rules.post((request, response) -> {
            String question = request.content().as(String.class);
            String answer = chat.answer(question);
            response.send(answer);
        });
    }
}
