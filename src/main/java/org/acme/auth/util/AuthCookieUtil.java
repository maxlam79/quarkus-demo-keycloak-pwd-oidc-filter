package org.acme.auth.util;

import io.vertx.core.http.CookieSameSite;
import io.vertx.mutiny.core.http.Cookie;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.StaticNames;

@ApplicationScoped
public class AuthCookieUtil {

    public static Cookie toATCookie( String accessToken, long maxAge ) {
        return Cookie.cookie( StaticNames.COOKIE_NAME_AT, accessToken )
                .setDomain( StaticNames.COOKIE_DOMAIN )
                .setPath( StaticNames.COOKIE_PATH )
                .setMaxAge( maxAge )
                .setHttpOnly( StaticNames.COOKIE_HTTP_ONLY )
                .setSameSite( CookieSameSite.LAX );
    }

    public static Cookie toATCookie( Cookie atCookie ) {
        return atCookie.setDomain( StaticNames.COOKIE_DOMAIN )
                .setPath( StaticNames.COOKIE_PATH )
                .setHttpOnly( StaticNames.COOKIE_HTTP_ONLY )
                .setSameSite( CookieSameSite.LAX );
    }

    public static Cookie toDeleteATCookie( Cookie atCookie ) {
        return atCookie
                .setDomain( StaticNames.COOKIE_DOMAIN )
                .setPath( StaticNames.COOKIE_PATH )
                .setMaxAge( 0 )
                .setHttpOnly( StaticNames.COOKIE_HTTP_ONLY )
                .setSameSite( CookieSameSite.LAX );
    }

    public static Cookie toRTCookie( String refreshToken, long maxAge ) {
        return Cookie.cookie( StaticNames.COOKIE_NAME_RT, refreshToken )
                .setDomain( StaticNames.COOKIE_DOMAIN )
                .setMaxAge( maxAge )
                .setPath( StaticNames.COOKIE_PATH )
                .setHttpOnly( StaticNames.COOKIE_HTTP_ONLY )
                .setSameSite( CookieSameSite.STRICT );
    }

    public Cookie toRTCookie( Cookie rtCookie ) {
        return rtCookie
                .setDomain( StaticNames.COOKIE_DOMAIN )
                .setPath( StaticNames.COOKIE_PATH )
                .setHttpOnly( StaticNames.COOKIE_HTTP_ONLY )
                .setSameSite( CookieSameSite.STRICT );
    }

    public static Cookie toDeleteRTCookie( Cookie rtCookie ) {
        return rtCookie
                .setDomain( StaticNames.COOKIE_DOMAIN )
                .setPath( StaticNames.COOKIE_PATH )
                .setMaxAge( 0 )
                .setHttpOnly( StaticNames.COOKIE_HTTP_ONLY )
                .setSameSite( CookieSameSite.STRICT );
    }

}
