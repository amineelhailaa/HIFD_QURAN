package com.quranhifd.backend.identity.domain.exception;

public class SignupRoleAlreadySelectedException extends RuntimeException {
    public SignupRoleAlreadySelectedException() {
        super("Signup role has already been selected for this account");
    }
}
