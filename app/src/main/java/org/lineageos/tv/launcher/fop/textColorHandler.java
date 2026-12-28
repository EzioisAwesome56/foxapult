package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class textColorHandler {

    private static final int default_white = 0xFFFFFFFF;
    private static final int default_black = 0xFF000000;
    private static final int test_color = 0xFFf52891;
    // for saving the actual real default as set by the operating system
    private static int system_default = -48;
    public static void updateTextColors(Activity act, TextView view){
        int new_color = getColor();
        if (new_color == -1) return;
        // setup the color filter for this
        PorterDuffColorFilter filter = generateFilter();
        // handle drawables, if any
        for (Drawable draw : view.getCompoundDrawables()){
            if (draw != null){
                act.runOnUiThread(() -> {
                    draw.setColorFilter(filter);
                });
            }
        }
        act.runOnUiThread(() ->{
            view.setTextColor(getColor());
        });
    }
    public static void updateTextColors(TextView view, Context ctx){
        if (system_default == -42){
            // assuming whatever view we got already has a text color set
            system_default = view.getCurrentTextColor();
        }
        int new_color = getColor();
        if (new_color == -1) return; // do nothing
        // pretty much just update it, assuming we're allowed to do this outside the UI thread, anyway
        useUIThread(ctx, () -> {
            view.setTextColor(new_color);
        });
    }

    /**
     * returns the color that is configured.
     * saves me having to write this save code in like 9 billion other places later
     * each time we need the color for something
     * @return the configured color for this object
     */
    private static int getColor(){
        if (fopUtils.fconfig.getColoren() == 0) return -1;
        int munch;
        switch (fopUtils.fconfig.getColoruse()){
            case 2 -> munch = test_color;
            case 3 -> munch = default_white;
            case 4 -> munch = default_black;
            case 1 -> munch = fopUtils.fconfig.getColor();
            default -> munch = -1;
        }
        return munch;
    }
    private static PorterDuffColorFilter generateFilter(){
        return new PorterDuffColorFilter(getColor(), PorterDuff.Mode.SRC_IN);
    }

    // iterate over every view in the group and change its textcolor
    public static void iterateViewGroup(Activity act, ViewGroup v){
        int total_items = v.getChildCount();
        for (int i = 0; i < total_items; i++){
            View tv = v.getChildAt(i);
            if (tv instanceof TextView){
                // cast and change its text color
                updateTextColors(act, (TextView) tv);
            } else if (tv instanceof ViewGroup){
                // deal with nested layouts
                iterateViewGroup(act, (ViewGroup) tv);
            } else if (tv instanceof ImageView){
                updateImageColors(act, (ImageView) tv);
            }
        }
    }

    public static void updateImageColors(Activity act, ImageView b){
        if (getColor() == -1) return;
        // get filter
        PorterDuffColorFilter filter = generateFilter();
        act.runOnUiThread(() ->{
            b.setColorFilter(filter);
        });
    }

    private static void useUIThread(Context ctx, Runnable r){
        Handler h = new Handler(ctx.getMainLooper());
        // run that shit
        h.post(r);
    }

    public static String[] getTextColors(){
        return new String[]{
                "Custom",
                "Annoying Pink",
                "White",
                "Black"
        };
    }
}
