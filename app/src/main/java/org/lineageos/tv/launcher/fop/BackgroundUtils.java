package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;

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
                if (fopUtils.fconfig.getBgname().equals("none")){
                    // they do not have a custom wallpaper set, don't even bother
                    act.runOnUiThread(() -> {
                        wallpaper.setVisibility(ImageView.INVISIBLE);
                    });
                    return;
                }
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
            act.runOnUiThread(() -> {
                wallpaper.setImageBitmap(img);
                wallpaper.setScaleType(getScaler());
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

    // used for scale type options n stuff
    public static final String[] scale_types = new String[]{
            "Center",
            "Center Crop",
            "Center Inside",
            "Fit Center",
            "Fit End",
            "Fit Start",
            "Stretch"
    };
    private static ImageView.ScaleType getScaler(){
        ImageView.ScaleType type;
        switch (fopUtils.fconfig.getScaletype()){
            case 0 -> type = ImageView.ScaleType.CENTER;
            case 1 -> type = ImageView.ScaleType.CENTER_CROP;
            case 2 -> type = ImageView.ScaleType.CENTER_INSIDE;
            case 3 -> type = ImageView.ScaleType.FIT_CENTER;
            case 4 -> type = ImageView.ScaleType.FIT_END;
            case 5 -> type = ImageView.ScaleType.FIT_START;
            case 6 -> type = ImageView.ScaleType.FIT_XY;
            // fallback; center_crop is a good choice
            default -> type = ImageView.ScaleType.CENTER_CROP;
        }
        return type;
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
            case "image/bmp" -> out = ".bmp";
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

    /**
     * gets a list of filenames of installed wallpapers
     * @param ctx context
     * @return array of strings
     */
    public static String[] getListOfWallpapers(Context ctx){
        // get handle on the folder
        File h = new File(ctx.getFilesDir(), foldname);
        ArrayList<String> names = new ArrayList<>();
        for (File f : h.listFiles()){
            String g = f.getName();
            names.add(g);
        }
        if (names.isEmpty()){
            // add fallback to make sure nothing crashes
            names.add("none");
        }
        // return that list
        return names.toArray(new String[0]);
    }
}
