package com.socialapp.android.core.common;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import androidx.annotation.NonNull;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Downscales and JPEG-compresses selected images under BE's 5MB upload limit.
 */
public final class ImageCompressor {

    private static final int MAX_DIMENSION_PX = 1600;
    private static final long MAX_BYTES = 4_500_000L;

    private ImageCompressor() {
    }

    @NonNull
    public static File compressToTempFile(@NonNull Context context, @NonNull Uri uri) throws IOException {
        ContentResolver resolver = context.getContentResolver();

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream is = resolver.openInputStream(uri)) {
            if (is == null) {
                throw new IOException("Không thể đọc ảnh đã chọn.");
            }
            BitmapFactory.decodeStream(is, null, bounds);
        }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("Tệp không phải ảnh hợp lệ.");
        }

        BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
        decodeOpts.inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX);

        Bitmap bitmap;
        try (InputStream is = resolver.openInputStream(uri)) {
            if (is == null) {
                throw new IOException("Không thể mở lại ảnh để nén.");
            }
            bitmap = BitmapFactory.decodeStream(is, null, decodeOpts);
        }

        if (bitmap == null) {
            throw new IOException("Không thể giải mã ảnh.");
        }

        Bitmap rotated = applyExifOrientationIfNeeded(resolver, uri, bitmap);
        if (rotated != bitmap) {
            bitmap.recycle();
            bitmap = rotated;
        }

        File outFile = File.createTempFile("upload_", ".jpg", context.getCacheDir());
        try {
            int quality = 80;
            byte[] compressed;
            do {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
                compressed = baos.toByteArray();
                quality -= 15;
            } while (compressed.length > MAX_BYTES && quality >= 35);

            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(compressed);
                fos.flush();
            }
            return outFile;
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            outFile.delete();
            throw e;
        } finally {
            bitmap.recycle();
        }
    }

    private static int calculateInSampleSize(int width, int height, int maxDim) {
        int inSampleSize = 1;
        int longest = Math.max(width, height);
        while (longest / inSampleSize > maxDim) {
            inSampleSize *= 2;
        }
        return inSampleSize;
    }

    @NonNull
    private static Bitmap applyExifOrientationIfNeeded(
            @NonNull ContentResolver resolver,
            @NonNull Uri uri,
            @NonNull Bitmap source
    ) {
        int rotationDegrees = 0;
        try (InputStream is = resolver.openInputStream(uri)) {
            if (is != null) {
                ExifInterface exif = new ExifInterface(is);
                int orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                );
                if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                    rotationDegrees = 90;
                } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                    rotationDegrees = 180;
                } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                    rotationDegrees = 270;
                }
            }
        } catch (IOException ignored) {
            return source;
        }

        if (rotationDegrees == 0) {
            return source;
        }

        Matrix matrix = new Matrix();
        matrix.postRotate(rotationDegrees);
        return Bitmap.createBitmap(
                source,
                0,
                0,
                source.getWidth(),
                source.getHeight(),
                matrix,
                true
        );
    }
}
