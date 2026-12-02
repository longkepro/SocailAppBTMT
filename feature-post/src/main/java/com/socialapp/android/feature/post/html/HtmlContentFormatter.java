package com.socialapp.android.feature.post.html;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities;
import org.jsoup.safety.Safelist;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java HTML sanitizer and WebView document builder using Jsoup (no JS execution required).
 */
public final class HtmlContentFormatter {

    private static final Safelist POST_SAFELIST = Safelist.relaxed()
            .addTags("figure", "figcaption", "hr")
            .addAttributes(":all", "class");

    private HtmlContentFormatter() {
    }

    @NonNull
    public static String sanitizeHtml(@Nullable String rawHtml) {
        if (rawHtml == null || rawHtml.trim().isEmpty()) {
            return "";
        }
        return Jsoup.clean(rawHtml, POST_SAFELIST);
    }

    @NonNull
    public static String buildWebViewDocument(@Nullable String rawHtml, boolean darkTheme) {
        String safeBody = sanitizeHtml(rawHtml);
        String textColor = darkTheme ? "#F1F5F9" : "#0F172A";
        String secondaryColor = darkTheme ? "#94A3B8" : "#475569";
        String bgColor = darkTheme ? "#0F172A" : "#FFFFFF";
        String linkColor = darkTheme ? "#60A5FA" : "#2563EB";
        String quoteBorder = darkTheme ? "#334155" : "#CBD5E1";

        return "<!DOCTYPE html><html><head>"
                + "<meta charset=\"utf-8\" />"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />"
                + "<style>"
                + "body{margin:0;padding:0;background:" + bgColor + ";color:" + textColor + ";"
                + "font-family:sans-serif;font-size:16px;line-height:1.65;word-wrap:break-word;}"
                + "img{max-width:100%;height:auto;border-radius:10px;display:block;margin:12px auto;}"
                + "a{color:" + linkColor + ";text-decoration:underline;}"
                + "h1,h2,h3,h4{line-height:1.35;margin-top:16px;margin-bottom:8px;}"
                + "p{margin-top:0;margin-bottom:12px;}"
                + "blockquote{margin:12px 0;padding:8px 14px;border-left:3px solid " + quoteBorder
                + ";color:" + secondaryColor + ";}"
                + "pre,code{background:rgba(148,163,184,0.16);border-radius:6px;padding:2px 6px;overflow-x:auto;}"
                + "</style></head><body>"
                + safeBody
                + "</body></html>";
    }

    @NonNull
    public static String buildHtmlFromPlainText(
            @NonNull String plainText,
            @NonNull List<String> imageUrls
    ) {
        StringBuilder sb = new StringBuilder();
        String[] lines = plainText.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                sb.append("<p>").append(Entities.escape(trimmed)).append("</p>");
            }
        }
        for (String url : imageUrls) {
            if (url != null && !url.trim().isEmpty()) {
                sb.append("<p><img src=\"")
                        .append(Entities.escape(url.trim()))
                        .append("\" alt=\"image\" /></p>");
            }
        }
        return sb.toString();
    }

    @NonNull
    public static String extractPlainText(@Nullable String html) {
        if (html == null || html.trim().isEmpty()) {
            return "";
        }
        Document doc = Jsoup.parse(html);
        StringBuilder sb = new StringBuilder();
        for (Element block : doc.body().children()) {
            String text = block.text().trim();
            if (!text.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append("\n\n");
                }
                sb.append(text);
            }
        }
        if (sb.length() == 0) {
            return doc.text().trim();
        }
        return sb.toString();
    }

    @NonNull
    public static List<String> extractImageUrls(@Nullable String html) {
        List<String> urls = new ArrayList<>();
        if (html == null || html.trim().isEmpty()) {
            return urls;
        }
        Document doc = Jsoup.parse(html);
        for (Element img : doc.select("img[src]")) {
            String src = img.attr("src").trim();
            if (!src.isEmpty()) {
                urls.add(src);
            }
        }
        return urls;
    }
}
