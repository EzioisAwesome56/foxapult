package org.lineageos.tv.launcher.fop;

import android.content.Context;
import android.util.Log;
import org.lineageos.tv.launcher.MainActivity;

import java.io.*;
import java.util.List;

public class fopConfig {
    // static strings for use in code
    private static final String filename = "foxconf.fcf";

    // header to be used at the top of the config file format
    private static final String header = "[fopconf]";
    // sections in the config file
    private static final String colortxt = "txtcol";
    private static final String colorusetxt = "coloruse";
    private static final String colorentxt = "colorenable";
    private static final String bgprovtxt = "bgprov";
    private static final String bgnametxt = "bgname";
    private static final String bgusetxt = "bguse";
    private static final String scaletxt = "scale";

    // options in the fop config
    /**
     * 0 -> no custom text colors
     * 1 -> enable custom text colors
     */
    private int coloren;
    private int color;
    /**
     * 0 -> do not use custom text color
     * 1 -> use custom text color
     * 2 -> use annoying test color
     * 3 -> white
     * 4 -> black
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
    /**
     * 0 -> center
     * 1 -> center crop
     * 2 -> center inside
     * 3 -> fit center
     * 4 -> fit end
     * 5 -> fit start
     * 6 -> fit xy
     */
    private int scaletype;

    public fopConfig(List<String> lines){
        // for each line, split by = and set values
        for (String s : lines){
            if (s.equals(header)) continue;
            String[] cont = s.split("=");
            switch (cont[0]){
                case colortxt -> this.color = Integer.parseInt(cont[1]);
                case colorusetxt -> this.coloruse = Integer.parseInt(cont[1]);
                case bgprovtxt -> this.bgprov = Integer.parseInt(cont[1]);
                case bgnametxt -> this.bgname = cont[1];
                case bgusetxt -> this.bguse = Integer.parseInt(cont[1]);
                case scaletxt -> this.scaletype = Integer.parseInt(cont[1]);
                case colorentxt -> this.coloren = Integer.parseInt(cont[1]);
                default -> Log.d("FopConfig Parser", "warn: unknown key in config: " + cont[0]);
            }
        }
    }
    public fopConfig(){
        // generate a blank config
        this.color = 0xFFcdf180;
        this.coloruse = 3;
        this.bgprov = 0;
        this.bgname = "egg";
        this.bguse = 0;
        this.scaletype = 1;
        this.coloren = 0;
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
        b.append(colortxt).append("=").append(this.color).append("\n");
        b.append(colorusetxt).append("=").append(this.coloruse).append("\n");
        b.append(bgprovtxt).append("=").append(this.bgprov).append("\n");
        b.append(bgnametxt).append("=").append(this.bgname).append("\n");
        b.append(bgusetxt).append("=").append(this.bguse).append("\n");
        b.append(scaletxt).append("=").append(this.scaletype).append("\n");
        b.append(colorentxt).append("=").append(this.coloren).append("\n");
        // barf it into string
        String oof = b.toString();
        // open the file and then write to it
        try {
            FileOutputStream fstream = new FileOutputStream(h, false);
            OutputStreamWriter write = new OutputStreamWriter(fstream);
            write.write(oof);
            // clean up
            write.flush();
            write.close();
            fstream.close();
        } catch (Exception e) {
            throw new RuntimeException("Error while trying to save", e);
        }
    }

    public static fopConfig loadConfiguration(Context ctx) throws IOException {
        fopConfig fop;
        File h = new File(ctx.getFilesDir(), filename);
        if (!(h.exists())){
            // make a blank config file
            fop = new fopConfig();
            fop.save(ctx);
        } else {
            // get input stream of file
            FileInputStream fstream = new FileInputStream(h);
            // read that shit in
            List<String> content = fopUtils.inputstreamToStringList(fstream);
            fstream.close();
            // get the config from that
            fop = new fopConfig(content);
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
    public int getScaletype() {
        return this.scaletype;
    }
    public void setScaletype(int scaletype) {
        this.scaletype = scaletype;
    }
    public int getColoren() {
        return this.coloren;
    }
    public void setColoren(int coloren) {
        this.coloren = coloren;
    }
}
