package com.crs.controller;

/** Result sent back to a screen: success or failure plus a message. */
public final class Response {
    public final boolean ok;
    public final String message;

    public Response(boolean ok, String message) {
        this.ok = ok;
        this.message = message;
    }
}
