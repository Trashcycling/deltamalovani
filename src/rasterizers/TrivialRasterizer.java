package rasterizers;

import models.Line;
import rasters.Raster;

import java.awt.*;

public class TrivialRasterizer implements Rasterizer {
    private Color defaultColor;
    private Raster raster;
    private static int DOT_LENGTH = 3;
    private static int GAP_LENGTH = 3;

    public TrivialRasterizer(Raster raster, Color defaultColor) {
        this.raster = raster;
        this.defaultColor = defaultColor;
    }

    public void setColor(Color color) {
        this.defaultColor = color;
    }

    @Override
    public void rasterize(Line line) {
        rasterize(line, false);
    }

    @Override
    public void rasterize(Line line, boolean dotted) {
        int x1 = line.getP1().getX();
        int y1 = line.getP1().getY();
        int x2 = line.getP2().getX();
        int y2 = line.getP2().getY();

        if (x1 > x2) {
            int temp = x1;
            x1 = x2;
            x2 = temp;
            temp = y1;
            y1 = y2;
            y2 = temp;
        }

        if (x1 == x2) {
            int startY = Math.min(y1, y2);
            int endY = Math.max(y1, y2);
            int pixelCount = 0;
            for (int y = startY; y <= endY; y++) {
                if (shouldDrawPixel(pixelCount, dotted)) {
                    if (x1 >= 0 && x1 < raster.getWidth() && y >= 0 && y < raster.getHeight()) {
                        raster.setPixel(x1, y, defaultColor.getRGB());
                    }
                }
                pixelCount++;
            }
            return;
        }

        double k = (y2 - y1) / (double) (x2 - x1);
        double q = y1 - k * x1;

        if (Math.abs(k) < 1) {
            int pixelCount = 0;
            for (int x = x1; x <= x2; x++) {
                int y = (int) Math.round(k * x + q);
                if (shouldDrawPixel(pixelCount, dotted)) {
                    if (x >= 0 && x < raster.getWidth() && y >= 0 && y < raster.getHeight()) {
                        raster.setPixel(x, y, defaultColor.getRGB());
                    }
                }
                pixelCount++;
            }
        } else {
            if (y1 > y2) {
                int temp = y1;
                y1 = y2;
                y2 = temp;
                temp = x1;
                x1 = x2;
                x2 = temp;
            }
            int pixelCount = 0;
            for (int y = y1; y <= y2; y++) {
                int x = (int) Math.round((y - q) / k);
                if (shouldDrawPixel(pixelCount, dotted)) {
                    if (x >= 0 && x < raster.getWidth() && y >= 0 && y < raster.getHeight()) {
                        raster.setPixel(x, y, defaultColor.getRGB());
                    }
                }
                pixelCount++;
            }
        }
    }

    private boolean shouldDrawPixel(int pixelIndex, boolean dotted) {
        if (!dotted) {
            return true;
        }
        int cycleLength = DOT_LENGTH + GAP_LENGTH;
        int positionInCycle = pixelIndex % cycleLength;
        return positionInCycle < DOT_LENGTH;
    }
}