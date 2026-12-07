package ma.wisd.darija.api;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CorsFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", "*");
        responseContext.getHeaders().putSingle("Access-Control-Allow-Headers",
                "origin, content-type, accept, authorization, username, password, x-username, x-password");
        responseContext.getHeaders().putSingle("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        responseContext.getHeaders().putSingle("Access-Control-Max-Age", "86400");
    }
}
