package com.winlator.d2;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

final class D2FontText {

    static final String MAPPED = "“”„‚‘’–—→←…≡";
    private static final String[] STAND_IN = {"\"", "\"", "\"", "'", "'", "'", "-", "-", ">", "<", "...", "="};

    private static final String UNKNOWN = "?";

    private D2FontText() {
    }

    static boolean hasUnicode(String text) {
        if (text == null) return false;
        int n = text.length();
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c > 255 && MAPPED.indexOf(c) < 0) return true;
        }
        return false;
    }

    static String map(String text) {
        int i = 0, n = text.length();
        while (i < n && text.charAt(i) <= 255) i++;
        if (i == n) return text;
        StringBuilder b = new StringBuilder(n + 8).append(text, 0, i);
        for (; i < n; i++) {
            char c = text.charAt(i);
            if (c <= 255) {
                b.append(c);
                continue;
            }
            int at = MAPPED.indexOf(c);
            if (at >= 0) {
                b.append(STAND_IN[at]);
                continue;
            }
            b.append(UNKNOWN);

            if (Character.isHighSurrogate(c) && i + 1 < n && Character.isLowSurrogate(text.charAt(i + 1))) i++;
        }
        return b.toString();
    }

    static int width(int[] glyphWidths, String text) {
        if (hasUnicode(text)) {
            return (int) Math.ceil(unicodeWidth(text, 12f));
        }
        text = map(text);
        int w = 0;
        for (int i = 0; i < text.length(); i++) w += glyphWidths[text.charAt(i)];
        return w;
    }

    static Paint unicodePaint(float textSize, int rgb, int alpha) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(Math.max(1f, textSize));
        p.setColor(((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF));
        return p;
    }

    static float unicodeWidth(String text, float textSize) {
        if (text == null || text.isEmpty()) return 0f;
        Paint p = unicodePaint(textSize, 0xFFFFFF, 255);
        return p.measureText(text);
    }

    static void drawUnicodeCentered(Canvas canvas, String text, float cx, float cy, float textSize, int rgb, int alpha) {
        if (text == null || text.isEmpty()) return;
        Paint p = unicodePaint(textSize, rgb, alpha);
        p.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = p.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(text, cx, baseline, p);
    }

    static void drawUnicodeBottom(Canvas canvas, String text, float at, float bottom, float textSize, int rgb, int alpha, boolean right) {
        if (text == null || text.isEmpty()) return;
        Paint p = unicodePaint(textSize, rgb, alpha);
        p.setTextAlign(right ? Paint.Align.RIGHT : Paint.Align.LEFT);
        Paint.FontMetrics fm = p.getFontMetrics();
        canvas.drawText(text, at, bottom - fm.descent, p);
    }
}
