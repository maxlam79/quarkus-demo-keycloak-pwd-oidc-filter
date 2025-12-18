# Quarkus Demo - Keycloak Self-Made OAuth2 Service Type Token Filter

> !!! Please do the following before running the demo!

There are situations where the Keycloak client allow `password` grant which yields the access and refresh tokens without
going through the full auth-code flow.

This demo shows how to get the tokens, and how to have them embed as cookie (with values encrypted) instead of passing
them raw to the client, and also how to pre-filter the authenticated request and have the token in the cookie convert to
the HTTP header before getting the request to the secured REST End-Point.

## Setup

Instead of having the realm json exported for Dev Service, it is crucial to understand the steps in setting up Keycloak
to make this demo possible.

### Step 1
**Please tie the `example.com` domain to the local 127.0.0.1 (edit the `/etc/hosts` file)**

### Step 2 - Keycloak
Please have a DB for the Keycloak. Have Keycloak run on port `9080`.

1. Create a realm - `quarkus-dev`
2. Switch to realm `quarkus-dev`
3. Create a client - `qpwd-dev`
   1. For development purposes - Valid redirect URIs: `*`
   2. Web origins - `example.com:8080`
   3. Client Authentication - `On`
   4. Authentication Flow - `Standard Flow` & `Direct Access Grants`
4. Take note of the `client secret`
5. Since Keycloak uses RSA (default) for the access token, we need to extract the client's public key:
   1. Realm settings -> Keys
   2. Under Algorithm RS256, click on `Public Key`
   3. Extract the public key, Just ask any AI to convert that to PEM format.
   4. Save the public key .pem file as `src/main/resources/dev-keycloak.public.pem`.
6. Create a user say `alice` and password `pwd1234`.
7. To demonstrate the refreshing of access token, have the access token and refresh token adjusted to a shorter time period.
   1. Realm Settings -> Tokens -> Access Token Life Span -> 1 min (make it 1 min for access token)
   2. Realm Settings -> SSO Session Settings -> All SSO Session timeout -> 2 mins.

### Step 3 - application.properties
A few changes in the `application.properties` to reflect the development setup:
1. Change the `quarkus.oidc.auth-server-url` to your Keycloak's url.
2. Change the `quarkus.oidc.credentials.client-secret.value` with the `qpwd-dev` client's secret value.
3. Verify the public key .pen file's resource path in `mp.jwt.verify.publickey.location`
4. You may also change the encryption key used for encrypting the cookie value in `myapp.cookie.encryption.aes-gcm.key`.

### Step 3 - Run it
```Bash
quarkus dev
```
or 
```Bash
./mwnv clean quarkus:dev
```

On the browser, goto `example.com:8080`.