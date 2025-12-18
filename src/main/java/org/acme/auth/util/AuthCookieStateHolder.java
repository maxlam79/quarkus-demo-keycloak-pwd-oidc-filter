package org.acme.auth.util;

import io.vertx.mutiny.core.http.Cookie;

/***
 * Always remember that access and refresh token value should be encrypted
 */
public class AuthCookieStateHolder {

    private Cookie accessTokenCookie;
    private Cookie refreshTokenCookie;
    private boolean accessTokenReplaced;
    private boolean refreshTokenReplaced;

    public Cookie getAccessTokenCookie( ) {
        return accessTokenCookie;
    }

    public void setAccessTokenCookie( Cookie accessTokenCookie ) {
        this.accessTokenCookie = accessTokenCookie;
    }

    public Cookie getRefreshTokenCookie( ) {
        return refreshTokenCookie;
    }

    public void setRefreshTokenCookie( Cookie refreshTokenCookie ) {
        this.refreshTokenCookie = refreshTokenCookie;
    }

    public boolean isAccessTokenReplaced( ) {
        return accessTokenReplaced;
    }

    public void setAccessTokenReplaced( boolean accessTokenReplaced ) {
        this.accessTokenReplaced = accessTokenReplaced;
    }

    public boolean isRefreshTokenReplaced( ) {
        return refreshTokenReplaced;
    }

    public void setRefreshTokenReplaced( boolean refreshTokenReplaced ) {
        this.refreshTokenReplaced = refreshTokenReplaced;
    }

}
