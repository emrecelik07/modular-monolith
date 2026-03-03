package com.emrecelik07_burakh.gateway.util;

import jakarta.servlet.http.Cookie;

public class CookieUtil {
    public static Cookie getRefreshedCookie(String token) {
        Cookie refreshCookie = new Cookie("REFRESH_TOKEN", token);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(false); // TODO: Set to true in production with HTTPS
        refreshCookie.setPath("/api/auth");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
        return refreshCookie;
    }

    public static Cookie getExpiredCookie() {
        Cookie expiredCookie = new Cookie("REFRESH_TOKEN", null);
        expiredCookie.setMaxAge(0);
        expiredCookie.setPath("/api/auth");
        return expiredCookie;
    }
}
