package  com.project.antifraud.config;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
 @Provider
 @PreMatching
 public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter{
    private static final String ALLOWED_METHODS = "GET, POST, PUT, DELETE, OPTIONS, HEAD";
    private static final String ALLOWED_HEADERS = "origin, content-type, accept, authorization";

    @Override
    public void filter(ContainerRequestContext requestContext){
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())){
            Response.ResponseBuilder builder = Response.ok();
            addCorsHeaders(requestContext, builder);
            requestContext.abortWith(builder.build());
        }
    }

     @Override
    public void filter(ContainerRequestContext requestContext,ContainerResponseContext responseContext){
        addCorsHeaders(requestContext, responseContext);
    }

    private void addCorsHeaders(ContainerRequestContext requestContext,Response.ResponseBuilder builder){
        String origin = requestContext.getHeaderString("Origin");
        builder.header("Access-Control-Allow-Origin", origin != null ? origin : "*");
        builder.header("Vary", "Origin");
        builder.header("Access-Control-Allow-Headers", ALLOWED_HEADERS);
        builder.header("Access-Control-Allow-Credentials", "true");
        builder.header("Access-Control-Allow-Methods", ALLOWED_METHODS);
        builder.header("Access-Control-Max-Age", "86400");


    }
    private void addCorsHeaders(ContainerRequestContext requestContext,ContainerResponseContext responseContext){
        String origin = requestContext.getHeaderString("Origin");
       responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", origin != null? origin : "*");
       responseContext.getHeaders().putSingle("Vary", "Origin");
       responseContext.getHeaders().putSingle("Access-Control-Allow-Headers", ALLOWED_HEADERS);
       responseContext.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
       responseContext.getHeaders().putSingle("Access-Control-Allow-Methods", ALLOWED_METHODS);
       responseContext.getHeaders().putSingle("Access-Control-Max-Age", "86400");


    }
   
 }

