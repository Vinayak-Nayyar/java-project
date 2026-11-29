package com.nexus.placement.extjobs;

import java.util.regex.Pattern;

final class TextUtil {
    private static final Pattern SCRIPT_STYLE = Pattern.compile("(?is)<(script|style)[^>]*>.*?</\\1>");
    private static final Pattern BREAKS = Pattern.compile("(?i)<\\s*(br|/p|/li|/div|/h[1-6])\\s*/?>");
    private static final Pattern TAGS = Pattern.compile("<[^>]+>");

    private TextUtil() {}

    /** Turns provider HTML into plain text so nothing executable ever reaches the browser. */
    static String htmlToText(String html, int maxLen) {
        if (html == null) return null;
        String t = SCRIPT_STYLE.matcher(html).replaceAll(" ");
        t = BREAKS.matcher(t).replaceAll("\n");
        t = TAGS.matcher(t).replaceAll(" ");
        t = t.replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'").replace("&rsquo;", "'").replace("&ndash;", "-");
        t = t.replaceAll("[ \\t\\x0B\\f\\r]+", " ").replaceAll(" ?\\n ?", "\n").replaceAll("\\n{3,}", "\n\n").trim();
        return t.length() > maxLen ? t.substring(0, maxLen) : t;
    }

    static String clip(String s, int max) {
        if (s == null) return null;
        String t = s.trim();
        return t.length() > max ? t.substring(0, max) : t;
    }

    static boolean isHttpUrl(String u) {
        return u != null && (u.startsWith("https://") || u.startsWith("http://")) && u.length() <= 1000;
    }
}
