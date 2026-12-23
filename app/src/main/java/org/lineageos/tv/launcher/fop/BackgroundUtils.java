package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;

public class BackgroundUtils {

    public static void loadBackground(Context ctx, ImageView wallpaper, Activity act) throws IOException {
        // TODO: support custom images
        // get as stream
        InputStream str = ctx.getAssets().open("fop.jpg");
        // create bitmap
        Bitmap img = BitmapFactory.decodeStream(str);
        act.runOnUiThread(() -> {
            wallpaper.setImageBitmap(img);
            wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);
        });
    }
}
