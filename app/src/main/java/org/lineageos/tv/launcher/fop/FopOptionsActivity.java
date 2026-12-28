package org.lineageos.tv.launcher.fop;

import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import org.lineageos.tv.launcher.MainActivity;
import org.lineageos.tv.launcher.ModalActivity;
import org.lineageos.tv.launcher.R;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class FopOptionsActivity extends ModalActivity {

    // variables to hold the controls we need access to.
    private MaterialSwitch enableWall;
    private MaterialButton importWall;
    private MaterialButton saveSettings;
    private MaterialSwitch defaultWall;
    private Spinner wallpaperList;
    private Spinner scaleList;

    // variables to hold access to anything else we might need
    private ArrayAdapter<String> walls;


    public FopOptionsActivity(){
        super(R.layout.fopoptions);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fopoptions);
        // find our shit
        this.enableWall = findViewById(R.id.enableWall);
        this.importWall = findViewById(R.id.importWall);
        this.saveSettings = findViewById(R.id.saveSettings);
        this.defaultWall = findViewById(R.id.defaultWall);
        this.wallpaperList = findViewById(R.id.wallpaperList);
        this.scaleList = findViewById(R.id.scaleType);

        fopConfig cfg = fopUtils.fconfig;
        // set controls to the options they are currently saved as
        this.enableWall.setChecked(cfg.getBguse() == 1);
        this.defaultWall.setChecked(cfg.getBgprov() == 0);
        // setup the spinners
        String[] wallpapers = BackgroundUtils.getListOfWallpapers(this.getBaseContext());
        this.walls = new ArrayAdapter<>(this, R.layout.spinner_list, wallpapers);
        this.walls.setDropDownViewResource(R.layout.spinner_list);
        this.wallpaperList.setAdapter(this.walls);
        int cur = Arrays.asList(wallpapers).indexOf(cfg.getBgname());
        // bounds checking
        if (cur < 0) cur = 0;
        this.wallpaperList.setSelection(cur);
        ArrayAdapter<String> scales = new ArrayAdapter<>(this, R.layout.spinner_list, BackgroundUtils.scale_types);
        scales.setDropDownViewResource(R.layout.spinner_list);
        this.scaleList.setAdapter(scales);
        this.scaleList.setSelection(cfg.getScaletype());

        // register on click handlers
        this.importWall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent munch = new Intent();
                String[] types = new String[]{"image/jpeg", "image/png", "image/webp", "image/bmp"};
                munch.setType("image/*");
                munch.putExtra(Intent.EXTRA_MIME_TYPES, types);
                munch.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(munch, "Select Picture"), SELECT_IMAGE);
            }
        });
        this.saveSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // update all values in the configuration file
                int enableBg;
                if (enableWall.isChecked()){
                    enableBg = 1;
                } else {
                    enableBg = 0;
                }
                fopUtils.fconfig.setBguse(enableBg);
                fopUtils.fconfig.setBgprov(defaultWall.isChecked() ? 0 : 1);
                fopUtils.fconfig.setScaletype(scaleList.getSelectedItemPosition());
                // HOTFIX: starting with an empty list of wallpapers, importing one, then saving will fail until
                // saved again. this addresses that by making sure the String[] is not stale
                String[] giantaugh = BackgroundUtils.getListOfWallpapers(getApplicationContext());
                fopUtils.fconfig.setBgname(giantaugh[wallpaperList.getSelectedItemPosition()]);
                // TODO: implement and save the rest of the options
                fopUtils.fconfig.save(getBaseContext());
                Intent update = new Intent(getApplicationContext(), MainActivity.class);
                update.putExtra("bruh", 1);
                startActivity(update);
                finish();
            }
        });
    }

    private void updateWallpaperList(){
        String[] barf = BackgroundUtils.getListOfWallpapers(this.getApplicationContext());
        this.walls = new ArrayAdapter<>(this, R.layout.spinner_list, barf);
        this.walls.setDropDownViewResource(R.layout.spinner_list);
        this.wallpaperList.setAdapter(this.walls);
        // reset the selection to 0
        this.wallpaperList.setSelection(0);
        this.wallpaperList.invalidate();
    }

    private static final int SELECT_IMAGE = 1;

    @Override
    public void onActivityResult(int reqcode, int rescode, Intent data){
        super.onActivityResult(reqcode, rescode, data);
        // check if the code is ok
        if (rescode == RESULT_OK){
            // check the code
            if (reqcode == SELECT_IMAGE){
                Uri dank = data.getData();
                // prepare to copy the file
                try {
                    String mimetype = this.getContentResolver().getType(dank);
                    InputStream in = this.getContentResolver().openInputStream(dank);
                    BackgroundUtils.copyBackgroundToStore(this, in, mimetype);
                    // clean up
                    in.close();
                    // update list of wallpapers
                    this.updateWallpaperList();
                } catch (IOException e){
                    Toast.makeText(this, "Error trying to open InputStream: " +e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        }
    }



    /**
     * Android TV doesn't seem to have the greatest support for picking files
     * So as a fallback, we will program our own custom file picker that is just for media
     * @return
     */
    private String TVPickPhoto(){
        String[] proj = new String[]{MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.SIZE, MediaStore.Images.Media.DATE_MODIFIED};
        String sel = MediaStore.Images.Media.SIZE + " > ?";
        String[] args = new String[]{"1"};
        String sort = MediaStore.Images.Media.DATE_MODIFIED + " DESC";
        Cursor munch = getContentResolver().query(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL), proj, sel, args, sort);
        int idcol = munch.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
        while (munch.moveToNext()){
            Uri h = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, munch.getLong(idcol));
            System.out.println("gamer grime");
        }
        return "Gamer Grime";
    }
}