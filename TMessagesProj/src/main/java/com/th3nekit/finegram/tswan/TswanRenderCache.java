package com.th3nekit.finegram.tswan;

import android.graphics.Bitmap;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.util.LruCache;

import java.util.Random;

/** No Views, callbacks or Contexts. Eviction drops references, as a View may still display a bitmap. */
public final class TswanRenderCache {
    private static final LruCache<Integer, Bitmap> PREVIEWS = new LruCache<Integer, Bitmap>(3072) {
        @Override protected int sizeOf(Integer id, Bitmap value) {
            return Math.max(1, value.getAllocationByteCount() / 1024);
        }
    };
    private static final LruCache<Long, float[]> PATTERNS = new LruCache<>(12);
    private static final LruCache<AvatarBrush, LinearGradient> AVATARS = new LruCache<>(64);
    private static volatile int generation;

    private TswanRenderCache() {}

    public static int generation() { return generation; }

    public static void clear() {
        generation++;
        PREVIEWS.evictAll();
        PATTERNS.evictAll();
        AVATARS.evictAll();
        TswanUiIcons.clearCache();
    }

    public static Bitmap preview(int index) {
        Bitmap b = PREVIEWS.get(index);
        return b == null || b.isRecycled() ? null : b;
    }

    public static void cachePreview(int index, Bitmap bitmap, int expected) {
        if (bitmap != null && !bitmap.isRecycled() && generation == expected) PREVIEWS.put(index, bitmap);
    }

    /** Normalized coordinates keep previews and full-resolution patterns identical. */
    public static float[] pattern(int seed, int count, boolean bokeh) {
        long key = ((long) seed << 32) | ((long) count << 1) | (bokeh ? 1 : 0);
        float[] data = PATTERNS.get(key);
        if (data != null) return data;
        int expected = generation;
        Random rnd = new Random(seed ^ (bokeh ? 0xB04E : 0x51A7));
        data = new float[count * 4];
        for (int i = 0; i < data.length; i += 4) {
            data[i] = rnd.nextFloat();
            data[i + 1] = rnd.nextFloat();
            data[i + 2] = rnd.nextFloat();
            data[i + 3] = rnd.nextInt(bokeh ? 32 : 140);
        }
        if (generation == expected) PATTERNS.put(key, data);
        return data;
    }

    /** Mutable instance is the lookup probe. Only immutable copies enter the LRU. */
    public static final class AvatarBrush {
        private int a, b, height;
        private LinearGradient last;

        @Override public int hashCode() { return 31 * (31 * a + b) + height; }
        @Override public boolean equals(Object obj) {
            if (!(obj instanceof AvatarBrush)) return false;
            AvatarBrush other = (AvatarBrush) obj;
            return a == other.a && b == other.b && height == other.height;
        }

        public LinearGradient get(int top, int bottom, int h) {
            if (last != null && a == top && b == bottom && height == h) return last;
            a = top;
            b = bottom;
            height = h;
            last = AVATARS.get(this);
            if (last == null) {
                AvatarBrush key = new AvatarBrush();
                key.a = a;
                key.b = b;
                key.height = h;
                last = new LinearGradient(0, 0, 0, Math.max(h, 1), a, b, Shader.TileMode.CLAMP);
                AVATARS.put(key, last);
            }
            return last;
        }
    }
}
