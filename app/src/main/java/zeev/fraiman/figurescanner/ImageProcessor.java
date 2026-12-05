package zeev.fraiman.figurescanner;

import android.graphics.Bitmap;
import android.graphics.Color;

public class ImageProcessor {

    /**
     * Integral Image Local Adaptive Thresholding.
     * Automatically eliminates shadows, paper texture gradients, and light blue notebook grid lines,
     * isolating high-contrast figure stroke contours.
     */
    public static Bitmap binarizeAdaptive(Bitmap src, int targetWidth, int targetHeight) {
        if (src == null || targetWidth <= 0 || targetHeight <= 0) return null;

        Bitmap scaled = Bitmap.createScaledBitmap(src, targetWidth, targetHeight, true);
        int width = scaled.getWidth();
        int height = scaled.getHeight();

        int[] pixels = new int[width * height];
        scaled.getPixels(pixels, 0, width, 0, 0, width, height);

        // 1. Convert to grayscale & filter out light blue/cyan notebook grid lines
        int[] gray = new int[width * height];
        for (int i = 0; i < pixels.length; i++) {
            int color = pixels[i];
            int r = (color >> 16) & 0xFF;
            int g = (color >> 8) & 0xFF;
            int b = color & 0xFF;

            if (b > r + 10 && g > r) {
                gray[i] = 255;
            } else {
                gray[i] = (int) (0.299 * r + 0.587 * g + 0.114 * b);
            }
        }

        // 2. Build Integral Image (Summed Area Table) for O(1) local mean calculation
        long[] integral = new long[width * height];
        for (int y = 0; y < height; y++) {
            long rowSum = 0;
            int rowOffset = y * width;
            for (int x = 0; x < width; x++) {
                rowSum += gray[rowOffset + x];
                if (y == 0) {
                    integral[rowOffset + x] = rowSum;
                } else {
                    integral[rowOffset + x] = integral[(y - 1) * width + x] + rowSum;
                }
            }
        }

        // 3. Perform Local Adaptive Thresholding with 25x25 window
        int radius = 12;
        int strokeColor = Color.parseColor("#0F172A");
        int whiteColor = Color.WHITE;
        int[] resultPixels = new int[width * height];

        for (int y = 0; y < height; y++) {
            int y1 = Math.max(0, y - radius);
            int y2 = Math.min(height - 1, y + radius);
            int rowOffset = y * width;

            for (int x = 0; x < width; x++) {
                int x1 = Math.max(0, x - radius);
                int x2 = Math.min(width - 1, x + radius);

                int count = (x2 - x1 + 1) * (y2 - y1 + 1);

                long sum = integral[y2 * width + x2];
                if (x1 > 0) sum -= integral[y2 * width + (x1 - 1)];
                if (y1 > 0) sum -= integral[(y1 - 1) * width + x2];
                if (x1 > 0 && y1 > 0) sum += integral[(y1 - 1) * width + (x1 - 1)];

                int mean = (int) (sum / count);
                int pixelVal = gray[rowOffset + x];

                // If pixel is significantly darker than its local mean -> stroke!
                if (pixelVal < mean - 12 && pixelVal < 150) {
                    resultPixels[rowOffset + x] = strokeColor;
                } else {
                    resultPixels[rowOffset + x] = whiteColor;
                }
            }
        }

        Bitmap resultBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        resultBitmap.setPixels(resultPixels, 0, width, 0, 0, width, height);
        return resultBitmap;
    }
}
