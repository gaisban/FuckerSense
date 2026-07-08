package com.fucker.fuckersense.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FuckerLogger {
    private static final Logger LOGGER = LoggerFactory.getLogger("FuckerSense");

    public static void info(String message) {
        LOGGER.info("[FuckerSense] " + message);
    }

    public static void warn(String message) {
        LOGGER.warn("[FuckerSense] " + message);
    }

    public static void error(String message) {
        LOGGER.error("[FuckerSense] " + message);
    }

    public static void debug(String message) {
        LOGGER.debug("[FuckerSense] " + message);
    }
}
