package com.socialapp.android.feature.post;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.socialapp.android.feature.post.html.HtmlContentFormatter;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class HtmlContentFormatterTest {

    @Test
    public void sanitizeHtml_stripsScriptsAndInlineEventHandlers() {
        String dirty = "<p>Xin chào</p><script>alert('xss')</script>"
                + "<img src=\"https://cdn.test/pic.jpg\" onerror=\"hack()\" />"
                + "<a href=\"javascript:evil()\">bad</a>";

        String clean = HtmlContentFormatter.sanitizeHtml(dirty);

        assertFalse(clean.contains("<script"));
        assertFalse(clean.contains("onerror"));
        assertFalse(clean.contains("javascript:"));
        assertTrue(clean.contains("https://cdn.test/pic.jpg"));
        assertTrue(clean.contains("Xin chào"));
    }

    @Test
    public void buildWebViewDocument_appliesThemeAndResponsiveCss() {
        String darkDoc = HtmlContentFormatter.buildWebViewDocument("<p>Nội dung</p>", true);
        String lightDoc = HtmlContentFormatter.buildWebViewDocument("<p>Nội dung</p>", false);

        assertTrue(darkDoc.contains("#0F172A"));
        assertTrue(darkDoc.contains("max-width:100%"));
        assertTrue(lightDoc.contains("#FFFFFF"));
    }

    @Test
    public void buildHtmlFromPlainText_escapesHtmlAndAppendsImages() {
        String html = HtmlContentFormatter.buildHtmlFromPlainText(
                "Dòng 1 <script>\n\nDòng 2",
                Collections.singletonList("https://cdn.test/a.jpg")
        );

        assertTrue(html.contains("<p>Dòng 1 &lt;script&gt;</p>"));
        assertTrue(html.contains("<p>Dòng 2</p>"));
        assertTrue(html.contains("<img src=\"https://cdn.test/a.jpg\" alt=\"image\" />"));
    }

    @Test
    public void extractPlainTextAndImages_recoversParagraphsAndUrls() {
        String html = "<p>Đoạn 1</p><p>Đoạn 2</p><p><img src=\"https://cdn.test/1.jpg\" /></p>";

        String plain = HtmlContentFormatter.extractPlainText(html);
        List<String> images = HtmlContentFormatter.extractImageUrls(html);

        assertEquals("Đoạn 1\n\nĐoạn 2", plain);
        assertEquals(Arrays.asList("https://cdn.test/1.jpg"), images);
    }
}
