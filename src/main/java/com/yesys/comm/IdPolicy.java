package com.yesys.comm;

public final class IdPolicy {
    private IdPolicy() {}

    public static boolean isValid(String value) {
        return value != null && value.matches("[a-z0-9]+");
    }
}