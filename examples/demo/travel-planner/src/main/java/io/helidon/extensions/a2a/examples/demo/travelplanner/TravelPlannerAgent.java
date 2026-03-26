package io.helidon.extensions.a2a.examples.demo.travelplanner;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.helidon.extensions.a2a.core.A2AAgent;
import io.helidon.extensions.a2a.core.A2AAgentRequest;
import io.helidon.extensions.a2a.core.A2AAgentResult;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2APart;
import io.helidon.extensions.a2a.model.A2ATextPart;

final class TravelPlannerAgent implements A2AAgent {
    private static final System.Logger LOGGER = System.getLogger(TravelPlannerAgent.class.getName());
    private static final Pattern REQUEST_PATTERN = Pattern.compile(
            "(?i).*from\\s+(?<origin>[A-Za-z ]+?)\\s+to\\s+(?<destination>[A-Za-z ]+?)\\s+for\\s+(?<nights>\\d+)\\s+nights?.*");
    private static final Map<String, FlightOption> FLIGHTS = Map.of(
            "paris", new FlightOption("Air Demo", "AD123", 280, "FLT-PAR-001"),
            "rome", new FlightOption("Sky Bridge", "SB456", 240, "FLT-ROM-001"));
    private static final Map<String, HotelOption> HOTELS = Map.of(
            "paris", new HotelOption("Hotel Central", 180, "HOT-PAR-001"),
            "rome", new HotelOption("Hotel Forum", 150, "HOT-ROM-001"));

    @Override
    public A2AAgentResult respond(A2AAgentRequest request) {
        String requestText = firstText(request.message().parts());

        LOGGER.log(System.Logger.Level.INFO,
                   "Received a new task with id: {0}, request=\"{2}\"",
                   request.taskId(),
                   request.contextId(),
                   requestText);

        ReservationRequest reservationRequest = parse(requestText);
        FlightOption flight = selectFlight(reservationRequest.destination());
        HotelOption hotel = selectHotel(reservationRequest.destination());
        Reservation reservation = createReservation(request.taskId(), reservationRequest, flight, hotel);
        String payload = reservation.toJson();

        A2AMessage reply = A2AMessage.create("reply-" + UUID.randomUUID(),
                                             A2AMessageRole.AGENT,
                                             List.of(A2ATextPart.create(payload)),
                                             request.taskId(),
                                             request.contextId());
        A2AArtifact artifact = A2AArtifact.create("artifact-" + request.taskId(),
                                                  "reservation.json",
                                                  "application/json",
                                                  List.of(A2ATextPart.create(payload)));
        LOGGER.log(System.Logger.Level.INFO,
                   "Completed task id:{0} with destination: {1} and totalPrice:{2} EUR",
                   request.taskId(),
                   reservationRequest.destination(),
                   reservation.totalPrice());

        return new A2AAgentResult(reply, List.of(artifact));
    }

    private static Reservation createReservation(String tripId,
                                                 ReservationRequest request,
                                                 FlightOption flight,
                                                 HotelOption hotel) {
        int totalPrice = flight.priceEur() + hotel.nightlyRateEur() * request.nights();
        return new Reservation(tripId,
                               request.origin(),
                               request.destination(),
                               request.nights(),
                               flight,
                               hotel,
                               totalPrice,
                               "EUR",
                               "confirmed");
    }

    private static ReservationRequest parse(String text) {
        Matcher matcher = REQUEST_PATTERN.matcher(text);
        if (matcher.matches()) {
            return new ReservationRequest(normalizeCity(matcher.group("origin")),
                                          normalizeCity(matcher.group("destination")),
                                          Integer.parseInt(matcher.group("nights")));
        }
        return new ReservationRequest("Prague", "Paris", 3);
    }

    private static FlightOption selectFlight(String destination) {
        return FLIGHTS.getOrDefault(destination.toLowerCase(Locale.ROOT), FLIGHTS.get("paris"));
    }

    private static HotelOption selectHotel(String destination) {
        return HOTELS.getOrDefault(destination.toLowerCase(Locale.ROOT), HOTELS.get("paris"));
    }

    private static String firstText(List<A2APart> parts) {
        for (A2APart part : parts) {
            if (part instanceof A2ATextPart textPart) {
                return textPart.text();
            }
        }
        return "";
    }

    private static String normalizeCity(String value) {
        String trimmed = value.trim().replaceAll("\\s+", " ");
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        return trimmed.substring(0, 1).toUpperCase(Locale.ROOT)
                + trimmed.substring(1).toLowerCase(Locale.ROOT);
    }

    private record ReservationRequest(String origin, String destination, int nights) {
    }

    private record FlightOption(String carrier, String number, int priceEur, String bookingReference) {
    }

    private record HotelOption(String name, int nightlyRateEur, String bookingReference) {
    }

    private record Reservation(String tripId,
                               String origin,
                               String destination,
                               int nights,
                               FlightOption flight,
                               HotelOption hotel,
                               int totalPrice,
                               String currency,
                               String status) {
        private String toJson() {
            return """
                    {
                      "tripId": "%s",
                      "origin": "%s",
                      "destination": "%s",
                      "flight": {
                        "carrier": "%s",
                        "number": "%s",
                        "price": %d,
                        "bookingReference": "%s"
                      },
                      "hotel": {
                        "name": "%s",
                        "nights": %d,
                        "nightlyRate": %d,
                        "bookingReference": "%s"
                      },
                      "totalPrice": %d,
                      "currency": "%s",
                      "status": "%s"
                    }
                    """.formatted(escape(tripId),
                                  escape(origin),
                                  escape(destination),
                                  escape(flight.carrier()),
                                  escape(flight.number()),
                                  flight.priceEur(),
                                  escape(flight.bookingReference()),
                                  escape(hotel.name()),
                                  nights,
                                  hotel.nightlyRateEur(),
                                  escape(hotel.bookingReference()),
                                  totalPrice,
                                  escape(currency),
                                  escape(status));
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
