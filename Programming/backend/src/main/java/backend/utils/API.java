package backend.utils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only sends HTTP requests.
 */
/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 *   - PayPalSubsystem (caller): Data coupling. Only a URL, a header map and a body string are
 *     passed; a Response record is returned. The static CLIENT is immutable and holds no shared
 *     data, so the static methods do not cause common coupling.
 * Cohesion: Functional. get() and post() build a request, and send() runs it and wraps the answer;
 *   every part serves one task: one HTTP call.
 */
/** Small HTTP helper for the payment subsystems (Lab 06, utils.API). */
public final class API {

    /** Status code and body of an answer. */
    public record Response(int status, String body) {
        public boolean ok() {
            return status >= 200 && status < 300;
        }
    }

    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    private API() {
    }

    public static Response get(String url, Map<String, String> headers) throws IOException {
        return send(builder(url, headers).GET());
    }

    public static Response post(String url, Map<String, String> headers, String body) throws IOException {
        return send(builder(url, headers).POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : body)));
    }

    private static HttpRequest.Builder builder(String url, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30));
        headers.forEach(builder::header);
        return builder;
    }

    private static Response send(HttpRequest.Builder builder) throws IOException {
        try {
            HttpResponse<String> response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return new Response(response.statusCode(), response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("The request was interrupted.", e);
        }
    }
}
