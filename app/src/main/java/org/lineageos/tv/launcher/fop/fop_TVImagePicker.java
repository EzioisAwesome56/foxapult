package org.lineageos.tv.launcher.fop;

import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Size;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.lineageos.tv.launcher.R;
import org.lineageos.tv.launcher.fop.adapter.TVPhotoAdapter;
import org.lineageos.tv.launcher.fop.interfaces.fopListViewClick;
import org.lineageos.tv.launcher.fop.objects.TVThumbnail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class fop_TVImagePicker extends AppCompatActivity {

    /**
     * Android TV doesn't seem to have the greatest support for picking files
     * So as a fallback, we will program our own custom file picker that is just for media
     */
    public fop_TVImagePicker(){
        super(R.layout.activity_fop_tvimage_picker);
    }

    private RecyclerView theList;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fop_tvimage_picker);
        // init
        this.theList = findViewById(R.id.thumbList);
        // get list of thumbnails
        List<TVThumbnail> donk = this.getThumbnails();
        // setup the views
        GridLayoutManager grid = new GridLayoutManager(getBaseContext(), doColumnMath(getWindowManager()));
        this.theList.setLayoutManager(grid);
        // feed it data
        TVPhotoAdapter shit = new TVPhotoAdapter(donk);
        // we also need to setup the click listener here
        shit.setClickListener(new fopListViewClick() {
            @Override
            public void onItemClick(View v, int pos) {
                // sanity checking
                if (!(v instanceof ImageView)){
                    fopUtils.displayErrorToastCtx("Error: selected object is invalid", getBaseContext());
                    return;
                }
                // otherwise, get a hold of the actual item from the list
                TVThumbnail picked = donk.get(pos);
                // setup an intent to return back to the calling function
                Intent gaming = new Intent();
                gaming.setData(picked.getUri());
                setResult(RESULT_OK, gaming);
                finish();
            }
        });
        this.theList.setAdapter(shit);
    }

    /**
     * gets a list of the first 400 thumbnails on the device
     * if you have more then 400...why?
     * @return list of TVThumbnail objects
     */
    private List<TVThumbnail> getThumbnails(){
        // create new list to store all of these
        ArrayList<TVThumbnail> content = new ArrayList<>();
        String[] proj = new String[]{MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.SIZE, MediaStore.Images.Media.DATE_MODIFIED};
        String sel = MediaStore.Images.Media.SIZE + " > ?";
        String[] args = new String[]{"1"};
        String sort = MediaStore.Images.Media.DATE_MODIFIED + " DESC";
        Cursor munch = getContentResolver().query(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL), proj, sel, args, sort);
        int idcol = munch.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
        // resolve the thumbnail resolution
        int thumbres = this.getBaseContext().getResources().getInteger(R.integer.fox_thumbnailsize);
        while (munch.moveToNext()){
            Uri h = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, munch.getLong(idcol));
            // get thumbnail
             Bitmap img;
             try {
                 img = getContentResolver().loadThumbnail(h, new Size(thumbres, thumbres), null);
             } catch (IOException e){
                 // unsure if we should even alert the user about this?
                 // FIXME: consider and implement
                 continue;
             }
             TVThumbnail thumb = new TVThumbnail(h, img);
             // dump that shit in the list
            content.add(thumb);
            if (content.size() > 400){
                break;
            }
        }
        // clean up a little first
        munch.close();
        return content;
    }

    /**
     * finds out how many columns of images is acceptable for the target display
     * @param man
     * @return
     */
    private int doColumnMath(WindowManager man){
        // since this targets android 12 and above, we don't have to write super old code
        // to support android 7 like the last time i did this
        // based on some old VerandagalMobile code
        WindowMetrics munch = man.getCurrentWindowMetrics();
        WindowInsets in = munch.getWindowInsets();
        int left = in.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()).left;
        int right = in.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()).right;
        int width = munch.getBounds().width() - left - right;
        int dfjasd = getBaseContext().getResources().getInteger(R.integer.fox_thumbnailsize);
        return Math.floorDiv(width, dfjasd);
    }
}