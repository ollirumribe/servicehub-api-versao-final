package com.servicehub.servicehub_api.exception;

import java.net.URI;

/** Valores do campo "type" dos erros (ProblemDetail, RFC 9457). */
public final class ProblemTypes {

    public static final URI NOT_FOUND = URI.create("urn:servicehub:problem:not-found");
    public static final URI VALIDATION = URI.create("urn:servicehub:problem:validation-error");
    public static final URI MALFORMED = URI.create("urn:servicehub:problem:malformed-request");
    public static final URI BUSINESS_RULE = URI.create("urn:servicehub:problem:business-rule");
    public static final URI INVALID_TRANSITION = URI.create("urn:servicehub:problem:invalid-transition");
    public static final URI UNAUTHORIZED = URI.create("urn:servicehub:problem:unauthorized");
    public static final URI FORBIDDEN = URI.create("urn:servicehub:problem:forbidden");
    public static final URI INTERNAL = URI.create("urn:servicehub:problem:internal-error");

    private ProblemTypes() {
    }
}
