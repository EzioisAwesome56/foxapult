package org.lineageos.tv.launcher.fop.objects;

import android.graphics.Bitmap;
import android.net.Uri;

public class TVThumbnail {
    private Bitmap img;
    private Uri uri;

    public TVThumbnail(Uri i, Bitmap b){
        this.img = b;
        this.uri = i;
    }

    public Bitmap getImg() {
        return this.img;
    }
    public Uri getUri() {
        return this.uri;
    }
}
