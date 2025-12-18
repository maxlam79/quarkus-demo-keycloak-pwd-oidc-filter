package org.acme.auth.payload;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class LoginPayload {
    public String username;
    public String password;
}
