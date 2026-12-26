package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;

public class BackgroundUtils {

    protected static final String foldname = "backs";

    public static void loadBackground(Context ctx, ImageView wallpaper, Activity act) throws IOException {
        // is the custom background even enabled?
        if (fopUtils.fconfig.getBguse() == 1) {
            if (fopUtils.fconfig.getBgprov() == 0) {
                // default background is enabled
                // get as stream
                InputStream str = ctx.getAssets().open("fop.jpg");
                // create bitmap
                Bitmap img = BitmapFactory.decodeStream(str);
                act.runOnUiThread(() -> {
                    wallpaper.setImageBitmap(img);
                    wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);
                });
            } else {
                // TODO: get user-provided wallpaper
            }
        } else {
            // custom wallpaper is disabled, hide element
            act.runOnUiThread(() -> {
                wallpaper.setVisibility(ImageView.INVISIBLE);
            });
        }
    }
}
