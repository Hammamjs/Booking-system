package com.app.booking.core.infrastructure.web;

public class ApiRoutes {

    public static final String API_PREFIX = "/api";
    public static final String API_VERSION = "/v1";
    public static final String BASE_PATH = API_PREFIX + API_VERSION;

    public static final String USERS = BASE_PATH + "/users";
    public static final String AUTHENTICATION = BASE_PATH + "/authentication";


    private ApiRoutes() {
        throw new UnsupportedOperationException("Utility class");
    }
}
