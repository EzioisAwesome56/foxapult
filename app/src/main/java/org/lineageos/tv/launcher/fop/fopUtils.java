package org.lineageos.tv.launcher.fop;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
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

    // init function called at application start to get settings
    public static void foxInit(Context ctx, Activity act){
        try {
            fconfig = fopConfig.loadConfiguration(ctx);
        } catch (IOException e){
            Toast.makeText(act, "Error while trying to init Foxapult: " +e.getMessage(), Toast.LENGTH_LONG).show();
            // load default settings
            fconfig = new fopConfig();
        }
    }
}
