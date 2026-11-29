package com.bas.config;

import java.awt.Color;
import java.awt.Font;

/**
 * Global Color & Style Palette for Bookshop Automation Software (BAS).
 * Features an upscale, classy Heritage Bookstore design system:
 * - Official Beige Theme: Warm Sandstone, Linen, Toffee & Roasted Espresso.
 * - Warm Gold & Caramel Accents.
 * - Literary Serif & Clean Sans-Serif Typography.
 */
public class AppColors {

    // === OFFICIAL BEIGE PALETTE ===
    public static final Color BEIGE_CANVAS = new Color(250, 247, 242);     // #FAF7F2 - Ultra-soft warm cream linen
    public static final Color BEIGE_SURFACE = new Color(242, 236, 225);    // #F2ECE1 - Soft warm beige card surface
    public static final Color BEIGE_SURFACE_LIGHT = new Color(247, 243, 236);
    public static final Color BEIGE_BORDER = new Color(223, 215, 203);     // #DFD7CB - Soft beige outline border
    public static final Color BEIGE_BORDER_DARK = new Color(196, 184, 168);

    // === PRIMARY ACTION & ACCENT COLORS (Classy Beige & Caramel) ===
    public static final Color BEIGE_PRIMARY = new Color(122, 91, 66);      // #7A5B42 - Roasted Espresso Beige
    public static final Color BEIGE_PRIMARY_HOVER = new Color(99, 72, 51); // #634833
    public static final Color BEIGE_ACCENT = new Color(197, 148, 88);      // #C59458 - Warm Toffee / Cognac Gold
    public static final Color BEIGE_ACCENT_HOVER = new Color(175, 128, 70);
    public static final Color BEIGE_GOLD = new Color(212, 163, 115);       // #D4A373 - Gilded Honey Beige

    // === CARD & TEXT CONTRASTS ===
    public static final Color CARD_WHITE = new Color(255, 255, 255);
    public static final Color CARD_HOVER = new Color(253, 251, 248);
    public static final Color ESPRESSO_DARK = new Color(43, 29, 20);       // #2B1D14 - Deep Roast Espresso
    public static final Color ESPRESSO_HEADER = new Color(59, 43, 30);     // #3B2B1E
    public static final Color TEXT_DARK = new Color(43, 29, 20);           // Deep Espresso for maximum readability
    public static final Color TEXT_MUTED = new Color(125, 110, 99);        // #7D6E63 - Warm Taupe Gray
    public static final Color TEXT_LIGHT = new Color(255, 255, 255);

    // === STATUS INDICATORS (Refined Heritage Tones) ===
    public static final Color SUCCESS_SAGE = new Color(45, 122, 88);       // #2D7A58 - Forest Sage Green
    public static final Color SUCCESS_BG = new Color(234, 246, 239);
    public static final Color DANGER_TERRACOTTA = new Color(189, 58, 58);   // #BD3A3A - Terracotta Brick Red
    public static final Color DANGER_BG = new Color(254, 237, 237);
    public static final Color WARNING_AMBER = new Color(194, 120, 26);     // #C2781A - Antique Amber
    public static final Color WARNING_BG = new Color(254, 247, 235);

    // Backward compatibility mappings for legacy references
    public static final Color BRIGHT_PRIMARY = BEIGE_PRIMARY;
    public static final Color BRIGHT_PRIMARY_HOVER = BEIGE_PRIMARY_HOVER;
    public static final Color BRIGHT_ACCENT = BEIGE_ACCENT;
    public static final Color BRIGHT_ACCENT_HOVER = BEIGE_ACCENT_HOVER;
    public static final Color SOFT_BG = BEIGE_CANVAS;
    public static final Color SOFT_SURFACE = BEIGE_SURFACE;
    public static final Color BORDER_COLOR = BEIGE_BORDER;
    public static final Color SUCCESS = SUCCESS_SAGE;
    public static final Color DANGER = DANGER_TERRACOTTA;

    // === PREMIUM TYPOGRAPHY ===
    // Fonts are bundled inside the app (src/resources/fonts) so it looks identical on every PC:
    //   Headings: EB Garamond (classic book serif)   Body: Inter (modern UI sans)   -- both SIL Open Font License.
    private static final Font SANS_REG = loadFont("Inter-Regular.otf", pickFamily("Segoe UI", "Helvetica Neue", "Arial", Font.SANS_SERIF), Font.PLAIN);
    private static final Font SANS_MED = loadFont("Inter-Medium.otf", pickFamily("Segoe UI", "Helvetica Neue", "Arial", Font.SANS_SERIF), Font.PLAIN);
    private static final Font SANS_SEMI = loadFont("Inter-SemiBold.otf", pickFamily("Segoe UI", "Helvetica Neue", "Arial", Font.SANS_SERIF), Font.BOLD);
    private static final Font SANS_BOLD = loadFont("Inter-Bold.otf", pickFamily("Segoe UI", "Helvetica Neue", "Arial", Font.SANS_SERIF), Font.BOLD);
    private static final Font SERIF_REG = loadFont("EBGaramond12-Regular.otf", pickFamily("Palatino Linotype", "Georgia", Font.SERIF), Font.PLAIN);
    private static final Font SERIF_BOLD = loadFont("EBGaramond12-Bold.otf", pickFamily("Palatino Linotype", "Georgia", Font.SERIF), Font.BOLD);
    private static final Font SERIF_ITALIC = loadFont("EBGaramond12-Italic.otf", pickFamily("Palatino Linotype", "Georgia", Font.SERIF), Font.ITALIC);
    private static final String MONO = pickFamily("Consolas", "Menlo", "DejaVu Sans Mono", Font.MONOSPACED);

    public static final Font FONT_BRAND = SERIF_BOLD.deriveFont(38f);
    public static final Font FONT_TITLE = SERIF_BOLD.deriveFont(31f);
    public static final Font FONT_HEADER = SERIF_BOLD.deriveFont(24f);
    public static final Font FONT_SUBHEADER = SANS_SEMI.deriveFont(14.5f);
    /** Big figures and currency amounts (Inter has the rupee sign and lining numerals). */
    public static final Font FONT_NUMBER = SANS_BOLD.deriveFont(28f);
    public static final Font FONT_BODY = SANS_REG.deriveFont(14.5f);
    public static final Font FONT_BODY_BOLD = SANS_SEMI.deriveFont(14.5f);
    public static final Font FONT_SMALL = SANS_REG.deriveFont(12.5f);
    public static final Font FONT_SMALL_BOLD = SANS_SEMI.deriveFont(12f);
    public static final Font FONT_MONO = new Font(MONO, Font.PLAIN, 14);

    /** Serif face at any size: style PLAIN, BOLD or ITALIC. */
    public static Font serif(int style, float size) {
        Font base = (style & Font.ITALIC) != 0 ? SERIF_ITALIC : ((style & Font.BOLD) != 0 ? SERIF_BOLD : SERIF_REG);
        return base.deriveFont(size);
    }

    /** Sans face at any size: weight 400 (PLAIN), 500 (medium), 600 (semi-bold) or 700 (bold). */
    public static Font sans(int weight, float size) {
        Font base = weight >= 700 ? SANS_BOLD : (weight >= 600 ? SANS_SEMI : (weight >= 500 ? SANS_MED : SANS_REG));
        return base.deriveFont(size);
    }

    /** Kept for older call sites. */
    public static String serifFamily() { return SERIF_BOLD.getFamily(); }

    private static Font loadFont(String file, String fallbackFamily, int fallbackStyle) {
        try (java.io.InputStream in = AppColors.class.getResourceAsStream("/fonts/" + file)) {
            if (in != null) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, in);
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                return f;
            }
        } catch (Throwable ignored) {
        }
        return new Font(fallbackFamily, fallbackStyle, 14);
    }

    /** Returns the first font family from the list that is installed on this machine. */
    private static String pickFamily(String... candidates) {
        try {
            java.util.Set<String> installed = new java.util.HashSet<>(java.util.Arrays.asList(
                    java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String c : candidates) {
                if (installed.contains(c)) return c;
            }
        } catch (Throwable ignored) {
        }
        return candidates[candidates.length - 1];
    }
}
