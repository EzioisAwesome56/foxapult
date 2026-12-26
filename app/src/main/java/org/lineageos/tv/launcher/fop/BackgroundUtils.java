package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.*;

public class BackgroundUtils {

    protected static final String foldname = "backs";
    protected static final String base_name = "wall";

    public static void loadBackground(Context ctx, ImageView wallpaper, Activity act) throws IOException {
        // is the custom background even enabled?
        if (fopUtils.fconfig.getBguse() == 1) {
            Bitmap img;
            if (fopUtils.fconfig.getBgprov() == 0) {
                // default background is enabled
                // get as stream
                InputStream str = ctx.getAssets().open("fop.jpg");
                // create bitmap
                img = BitmapFactory.decodeStream(str);
                str.close();
            } else {
                // get a handle on the folder where we store the custom wallpapers
                File h = new File(ctx.getFilesDir(), foldname);
                // then, do sanity checks on the actual file
                File user_wall = new File(h, fopUtils.fconfig.getBgname());
                if (!user_wall.exists()) {
                    fopUtils.displayErrorToastCtx("Error: wallpaper file does not exist!", ctx);
                    return;
                }
                // open the file
                InputStream in = new FileInputStream(user_wall);
                img = BitmapFactory.decodeStream(in);
                in.close();
            }
            // TODO: support configuring scale types
            act.runOnUiThread(() -> {
                wallpaper.setImageBitmap(img);
                wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);
                if (wallpaper.getVisibility() == ImageView.INVISIBLE){
                    // make it visible if it is not yet
                    wallpaper.setVisibility(ImageView.VISIBLE);
                }
                wallpaper.invalidate();
            });
        } else {
            // custom wallpaper is disabled, hide element
            act.runOnUiThread(() -> {
                wallpaper.setVisibility(ImageView.INVISIBLE);
            });
        }
    }

    /**
     * converts mime types to file extensions
     * @param mime input mime type
     * @return output file extension
     */
    private static String mime2fileext(String mime){
        // lowercase it
        String lower = mime.toLowerCase();
        String out;
        switch (lower){
            case "image/jpeg" -> out = ".jpg";
            case "image/png" -> out = ".png";
            case "image/webp" -> out = ".webp";
            default -> throw new RuntimeException("Unknown image type provided!");
        }
        return out;
    }

    public static void copyBackgroundToStore(Context ctx, InputStream in, String mime){
        // get a grip on the folder itself
        File h = new File(ctx.getFilesDir(), foldname);
        // get list of files
        File[] list = h.listFiles();
        int number = list.length;
        String ext = mime2fileext(mime);
        // create a new file
        File dest = new File(h, base_name + number + ext);
        try {
            FileOutputStream out = new FileOutputStream(dest);
            in.transferTo(out);
            // cleanup
            out.close();
        } catch (IOException e){
            fopUtils.displayErrorToastCtx("Error copying new background: " + e.getMessage(), ctx);
            return;
        }
        // now, we update the config with this new file
        fopUtils.fconfig.setBgname(dest.getName());
        fopUtils.fconfig.save(ctx);
    }
}
