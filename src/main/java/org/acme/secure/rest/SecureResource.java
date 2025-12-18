package org.acme.secure.rest;

import io.quarkus.logging.Log;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.auth.process.LogoutProcess;

import java.time.LocalDateTime;
import java.util.HashMap;

@Authenticated
@Path( "/secured" )
public class SecureResource {

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    LogoutProcess logoutProcess;

    @POST
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    public Uni< Response > processPOSTReq( final POSTPayload payload ) {

        Log.debug( "SecureResource::processPOSTReq" );

        return Uni.createFrom( ).item( payload )
                .map( p -> Response
                        .ok( new HashMap<>( ) {{
                            put( "user", securityIdentity.getPrincipal( ).getName( ) );
                            put( "msg", "Processed POST Req with data: " + p.data );
                            put( "timestamp", LocalDateTime.now( ) );
                        }} )
                        .build( ) );
    }

    @PUT
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    public Uni< Response > processPUTReq( final PUTPayload payload ) {
        Log.debug( "SecureResource::processPUTReq" );

        return Uni.createFrom( ).item( payload )
                .map( p -> Response
                        .ok( new HashMap<>( ) {{
                            put( "user", securityIdentity.getPrincipal( ).getName( ) );
                            put( "msg", "Processed PUT Req with data: " + p.data );
                            put( "timestamp", LocalDateTime.now( ) );
                        }} )
                        .build( ) );
    }

    @GET
    @Produces( MediaType.APPLICATION_JSON )
    public Uni< Response > processGETReq( ) {
        Log.debug( "SecureResource::processGETReq" );

        return Uni.createFrom( ).item( securityIdentity )
                .map( si -> Response
                        .ok( new HashMap<>( ) {{
                            put( "user", si.getPrincipal( ).getName( ) );
                            put( "msg", "Processed GET Req" );
                            put( "timestamp", LocalDateTime.now( ) );
                        }} )
                        .build( ) );
    }

    @DELETE
    @Produces( MediaType.APPLICATION_JSON )
    public Uni< Response > processDELETEReq( ) {
        Log.debug( "SecureResource::processDELETEReq" );

        return Uni.createFrom( ).item( securityIdentity )
                .map( si -> Response
                        .ok( new HashMap<>( ) {{
                            put( "user", si.getPrincipal( ).getName( ) );
                            put( "msg", "Processed DELETE Req" );
                            put( "timestamp", LocalDateTime.now( ) );
                        }} )
                        .build( ) );
    }

    @POST
    @Path( "/logout" )
    public Uni< Response > logout( ) {
        Log.debug( "AuthResource::logout" );

        return logoutProcess.process( )
                .map( v -> Response.noContent( ).build( ) );
    }

    static class POSTPayload {
        public String data;
    }

    static class PUTPayload {
        public String data;
    }
}
