package com.emrecelik07_burakh.gateway.constants;

public final class KeycloakConstants {

    private KeycloakConstants() {
        // Private constructor to prevent instantiation
    }

    public static final String TOKEN_ENDPOINT = "/protocol/openid-connect/token";
    public static final String LOGOUT_ENDPOINT = "/protocol/openid-connect/logout";

    public static String getTokenUrl(String serverUrl, String realm) {
        return String.format("%s/realms/%s%s", serverUrl, realm, TOKEN_ENDPOINT);
    }

    public static String getLogoutUrl(String serverUrl, String realm) {
        return String.format("%s/realms/%s%s", serverUrl, realm, LOGOUT_ENDPOINT);
    }

}
