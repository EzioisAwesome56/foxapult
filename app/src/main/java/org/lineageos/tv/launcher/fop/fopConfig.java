package org.lineageos.tv.launcher.fop;

import android.content.Context;

import java.io.File;
import java.util.List;

public class fopConfig {
    // static strings for use in code
    private static final String filename = "foxconf.fcf";

    // header to be used at the top of the config file format
    private static final String header = "[fopconf]";
    // sections in the config file
    private static final String colortxt = "txtcol";
    private static final String colorusetxt = "coloruse";
    private static final String bgprovtxt = "bgprov";
    private static final String bgnametxt = "bgname";
    private static final String bgusetxt = "bguse";

    // options in the fop config
    private int color;
    /**
     * 0 -> do not use custom text color
     * 1 -> use custom text color
     */
    private int coloruse;
    /**
     * 0 -> built in wallpaper
     * 1 -> user provided wallpaper
     */
    private int bgprov;
    private String bgname;
    /**
     * 0 -> do not use wallpaper
     * 1 -> use wallpaper
     */
    private int bguse;

    public fopConfig(List<String> lines){
        // TODO: read our config file
    }
    public fopConfig(){
        // generate a blank config
        this.color = 0xFFcdf180;
        this.coloruse = 0;
        this.bgprov = 0;
        this.bgname = "egg";
        this.bguse = 1;
    }

    // saves config to disk
    public void save(Context ctx){
        File h = new File(ctx.getFilesDir(), filename);
        try {
            if (!h.exists()) h.createNewFile();
        } catch (Exception e) {
            throw new RuntimeException("Error while trying to save file", e);
        }
        // make new stringbuilder
        StringBuilder b = new StringBuilder();
        b.append(header).append("\n");
        b.append(colortxt).append("=").append(color).append("\n");
        b.append(colorusetxt).append("=").append(coloruse).append("\n");
        b.append(bgprovtxt).append("=").append(bgprov).append("\n");
        b.append(bgnametxt).append("=").append(bgname).append("\n");
        b.append(bgusetxt).append("=").append(bguse).append("\n");
        // barf it into string
        String oof = b.toString();
        // TODO: actually save this to disk
    }

    public static fopConfig loadConfiguration(Context ctx){
        fopConfig fop;
        File h = new File(ctx.getFilesDir(), filename);
        if (!(h.exists())){
            // make a blank config file
            fop = new fopConfig();
            fop.save(ctx);
        } else {
            // TODO: get list of strings to then use to load config with
            fop = null;
        }
        return fop;
    }

    // getters and setters for each of the provided configuration options.
    public int getColor() {
        return this.color;
    }
    public void setColor(int color) {
        this.color = color;
    }
    public int getColoruse() {
        return this.coloruse;
    }
    public void setColoruse(int coloruse) {
        this.coloruse = coloruse;
    }
    public int getBgprov() {
        return this.bgprov;
    }
    public void setBgprov(int bgprov) {
        this.bgprov = bgprov;
    }
    public String getBgname() {
        return this.bgname;
    }
    public void setBgname(String bgname) {
        this.bgname = bgname;
    }

    public int getBguse() {
        return this.bguse;
    }
    public void setBguse(int bguse) {
        this.bguse = bguse;
    }
}
