package org.acme.auth.process;

import io.quarkus.logging.Log;
import io.quarkus.oidc.client.NamedOidcClient;
import io.quarkus.oidc.client.OidcClient;
import io.quarkus.oidc.client.OidcClientException;
import io.quarkus.oidc.client.runtime.TokensHelper;
import io.quarkus.security.UnauthorizedException;
import io.smallrye.mutiny.Uni;
import io.vertx.mutiny.core.Vertx;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.StaticNames;
import org.acme.auth.payload.LoginPayload;
import org.acme.auth.util.AuthCookieStateHolder;
import org.acme.auth.util.AuthCookieUtil;
import org.acme.auth.util.CryptoUtil;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@ApplicationScoped
public class LoginProcess {

    @Inject
    @NamedOidcClient( "myoidc" )
    OidcClient oidcClient;

    @ConfigProperty( name = StaticNames.COOKIE_ENCRYPTION_KEY_PROP_NAME )
    String base64EncryptionKey;

    public Uni< Void > process( final LoginPayload payload ) throws UnauthorizedException {

        Log.debug( "LoginProcess::process" );

        return performAuthentication( payload )
                .map( ok -> {

                    if ( !ok ) {
                        throw new UnauthorizedException( );
                    }

                    return null;
                } );
    }

    private Uni< Boolean > performAuthentication( final LoginPayload payload ) {
        CryptoUtil cryptoUtil = new CryptoUtil( base64EncryptionKey );
        TokensHelper tkHelper = new TokensHelper( );

        return tkHelper.getTokens( oidcClient, Map.of( "username", payload.username, "password", payload.password ), false )
                .map( t -> {
                    Log.debug( "Access Token: " + t.getAccessToken( ) );
                    Log.debug( "Refresh Token: " + t.getRefreshToken( ) );

                    Instant issuedAt = Instant.now( );
                    long refreshExpiresInSeconds = t.getRefreshTokenTimeSkew( );
                    Instant refreshExpirationInstant = issuedAt.plusSeconds( refreshExpiresInSeconds );
                    LocalDateTime refreshExpLocal = LocalDateTime.ofInstant( refreshExpirationInstant, ZoneOffset.systemDefault( ) );

                    Log.debug( "Refresh Token Expiration: " + DateTimeFormatter.ISO_DATE_TIME.format( refreshExpLocal ) );

                    // Have the access token's cookie expire at the refresh token's expiration (not the access token's expiration).
                    // So that the cookie last as long as the refresh token cookie.
                    AuthCookieStateHolder authCookieStateHolder = new AuthCookieStateHolder( );
                    authCookieStateHolder.setAccessTokenCookie( AuthCookieUtil.toATCookie( cryptoUtil.encrypt( t.getAccessToken( ) ), refreshExpirationInstant.getEpochSecond( ) ) );
                    authCookieStateHolder.setAccessTokenReplaced( true );

                    authCookieStateHolder.setRefreshTokenCookie( AuthCookieUtil.toRTCookie( cryptoUtil.encrypt( t.getRefreshToken( ) ), refreshExpirationInstant.getEpochSecond( ) ) );
                    authCookieStateHolder.setRefreshTokenReplaced( true );

                    Vertx.currentContext( ).putLocal( StaticNames.COOKIE_HOLDER, authCookieStateHolder );

                    return true;
                } )
                .onFailure( OidcClientException.class )
                .recoverWithItem( ex -> {
                    Log.error( ex.getMessage( ), ex );

                    return false;
                } );
    }


}
