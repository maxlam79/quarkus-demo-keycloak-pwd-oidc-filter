package org.acme.auth.process;

import io.quarkus.logging.Log;
import io.quarkus.oidc.client.NamedOidcClient;
import io.quarkus.oidc.client.OidcClient;
import io.smallrye.mutiny.Uni;
import io.vertx.mutiny.core.MultiMap;
import io.vertx.mutiny.core.Vertx;
import io.vertx.mutiny.ext.web.client.WebClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.StaticNames;
import org.acme.auth.util.AuthCookieStateHolder;
import org.acme.auth.util.AuthCookieUtil;
import org.acme.auth.util.CryptoUtil;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Objects;

@ApplicationScoped
public class LogoutProcess {

    @Inject
    @NamedOidcClient( "myoidc" )
    OidcClient oidcClient;

    @ConfigProperty( name = "quarkus.oidc.auth-server-url" )
    String authServerUrl;

    @ConfigProperty( name = "quarkus.oidc.client-id" )
    String oidcClientId;

    @ConfigProperty( name = "quarkus.oidc.credentials.client-secret.value" )
    String oidcClientSecret;

    @Inject
    Vertx vertx;

    @ConfigProperty( name = StaticNames.COOKIE_ENCRYPTION_KEY_PROP_NAME )
    String base64EncryptionKey;

    public Uni< Void > process( ) {
        Log.debug( "LogoutProcess::process" );

        AuthCookieStateHolder authCookieStateHolder = Vertx.currentContext( ).getLocal( "authCookieHolder" );

        if ( !Objects.isNull( authCookieStateHolder ) ) {
            return oidcClient.revokeAccessToken( authCookieStateHolder.getAccessTokenCookie( ).getValue( ) )
                    .flatMap( ok -> {
                        CryptoUtil cryptoUtil = new CryptoUtil( base64EncryptionKey );
                        String logoutUrl = authServerUrl + "/protocol/openid-connect/logout";

                        MultiMap form = MultiMap.caseInsensitiveMultiMap( );
                        form.add( "client_id", oidcClientId );
                        form.add( "client_secret", oidcClientSecret );
                        form.add( "refresh_token", cryptoUtil.decrypt( authCookieStateHolder.getRefreshTokenCookie( ).getValue( ) ) );

                        WebClient webClient = WebClient.create( vertx );

                        return webClient.postAbs( logoutUrl )
                                .sendForm( form )
                                .map( r -> {

                                    authCookieStateHolder.setAccessTokenCookie( AuthCookieUtil.toDeleteATCookie( authCookieStateHolder.getAccessTokenCookie( ) ) );
                                    authCookieStateHolder.setAccessTokenReplaced( true );

                                    authCookieStateHolder.setRefreshTokenCookie( AuthCookieUtil.toDeleteRTCookie( authCookieStateHolder.getRefreshTokenCookie( ) ) );
                                    authCookieStateHolder.setRefreshTokenReplaced( true );

                                    Vertx.currentContext( ).putLocal( StaticNames.COOKIE_HOLDER, authCookieStateHolder );

                                    return null;
                                } );
                    } );
        }

        return Uni.createFrom( ).voidItem( );
    }
}
