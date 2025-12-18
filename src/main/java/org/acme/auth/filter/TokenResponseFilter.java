package org.acme.auth.filter;

import io.quarkus.logging.Log;
import io.vertx.mutiny.core.Vertx;
import io.vertx.mutiny.core.http.Cookie;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.acme.StaticNames;
import org.acme.auth.util.AuthCookieStateHolder;
import org.acme.auth.util.AuthCookieUtil;
import org.jboss.resteasy.reactive.server.ServerResponseFilter;

import java.util.Objects;

@Provider
@ApplicationScoped
public class TokenResponseFilter {

    @ServerResponseFilter
    public void filter( ContainerResponseContext resp ) {
        Log.debug( "Filtering response from REST end-point" );

        if ( resp.getStatus( ) == Response.Status.UNAUTHORIZED.getStatusCode( ) ) {
            Log.debug( "Response Status: Unauthorized" );

            AuthCookieStateHolder authCookieStateHolder = Vertx.currentContext( ).getLocal( StaticNames.COOKIE_HOLDER );

            if ( !Objects.isNull( authCookieStateHolder ) ) {
                resp.getHeaders( ).add( HttpHeaders.SET_COOKIE, AuthCookieUtil.toDeleteATCookie( authCookieStateHolder.getAccessTokenCookie( ) ).encode( ) );
                resp.getHeaders( ).add( HttpHeaders.SET_COOKIE, AuthCookieUtil.toDeleteRTCookie( authCookieStateHolder.getRefreshTokenCookie( ) ).encode( ) );
            }
        } else {
            AuthCookieStateHolder authCookieStateHolder = Vertx.currentContext( ).getLocal( StaticNames.COOKIE_HOLDER );

            if ( !Objects.isNull( authCookieStateHolder ) ) {

                // Access Token
                if ( authCookieStateHolder.isAccessTokenReplaced( ) ) {
                    // Delete the previous access token cookie if any
                    if ( resp.getCookies( ).containsKey( StaticNames.COOKIE_NAME_AT ) ) {
                        jakarta.ws.rs.core.Cookie prevAtCookie = resp.getCookies( ).get( StaticNames.COOKIE_NAME_AT );
                        resp.getHeaders( ).add( HttpHeaders.SET_COOKIE, AuthCookieUtil.toDeleteATCookie( Cookie.cookie( prevAtCookie.getName( ), prevAtCookie.getValue( ) ) ).encode( ) );
                    }

                    // Set the new access token in the cookie
                    Log.debug( "Auth Access Cookie value: " + authCookieStateHolder.getAccessTokenCookie( ).getValue( ) );
                    String atCookieStr = authCookieStateHolder.getAccessTokenCookie( ).encode( );
                    resp.getHeaders( ).add( HttpHeaders.SET_COOKIE, atCookieStr );
                }

                if ( authCookieStateHolder.isRefreshTokenReplaced( ) ) {
                    // Delete the previous refresh token cookie if any
                    if ( resp.getCookies( ).containsKey( StaticNames.COOKIE_NAME_RT ) ) {
                        jakarta.ws.rs.core.Cookie prevRtCookie = resp.getCookies( ).get( StaticNames.COOKIE_NAME_AT );
                        resp.getHeaders( ).add( HttpHeaders.SET_COOKIE, AuthCookieUtil.toDeleteRTCookie( Cookie.cookie( prevRtCookie.getName( ), prevRtCookie.getValue( ) ) ).encode( ) );
                    }

                    // Set the new refresh token in the cookie
                    Log.debug( "Auth Refresh Cookie Holder value: " + authCookieStateHolder.getRefreshTokenCookie( ).getValue( ) );
                    String rtCookieStr = authCookieStateHolder.getRefreshTokenCookie( ).encode( );
                    resp.getHeaders( ).add( HttpHeaders.SET_COOKIE, rtCookieStr );
                }
            }
        }

        Vertx.currentContext( ).removeLocal( StaticNames.COOKIE_HOLDER );
    }
}
