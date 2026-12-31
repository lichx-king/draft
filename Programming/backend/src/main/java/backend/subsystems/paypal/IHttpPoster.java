package backend.subsystems.paypal;

import java.io.IOException;
import java.util.Map;

import backend.utils.API;

/*
 * SOLID (DIP Port for UC10):
 *   - ISP & DIP: Conforms. Functional HTTP POST port decoupling PayPalSubsystem from the static
 *     API.post() utility so unit tests can stub PayPal responses without live network access.
 */
/** Narrow HTTP POST port used by PayPalSubsystem (defaults to API::post in production). */
@FunctionalInterface
public interface IHttpPoster {

    API.Response post(String url, Map<String, String> headers, String body) throws IOException;
}
