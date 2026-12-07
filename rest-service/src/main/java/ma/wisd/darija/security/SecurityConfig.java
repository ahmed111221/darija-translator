package ma.wisd.darija.security;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * HTTP Basic is enforced by {@link BasicAuthenticationFilter} using the
 * Jakarta Security {@link jakarta.security.enterprise.identitystore.IdentityStore}.
 * WildFly Elytron JASPI is not used, because integrated JASPI rejects
 * application identities (ELY01177).
 */
@ApplicationScoped
public class SecurityConfig {
}
