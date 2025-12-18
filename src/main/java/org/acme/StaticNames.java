package org.acme;

public interface StaticNames {

    String COOKIE_DOMAIN = ".example.com";
    String COOKIE_PATH = "/";
    boolean COOKIE_HTTP_ONLY = true;
    String COOKIE_NAME_RT = "__rt";
    String COOKIE_NAME_AT = "__at";

    String COOKIE_HOLDER = "authCookieHolder";

    String COOKIE_ENCRYPTION_KEY_PROP_NAME = "myapp.cookie.encryption.aes-gcm.key";
}
