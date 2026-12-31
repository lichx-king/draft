package backend.daos;

import java.util.Optional;

import backend.entities.user.ProductManager;

/*
 * Design Decision (Narrow Repository Interface for DIP instead of a heavy GoF Pattern):
 *   - Rationale: AuthController only needs to look up a ProductManager by email. Introducing a narrow
 *     interface decouples authentication from JDBC without unnecessary factory or strategy layers.
 */
/*
 * SOLID:
 *   - ISP & DIP: Conforms. Exposes only manager lookup by email to the authentication layer.
 */
/*
 * Coupling:
 *   - ProductManager: Stamp coupling. Returns the manager record if found.
 * Cohesion: Functional. Single lookup contract for Product Manager authentication.
 */
/** Narrow lookup port for finding a Product Manager account by email. */
public interface IManagerLookup {

    Optional<ProductManager> findManagerByEmail(String email);
}
