package com.nutridish.util;

/**
 * ANSI Color Constants for CLI formatting.
 */
public class ColorUtils {
    public static final String RESET   = "\u001B[0m";
    public static final String BOLD    = "\u001B[1m";
    public static final String DIM     = "\u001B[2m";
    public static final String GREEN   = "\u001B[31m"; // Red for theme
    public static final String LGREEN  = "\u001B[31;1m"; // Bright Red
    public static final String ORANGE  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String YELLOW  = "\u001B[93m";
    public static final String PURPLE  = "\u001B[35m";
    public static final String RED     = "\u001B[31m";
    public static final String MUTED   = "\u001B[90m";
    public static final String FAINT   = "\u001B[2m";
    public static final String WHITE   = "\u001B[37m";
    public static final String BG_CARD = "\u001B[48;5;232m";
    public static final String BG_DARK = "\u001B[48;5;0m";

    public static String g(String s)   { return GREEN + s + RESET; }
    public static String o(String s)   { return ORANGE + s + RESET; }
    public static String b(String s)   { return BLUE + s + RESET; }
    public static String y(String s)   { return YELLOW + s + RESET; }
    public static String p(String s)   { return PURPLE + s + RESET; }
    public static String r(String s)   { return RED + s + RESET; }
    public static String m(String s)   { return MUTED + s + RESET; }
    public static String f(String s)   { return FAINT + s + RESET; }
    public static String w(String s)   { return WHITE + s + RESET; }
    public static String bold(String s){ return BOLD + s + RESET; }
}
