package org.acme.auth.filter;

import io.quarkus.logging.Log;
import io.quarkus.oidc.client.NamedOidcClient;
import io.quarkus.oidc.client.OidcClient;
import io.quarkus.vertx.VertxContextSupport;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.mutiny.Uni;
import io.vertx.mutiny.core.Vertx;
import io.vertx.mutiny.core.http.Cookie;
import io.vertx.mutiny.core.http.HttpHeaders;
import io.vertx.mutiny.ext.web.Router;
import io.vertx.mutiny.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.Response;
import org.acme.StaticNames;
import org.acme.auth.util.AuthCookieStateHolder;
import org.acme.auth.util.AuthCookieUtil;
import org.acme.auth.util.CryptoUtil;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@ApplicationScoped
public class TokenInjectionRouterFilter {

    @Inject
    @NamedOidcClient( "myoidc" )
    OidcClient oidcClient;

    @Inject
    JWTParser jwtParser;

    @ConfigProperty( name = StaticNames.COOKIE_ENCRYPTION_KEY_PROP_NAME )
    String base64EncryptionKey;

    /***
     * We use Vertx's request filter because it precedes the @ServerRequestFilter, which enables us to
     * modify the header before passing control to the REST End-Point.
     */
    void preAuthFilter( @Observes Router router ) {
        router.route( )
                .order( -Priorities.AUTHENTICATION )    // Very important! Make sure it is `-1000`
                .blockingHandler( routingContext -> {
                    Log.debug( "Normalized path: " + routingContext.normalizedPath( ) );

                    if ( routingContext.normalizedPath( ).startsWith( "/secured" ) ) {
                        Log.debug( "Secure path detected." );

                        boolean ok = verifyTokensInCookies( routingContext );

                        if ( ok ) {
                            routingContext.next( );
                            Log.debug( "ok" );
                        } else {
                            Log.debug( "failed" );
                            routingContext.fail( Response.Status.UNAUTHORIZED.getStatusCode( ) );
                        }
                    } else {
                        routingContext.next( );
                    }
                } );
    }

    private boolean verifyTokensInCookies( RoutingContext rCtx ) {
        CryptoUtil cryptoUtil = new CryptoUtil( base64EncryptionKey );
        Cookie atCookie = rCtx.request( ).getCookie( StaticNames.COOKIE_NAME_AT );
        Cookie rtCookie = rCtx.request( ).getCookie( StaticNames.COOKIE_NAME_RT );

        if ( Objects.isNull( atCookie )
                || Objects.isNull( rtCookie ) ) {
            Log.debug( "No token cookies detected." );
            return false;
        }

        Log.debug( "Performing token verification and extracting token from cookie to HTTP Authorization header value." );

        final AuthCookieStateHolder authCookieStateHolder = new AuthCookieStateHolder( );
        authCookieStateHolder.setAccessTokenCookie( atCookie );
        authCookieStateHolder.setRefreshTokenCookie( rtCookie );

        try {
            JsonWebToken at = jwtParser.parse( cryptoUtil.decrypt( atCookie.getValue( ) ) );

            // The exp is in SECONDS (not millis).
            long exp = at.getExpirationTime( );
            long now = System.currentTimeMillis( ) / 1000L;

            LocalDateTime expLocal = LocalDateTime.ofInstant( Instant.ofEpochSecond( exp ), ZoneOffset.systemDefault( ) );
            Log.debug( "Access Token Expiration: " + DateTimeFormatter.ISO_DATE_TIME.format( expLocal ) );

            // Expired!
            if ( now >= exp ) {
                Log.debug( "Access token had expired. Performing access token refresh." );

                return VertxContextSupport.subscribeAndAwait( ( ) -> oidcClient.refreshTokens( cryptoUtil.decrypt( authCookieStateHolder.getRefreshTokenCookie( ).getValue( ) ) )
                        .flatMap( tks -> {
                            Log.debug( "Access token successfully refreshed." );

                            authCookieStateHolder.setAccessTokenCookie( AuthCookieUtil.toATCookie( cryptoUtil.encrypt( tks.getAccessToken( ) ), tks.getAccessTokenExpiresAt( ) ) );
                            authCookieStateHolder.setAccessTokenReplaced( true );

                            // Modify the HTTP headers and embed the access token as HTTP Header Authorization (Bearer)
                            rCtx.request( ).headers( ).add( HttpHeaders.AUTHORIZATION, "Bearer " + tks.getAccessToken( ) );

                            return Uni.createFrom( ).item( true );
                        } )
                        .onFailure( )
                        .recoverWithUni( t -> {
                            Log.debug( "Unable to refresh the access token" );
                            Log.error( t.getMessage( ), t );

                            authCookieStateHolder.setAccessTokenCookie( AuthCookieUtil.toDeleteATCookie( authCookieStateHolder.getAccessTokenCookie( ) ) );
                            authCookieStateHolder.setAccessTokenReplaced( true );
                            authCookieStateHolder.setRefreshTokenCookie( AuthCookieUtil.toDeleteATCookie( authCookieStateHolder.getRefreshTokenCookie( ) ) );
                            authCookieStateHolder.setRefreshTokenReplaced( true );

                            return Uni.createFrom( ).item( false );
                        } )
                        .onTermination( )
                        .invoke( ( v, t, c ) -> {
                            // Set ths authCookieStateHolder into the vertx context within this request for later use.
                            Vertx.currentContext( ).putLocal( StaticNames.COOKIE_HOLDER, authCookieStateHolder );
                        } ) );
            } else {
                // Access token is not expired, carry on...
                // Set ths authCookieStateHolder into the vertx context within this request for later use.
                Vertx.currentContext( ).putLocal( StaticNames.COOKIE_HOLDER, authCookieStateHolder );

                // Modify the HTTP headers and embed the access token as HTTP Header Authorization (Bearer)

                String decryptedAt = cryptoUtil.decrypt( authCookieStateHolder.getAccessTokenCookie( ).getValue( ) );
                Log.debug( "Bearer " + decryptedAt );

                rCtx.request( ).headers( ).add( HttpHeaders.AUTHORIZATION, "Bearer " + decryptedAt );

                return true;
            }
        } catch ( Throwable t ) {
            // Something went wrong
            Log.error( t.getMessage( ), t );

            // Just delete all the cookies
            authCookieStateHolder.setAccessTokenCookie( AuthCookieUtil.toDeleteATCookie( authCookieStateHolder.getAccessTokenCookie( ) ) );
            authCookieStateHolder.setAccessTokenReplaced( true );
            authCookieStateHolder.setRefreshTokenCookie( AuthCookieUtil.toDeleteATCookie( authCookieStateHolder.getRefreshTokenCookie( ) ) );
            authCookieStateHolder.setRefreshTokenReplaced( true );

            Vertx.currentContext( ).putLocal( StaticNames.COOKIE_HOLDER, authCookieStateHolder );

            return false;
        }
    }
}
