package app.hushgram.extension.shared;

import android.annotation.SuppressLint;
import android.app.Application;
import android.graphics.drawable.AnimatedImageDrawable;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Process;
import android.provider.MediaStore;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;

import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Guarded wrappers so the code runs on Android 8.0/8.1 (API 26/27).
 * Generated into the build by scripts/api26/apply.py; not part of upstream.
 *
 * The real API 28/29 calls live in nested classes so that older runtimes never
 * have to verify them unless the SDK check passes.
 */
@SuppressLint({"NewApi", "InlinedApi"})
public final class Api26Compat {
    private Api26Compat() {}

    private static final int SDK = Build.VERSION.SDK_INT;

    /**
     * True below Android 9. Other files call this instead of testing SDK_INT themselves, so lint
     * can't call a version check "unnecessary" when the module's minSdk is 26 or 28.
     */
    public static boolean belowApi28() {
        return SDK < 28;
    }

    /** True below Android 8.1 (MediaMetadataRetriever.getScaledFrameAtTime needs API 27). */
    public static boolean belowApi27() {
        return SDK < 27;
    }

    /** True below Android 10 (TextClassifier language detection and similar need API 29). */
    public static boolean belowApi29() {
        return SDK < 29;
    }

    /**
     * Fallback for ImageDecoder (API 28): decode with BitmapFactory, halving the size
     * until the longer side is at most maxSide. Returns null if the bytes can't be decoded.
     */
    public static Bitmap decodeBitmapDownscaled(byte[] bytes, int maxSide) {
        if (bytes == null || bytes.length == 0) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / sample > maxSide) sample *= 2;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
    }

    /** Flags for getPackageInfo() that return signatures on every version. */
    @SuppressLint("InlinedApi")
    public static final int SIGNING_FLAGS = SDK >= 28
            ? PackageManager.GET_SIGNING_CERTIFICATES
            : PackageManager.GET_SIGNATURES;

    // ---- PackageInfo -------------------------------------------------------

    @SuppressWarnings("deprecation")
    public static long longVersionCode(PackageInfo info) {
        return SDK >= 28 ? Api28.longVersionCode(info) : info.versionCode;
    }

    public static SigningInfo signingInfo(PackageInfo info) {
        return SDK >= 28 ? Api28.signingInfo(info) : null;
    }

    @SuppressWarnings("deprecation")
    public static Signature[] apkContentsSigners(PackageInfo info, SigningInfo signing) {
        if (SDK >= 28 && signing != null) return Api28.signers(signing);
        return info.signatures;
    }

    /** Below API 28 there is no rotation: the legacy array is the current signer set. */
    @SuppressWarnings("deprecation")
    public static Signature[] legacySigners(PackageInfo info) {
        Signature[] s = info.signatures;
        return s == null || s.length == 0 ? null : s;
    }

    // ---- Process -----------------------------------------------------------

    public static String processName() {
        return SDK >= 28 ? Api28.processName() : cmdlineProcessName();
    }

    public static boolean isIsolated() {
        if (SDK >= 28) return Api28.isIsolated();
        int appId = Process.myUid() % 100000;
        return appId >= 99000 && appId <= 99999;
    }

    private static String cmdlineProcessName() {
        try (FileInputStream in = new FileInputStream("/proc/self/cmdline")) {
            byte[] buf = new byte[256];
            int n = in.read(buf);
            if (n <= 0) return null;
            int end = 0;
            while (end < n && buf[end] != 0) end++;
            return new String(buf, 0, end, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }

    // ---- Views -------------------------------------------------------------

    public static void resetPivot(View v) {
        if (SDK >= 28) {
            Api28.resetPivot(v);
        } else {
            v.setPivotX(v.getWidth() / 2f);
            v.setPivotY(v.getHeight() / 2f);
        }
    }

    public static void setHeading(View v, boolean heading) {
        if (SDK >= 28) Api28.heading(v, heading);
    }

    public static void setPaneTitle(View v, CharSequence title) {
        if (SDK >= 28) Api28.paneTitle(v, title);
    }

    // ---- Display cutout (none exists below 28) -----------------------------

    public static DisplayCutout displayCutout(WindowInsets insets) {
        return SDK >= 28 ? Api28.cutout(insets) : null;
    }

    public static int safeInsetLeft(DisplayCutout c) {
        return SDK >= 28 && c != null ? Api28.left(c) : 0;
    }

    public static int safeInsetTop(DisplayCutout c) {
        return SDK >= 28 && c != null ? Api28.top(c) : 0;
    }

    public static int safeInsetRight(DisplayCutout c) {
        return SDK >= 28 && c != null ? Api28.right(c) : 0;
    }

    public static int safeInsetBottom(DisplayCutout c) {
        return SDK >= 28 && c != null ? Api28.bottom(c) : 0;
    }

    // ---- Fonts -------------------------------------------------------------

    /** Below API 28 there are no numeric weights: 600+ maps to bold, rest to normal. */
    public static Typeface createTypeface(Typeface base, int weight, boolean italic) {
        if (SDK >= 28) return Api28.create(base, weight, italic);
        int style = weight >= 600
                ? (italic ? Typeface.BOLD_ITALIC : Typeface.BOLD)
                : (italic ? Typeface.ITALIC : Typeface.NORMAL);
        return Typeface.create(base, style);
    }

    public static int typefaceWeight(Typeface t) {
        if (SDK >= 28) return Api28.weight(t);
        return t != null && t.isBold() ? 700 : 400;
    }

    // ---- Drawables / MediaStore -------------------------------------------

    public static boolean isProjected(Drawable d) {
        return SDK >= 29 && Api29.isProjected(d);
    }

    /**
     * MediaStore.Downloads is API 29+. Below that we hand back the generic
     * external Files collection; inserting there needs WRITE_EXTERNAL_STORAGE
     * and ignores RELATIVE_PATH, so exports may not work on 8.x.
     */
    public static Uri downloadsUri() {
        return SDK >= 29 ? Api29.downloads() : MediaStore.Files.getContentUri("external");
    }

    /** ImageDecoder.decodeDrawable fallback: a still BitmapDrawable (animations show their first frame). */
    public static android.graphics.drawable.Drawable decodeDrawableDownscaled(byte[] bytes, int maxSide) {
        Bitmap bitmap = decodeBitmapDownscaled(bytes, maxSide);
        return bitmap == null ? null : new BitmapDrawable((Resources) null, bitmap);
    }

    /** Scales to exactly w x h; returns the source unchanged if the size is unusable. */
    public static Bitmap scaleBitmap(Bitmap source, int w, int h) {
        if (source == null || w <= 0 || h <= 0) return source;
        return Bitmap.createScaledBitmap(source, w, h, true);
    }

    /** AnimatedImageDrawable only exists from Android 9. */
    public static boolean isAnimatedImage(android.graphics.drawable.Drawable d) {
        return SDK >= 28 && Api28.isAnimated(d);
    }

    public static void setRepeatInfinite(android.graphics.drawable.Drawable d) {
        if (SDK >= 28) Api28.repeatInfinite(d);
    }

    // ---- Real API calls, isolated --------------------------------------------

    private static final class Api28 {
        static long longVersionCode(PackageInfo i) { return i.getLongVersionCode(); }
        static SigningInfo signingInfo(PackageInfo i) { return i.signingInfo; }
        static Signature[] signers(SigningInfo s) { return s.getApkContentsSigners(); }
        static String processName() { return Application.getProcessName(); }
        static boolean isIsolated() { return Process.isIsolated(); }
        static void resetPivot(View v) { v.resetPivot(); }
        static void heading(View v, boolean h) { v.setAccessibilityHeading(h); }
        static void paneTitle(View v, CharSequence t) { v.setAccessibilityPaneTitle(t); }
        static DisplayCutout cutout(WindowInsets i) { return i.getDisplayCutout(); }
        static int left(DisplayCutout c) { return c.getSafeInsetLeft(); }
        static int top(DisplayCutout c) { return c.getSafeInsetTop(); }
        static int right(DisplayCutout c) { return c.getSafeInsetRight(); }
        static int bottom(DisplayCutout c) { return c.getSafeInsetBottom(); }
        static Typeface create(Typeface b, int w, boolean i) { return Typeface.create(b, w, i); }
        static int weight(Typeface t) { return t.getWeight(); }
        static boolean isAnimated(android.graphics.drawable.Drawable d) { return d instanceof AnimatedImageDrawable; }
        static void repeatInfinite(android.graphics.drawable.Drawable d) {
            if (d instanceof AnimatedImageDrawable) {
                ((AnimatedImageDrawable) d).setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
            }
        }
    }

    private static final class Api29 {
        static boolean isProjected(Drawable d) { return d.isProjected(); }
        static Uri downloads() { return MediaStore.Downloads.EXTERNAL_CONTENT_URI; }
    }
}
