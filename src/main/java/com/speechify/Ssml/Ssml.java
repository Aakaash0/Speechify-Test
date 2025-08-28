package com.speechify.Ssml;

import java.util.*;
import java.util.regex.*;

/**
 * SSML (Speech Synthesis Markup Language) is a subset of XML specifically
 * designed for controlling synthesis.
 * 
 * You may:
 *  - Read online guides to supplement information given in tests
 * You must not:
 *  - Use XML parsing libraries or DocumentBuilderFactory
 *  - Read guides about how to code an XML or SSML parser
 */
public class Ssml {

    // -------------------------------
    // Core Node Types
    // -------------------------------

    public interface SSMLNode {}

    public static class SSMLText implements SSMLNode {
        public final String text;
        public SSMLText(String text) { this.text = text; }

        @Override
        public boolean equals(Object o) {
            return (o instanceof SSMLText other) && Objects.equals(text, other.text);
        }
        @Override public int hashCode() { return Objects.hash(text); }
        @Override public String toString() { return text; }
    }

    public static class SSMLAttribute {
        public final String name;
        public final String value;
        public SSMLAttribute(String name, String value) {
            this.name = name;
            this.value = value;
        }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof SSMLAttribute other)) return false;
            return Objects.equals(name, other.name) && Objects.equals(value, other.value);
        }
        @Override public int hashCode() { return Objects.hash(name, value); }
        @Override public String toString() { return name + "=" + value; }
    }

    public static class SSMLElement implements SSMLNode {
        public final String tag;
        public final List<SSMLAttribute> attributes;
        public final List<SSMLNode> children;
        public SSMLElement(String tag, List<SSMLAttribute> attributes, List<SSMLNode> children) {
            this.tag = tag;
            this.attributes = attributes;
            this.children = children;
        }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof SSMLElement other)) return false;
            return Objects.equals(tag, other.tag) &&
                   Objects.equals(attributes, other.attributes) &&
                   Objects.equals(children, other.children);
        }
        @Override public int hashCode() { return Objects.hash(tag, attributes, children); }
        @Override public String toString() { return "<" + tag + ">"; }
    }

    // -------------------------------
    // Parsing
    // -------------------------------

    private static final Pattern ATTR_PATTERN =
        Pattern.compile("([a-zA-Z_:][a-zA-Z0-9_.:-]*)\\s*=\\s*\"([^\"]*)\"");

    public static SSMLElement parseSSML(String input) {
        try {
            input = input.trim();
            if (!input.startsWith("<speak") || !input.endsWith("</speak>")) {
                throw new IllegalArgumentException("Tags could not be parsed");
            }

            int openTagEnd = input.indexOf(">");
            String openTagContent = input.substring(1, openTagEnd); // "speak ..."
            String attrString = openTagContent.replaceFirst("^speak", "").trim();

            List<SSMLAttribute> attrs = parseAttributes(attrString);
            String inner = input.substring(openTagEnd + 1, input.length() - "</speak>".length());

            List<SSMLNode> children = parseChildren(inner);

            return new SSMLElement("speak", attrs, children);

        } catch (IllegalArgumentException e) {
            throw e; // pass through
        } catch (Exception e) {
            throw new IllegalArgumentException("Tags could not be parsed");
        }
    }

    private static List<SSMLAttribute> parseAttributes(String s) {
        if (s.isEmpty()) return Collections.emptyList();
        List<SSMLAttribute> list = new ArrayList<>();
        Matcher m = ATTR_PATTERN.matcher(s);
        int last = 0;
        while (m.find()) {
            if (m.start() != last && !s.substring(last, m.start()).trim().isEmpty()) {
                throw new IllegalArgumentException("Attributes could not be parsed");
            }
            list.add(new SSMLAttribute(m.group(1), m.group(2)));
            last = m.end();
        }
        if (last != s.length()) {
            throw new IllegalArgumentException("Attributes could not be parsed");
        }
        return list;
    }

    private static List<SSMLNode> parseChildren(String s) {
        List<SSMLNode> nodes = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            if (s.charAt(i) == '<') {
                if (s.startsWith("</", i)) break; // closing tag
                int close = s.indexOf('>', i);
                if (close == -1) throw new IllegalArgumentException("Tags could not be parsed");

                String tagContent = s.substring(i + 1, close).trim();
                String[] parts = tagContent.split("\\s+", 2);
                String tagName = parts[0];
                String attrPart = parts.length > 1 ? parts[1] : "";

                List<SSMLAttribute> attrs = parseAttributes(attrPart);

                int endIndex = findMatchingEnd(s, close + 1, tagName);
                if (endIndex == -1) throw new IllegalArgumentException("Tags could not be parsed");

                String inner = s.substring(close + 1, endIndex);
                List<SSMLNode> children = parseChildren(inner);
                nodes.add(new SSMLElement(tagName, attrs, children));
                i = endIndex + ("</" + tagName + ">").length();
            } else {
                int nextTag = s.indexOf('<', i);
                if (nextTag == -1) nextTag = s.length();
                String text = decodeEntities(s.substring(i, nextTag));
                if (!text.isEmpty()) nodes.add(new SSMLText(text));
                i = nextTag;
            }
        }
        return nodes;
    }

    private static int findMatchingEnd(String s, int start, String tagName) {
        String open = "<" + tagName;
        String close = "</" + tagName + ">";
        int depth = 1;
        int i = start;
        while (i < s.length()) {
            int nextOpen = s.indexOf(open, i);
            int nextClose = s.indexOf(close, i);
            if (nextClose == -1) return -1;
            if (nextOpen != -1 && nextOpen < nextClose) {
                depth++;
                i = nextOpen + open.length();
            } else {
                depth--;
                if (depth == 0) return nextClose;
                i = nextClose + close.length();
            }
        }
        return -1;
    }

    private static String decodeEntities(String text) {
        return text.replace("&lt;", "<")
                   .replace("&gt;", ">")
                   .replace("&amp;", "&")
                   .replace("&quot;", "\"")
                   .replace("&apos;", "'");
    }

    // -------------------------------
    // Utility
    // -------------------------------
    public static String ssmlNodeToText(SSMLNode node) {
        if (node instanceof SSMLText text) {
            return text.text;
        } else if (node instanceof SSMLElement elem) {
            StringBuilder sb = new StringBuilder();
            for (SSMLNode child : elem.children) {
                sb.append(ssmlNodeToText(child));
            }
            return sb.toString();
        }
        return "";
    }
}
