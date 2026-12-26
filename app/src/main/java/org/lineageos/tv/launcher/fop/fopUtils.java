package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class fopUtils {

    public static fopConfig fconfig;

    // apparently we don't have guava in this project,
    // so we're doing this by hand i suppose
    public static List<String> inputstreamToStringList(InputStream in) throws IOException {
        InputStreamReader ir = new InputStreamReader(in);
        BufferedReader read = new BufferedReader(ir);
        ArrayList<String> b = new ArrayList<>();
        String line = null;
        while ((line = read.readLine()) != null){
            b.add(line);
        }
        // clean up
        ir.close();
        read.close();
        return b;
    }

    /**
     * I keep using toasts everywhere, so i figured it was probably time to write
     * something like this to make it easier to create a new one
     * @param text the text you wish to display
     * @param ctx Context
     */
    public static void displayErrorToastCtx(String text, Context ctx){
        Toast.makeText(ctx, text, Toast.LENGTH_LONG).show();
    }

    /**
     * same as above, just uses Activity instead of context
     * @param text message to display in the toast
     * @param atc activity
     */
    public static void displayErrorToastAct(String text, Activity atc){
        Toast.makeText(atc, text, Toast.LENGTH_LONG).show();
    }
    // init function called at application start to get settings
    public static void foxInit(Context ctx, Activity act){
        // see if the backgrounds folder exists yet, and if not, create it
        File fold = new File(ctx.getFilesDir(), BackgroundUtils.foldname);
        if (!fold.exists() || !fold.isDirectory()){
            // make it
            boolean worked = fold.mkdir();
            // gives us a convient place to put a welcome toast
            String burnt;
            if (worked){
                burnt = "Welcome to Foxapult!";
            } else {
                burnt = "Error creating background directory; you may want to reboot!";
            }
            Toast.makeText(act, burnt, Toast.LENGTH_LONG).show();
        }
        try {
            fconfig = fopConfig.loadConfiguration(ctx);
        } catch (IOException e){
            Toast.makeText(act, "Error while trying to init Foxapult: " +e.getMessage(), Toast.LENGTH_LONG).show();
            // load default settings
            fconfig = new fopConfig();
        }
    }
}
