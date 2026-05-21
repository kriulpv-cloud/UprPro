package com.detask.util;

import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

/**
 * Generates the DeTask app icon (green rounded square with white checkmark)
 * programmatically — no external image file needed.
 */
public class IconGenerator {

    private static Image cachedIcon;

    private IconGenerator() {}

    /**
     * Returns a 64x64 icon: olive-green rounded square with a bold white checkmark.
     */
    public static Image getAppIcon() {
        if (cachedIcon != null) return cachedIcon;

        int size = 64;
        WritableImage img = new WritableImage(size, size);
        PixelWriter pw = img.getPixelWriter();

        // Colors
        int bg        = 0x00000000; // transparent
        int green     = 0xFF6b7c3a; // olive green  (ARGB)
        int greenDark = 0xFF5a6e2a; // darker border
        int white     = 0xFFFFFFFF;

        int radius = 12; // corner radius

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (inRoundedRect(x, y, size, size, radius)) {
                    // slight darker border (1px)
                    if (onBorder(x, y, size, size, radius, 1)) {
                        pw.setArgb(x, y, greenDark);
                    } else {
                        pw.setArgb(x, y, green);
                    }
                } else {
                    pw.setArgb(x, y, bg);
                }
            }
        }

        // Draw bold white checkmark
        // Checkmark path: two line segments
        // Left leg: (14,34) -> (26,46)
        // Right leg: (26,46) -> (50,20)
        drawThickLine(pw, 14, 34, 26, 46, 5, white);
        drawThickLine(pw, 24, 46, 51, 19, 5, white);

        cachedIcon = img;
        return img;
    }

    private static boolean inRoundedRect(int x, int y, int w, int h, int r) {
        if (x < 0 || y < 0 || x >= w || y >= h) return false;
        // corners
        if (x < r && y < r)         return dist(x, y, r, r) <= r;
        if (x >= w-r && y < r)      return dist(x, y, w-r-1, r) <= r;
        if (x < r && y >= h-r)      return dist(x, y, r, h-r-1) <= r;
        if (x >= w-r && y >= h-r)   return dist(x, y, w-r-1, h-r-1) <= r;
        return true;
    }

    private static boolean onBorder(int x, int y, int w, int h, int r, int thickness) {
        return inRoundedRect(x, y, w, h, r)
                && !inRoundedRect(x - thickness, y - thickness,
                                  w - 2*thickness, h - 2*thickness, Math.max(0, r - thickness));
    }

    private static double dist(int x, int y, int cx, int cy) {
        double dx = x - cx, dy = y - cy;
        return Math.sqrt(dx*dx + dy*dy);
    }

    private static void drawThickLine(PixelWriter pw,
                                      int x0, int y0, int x1, int y1,
                                      int thickness, int argb) {
        // Bresenham + thickness via perpendicular offset
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
        int steps = Math.max(dx, dy) * 4;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double px = x0 + t * (x1 - x0);
            double py = y0 + t * (y1 - y0);
            // fill a circle of radius thickness/2 at each point
            int r = thickness / 2;
            for (int oy = -r; oy <= r; oy++) {
                for (int ox = -r; ox <= r; ox++) {
                    if (ox*ox + oy*oy <= r*r + r) {
                        int nx = (int) Math.round(px + ox);
                        int ny = (int) Math.round(py + oy);
                        if (nx >= 0 && ny >= 0 && nx < 64 && ny < 64) {
                            pw.setArgb(nx, ny, argb);
                        }
                    }
                }
            }
        }
    }
}
