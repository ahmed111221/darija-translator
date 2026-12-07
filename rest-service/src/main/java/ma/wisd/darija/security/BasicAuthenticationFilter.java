package ma.wisd.darija.security;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Base64;
import java.util.Set;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class BasicAuthenticationFilter implements ContainerRequestFilter {

    private static final String REALM = "DarijaTranslator";

    @Inject
    InMemoryIdentityStore identityStore;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            return;
        }

        String username = firstHeader(requestContext, "Username", "X-Username");
        String password = firstHeader(requestContext, "Password", "X-Password");

        if (username == null || password == null) {
            String header = requestContext.getHeaderString("Authorization");
            if (header == null || !header.regionMatches(true, 0, "Basic ", 0, 6)) {
                abortUnauthorized(requestContext, "Authentication required");
                return;
            }
            String credentials = header.substring(6).trim();
            String decoded = decodeBasic(credentials);
            int colon = decoded.indexOf(':');
            if (colon < 0) {
                abortUnauthorized(requestContext, "Invalid basic credentials");
                return;
            }
            username = decoded.substring(0, colon);
            password = decoded.substring(colon + 1);
        }

        CredentialValidationResult result = identityStore.validate(new UsernamePasswordCredential(username, password));
        if (result.getStatus() != CredentialValidationResult.Status.VALID) {
            abortUnauthorized(requestContext, "Invalid username or password");
            return;
        }

        Set<String> roles = result.getCallerGroups();
        String caller = result.getCallerPrincipal().getName();
        requestContext.setSecurityContext(new BasicSecurityContext(caller, roles, requestContext.getSecurityContext()));
    }

    private static String firstHeader(ContainerRequestContext requestContext, String... names) {
        for (String name : names) {
            String value = requestContext.getHeaderString(name);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private static String decodeBasic(String credentials) {
        if (credentials.contains(":")) {
            return credentials;
        }
        try {
            return new String(Base64.getDecoder().decode(credentials), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return credentials;
        }
    }

    private static void abortUnauthorized(ContainerRequestContext requestContext, String message) {
        requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .header("WWW-Authenticate", "Basic realm=\"" + REALM + "\"")
                .entity("{\"error\":\"" + message + "\"}")
                .type("application/json")
                .build());
    }

    private static final class BasicSecurityContext implements SecurityContext {
        private final String username;
        private final Set<String> roles;
        private final boolean secure;

        private BasicSecurityContext(String username, Set<String> roles, SecurityContext previous) {
            this.username = username;
            this.roles = roles;
            this.secure = previous != null && previous.isSecure();
        }

        @Override
        public Principal getUserPrincipal() {
            return () -> username;
        }

        @Override
        public boolean isUserInRole(String role) {
            return roles.contains(role);
        }

        @Override
        public boolean isSecure() {
            return secure;
        }

        @Override
        public String getAuthenticationScheme() {
            return SecurityContext.BASIC_AUTH;
        }
    }
}
