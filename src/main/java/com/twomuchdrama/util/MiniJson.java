package com.twomuchdrama.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MiniJson {
    private final String s;
    private int i;

    private MiniJson(String s) {
        this.s = s;
    }

    public static Object parse(String json) {
        MiniJson p = new MiniJson(json);
        p.skipWs();
        Object v = p.value();
        p.skipWs();
        if (p.i != p.s.length()) throw p.error("Unexpected trailing characters");
        return v;
    }

    private Object value() {
        skipWs();
        if (i >= s.length()) throw error("Unexpected end of input");
        char c = s.charAt(i);
        switch (c) {
            case '{': return object();
            case '[': return array();
            case '"': return string();
            case 't': expect("true"); return Boolean.TRUE;
            case 'f': expect("false"); return Boolean.FALSE;
            case 'n': expect("null"); return null;
            default: return number();
        }
    }

    private Map<String, Object> object() {
        Map<String, Object> map = new LinkedHashMap<>();
        i++;
        skipWs();
        if (peek('}')) { i++; return map; }
        while (true) {
            skipWs();
            String key = string();
            skipWs();
            if (!peek(':')) throw error("Expected ':'");
            i++;
            map.put(key, value());
            skipWs();
            if (peek(',')) { i++; continue; }
            if (peek('}')) { i++; return map; }
            throw error("Expected ',' or '}'");
        }
    }

    private List<Object> array() {
        List<Object> list = new ArrayList<>();
        i++;
        skipWs();
        if (peek(']')) { i++; return list; }
        while (true) {
            list.add(value());
            skipWs();
            if (peek(',')) { i++; continue; }
            if (peek(']')) { i++; return list; }
            throw error("Expected ',' or ']'");
        }
    }

    private String string() {
        if (!peek('"')) throw error("Expected string");
        i++;
        StringBuilder sb = new StringBuilder();
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') return sb.toString();
            if (c == '\\') {
                char e = s.charAt(i++);
                switch (e) {
                    case 'n' -> sb.append('\n');
                    case 't' -> sb.append('\t');
                    case 'r' -> sb.append('\r');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'u' -> {
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    }
                    default -> sb.append(e);
                }
            } else {
                sb.append(c);
            }
        }
        throw error("Unterminated string");
    }

    private Number number() {
        int start = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        String n = s.substring(start, i);
        if (n.isEmpty()) throw error("Unexpected character '" + s.charAt(start) + "'");
        if (n.contains(".") || n.contains("e") || n.contains("E")) return Double.parseDouble(n);
        try {
            return Long.parseLong(n);
        } catch (NumberFormatException e) {
            return Double.parseDouble(n);
        }
    }

    private void expect(String word) {
        if (!s.startsWith(word, i)) throw error("Expected " + word);
        i += word.length();
    }

    private boolean peek(char c) {
        return i < s.length() && s.charAt(i) == c;
    }

    private void skipWs() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
    }

    private IllegalArgumentException error(String msg) {
        return new IllegalArgumentException(msg + " at position " + i);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> obj(Object o, String key) {
        if (o instanceof Map<?, ?> m && m.get(key) instanceof Map<?, ?> v) return (Map<String, Object>) v;
        return null;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> arr(Object o, String key) {
        if (o instanceof Map<?, ?> m && m.get(key) instanceof List<?> v) return (List<Object>) v;
        return Collections.emptyList();
    }

    public static String str(Object o, String key) {
        if (o instanceof Map<?, ?> m) {
            Object v = m.get(key);
            if (v instanceof String sv) return sv;
            if (v instanceof Number nv) return String.valueOf(nv.longValue());
        }
        return null;
    }

    public static int integer(Object o, String key, int fallback) {
        if (o instanceof Map<?, ?> m && m.get(key) instanceof Number n) return n.intValue();
        return fallback;
    }

    public static double decimal(Object o, String key, double fallback) {
        if (o instanceof Map<?, ?> m && m.get(key) instanceof Number n) return n.doubleValue();
        return fallback;
    }
}
