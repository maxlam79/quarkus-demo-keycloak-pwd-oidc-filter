package org.acme.auth.rest;

import io.quarkus.logging.Log;
import io.quarkus.security.UnauthorizedException;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.StaticNames;
import org.acme.auth.payload.LoginPayload;
import org.acme.auth.process.LoginProcess;

import java.util.HashMap;

@Path( "/auth" )
@ApplicationScoped
public class AuthResource implements StaticNames {

    @Inject
    LoginProcess loginProcess;

    @GET
    @Path( "/cookies" )
    @Produces( MediaType.APPLICATION_JSON )
    public Uni< Response > isAuthCookiePresent( @Context HttpHeaders hh ) {
        if ( hh.getCookies( ).containsKey( StaticNames.COOKIE_NAME_AT )
                || hh.getCookies( ).containsKey( StaticNames.COOKIE_NAME_RT ) ) {

            return Uni.createFrom( ).item( Response.ok( new HashMap< String, Boolean >( ) {{
                        put( "present", true );
                    }} )
                    .build( ) );
        }

        return Uni.createFrom( ).item( Response.ok( new HashMap< String, Boolean >( ) {{
                    put( "present", false );
                }} )
                .build( ) );
    }

    @POST
    @Path( "/login" )
    @Consumes( MediaType.APPLICATION_JSON )
    public Uni< Response > login( final LoginPayload payload ) {

        Log.debug( "AuthResource::login" );

        return loginProcess.process( payload )
                .flatMap( v -> {
                    return Uni.createFrom( ).item( Response.noContent( ).build( ) );
                } )
                .onFailure( UnauthorizedException.class )
                .recoverWithUni( t -> {
                    return Uni.createFrom( ).item( Response.status( Response.Status.UNAUTHORIZED ).build( ) );
                } )
                .onFailure( )
                .recoverWithUni( t -> {
                    Log.error( t.getMessage( ), t );

                    return Uni.createFrom( ).item( Response.serverError( ).build( ) );
                } );
    }
}
