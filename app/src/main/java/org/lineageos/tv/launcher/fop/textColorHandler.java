package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.graphics.BlendMode;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import kotlin.Pair;
import org.lineageos.tv.launcher.adapter.TvAdapter;
import org.lineageos.tv.launcher.model.MainRowItem;

import java.util.List;

public class textColorHandler {

    private static final int default_white = 0xFFFFFFFF;
    private static final int default_black = 0xFF000000;
    // FIXME: test color made to be as annoying as possible
    //          maybe remove later
    private static final int test_color = 0xFFf52891;
    // todo: support custom colors as well
    public static void updateTextColors(Activity act, TextView view){
        // TODO: choose what color to use based on settings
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
        // pretty much just update it, assuming we're allowed to do this outside the UI thread, anyway
        useUIThread(ctx, () -> {
            view.setTextColor(getColor());
        });
    }

    /**
     * returns the color that is configured.
     * saves me having to write this save code in like 9 billion other places later
     * each time we need the color for something
     * @return the configured color for this object
     */
    private static int getColor(){
        // TODO: this will actually read the configuration for
        //      what color to actually use, eventually
        return test_color;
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
}
