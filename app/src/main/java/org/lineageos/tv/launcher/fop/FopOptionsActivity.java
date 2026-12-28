package org.lineageos.tv.launcher.fop;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import org.lineageos.tv.launcher.MainActivity;
import org.lineageos.tv.launcher.ModalActivity;
import org.lineageos.tv.launcher.R;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

public class FopOptionsActivity extends ModalActivity {

    // variables to hold the controls we need access to.
    private MaterialSwitch enableWall;
    private MaterialButton importWall;
    private MaterialButton saveSettings;
    private MaterialButton importWallTv;
    private MaterialButton infoButton;
    private MaterialButton colorPreview;
    private MaterialSwitch defaultWall;
    private MaterialSwitch customTextColor;
    private Spinner wallpaperList;
    private Spinner scaleList;
    private Spinner textColorList;
    private SeekBar blueBar;
    private SeekBar redBar;
    private SeekBar greenBar;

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
        this.importWallTv = findViewById(R.id.startTvPicker);
        this.blueBar = findViewById(R.id.blueSlide);
        this.customTextColor = findViewById(R.id.custTextColor);
        this.textColorList = findViewById(R.id.textColors);
        this.redBar = findViewById(R.id.redSlide);
        this.greenBar = findViewById(R.id.greenSlide);
        this.colorPreview = findViewById(R.id.colorPreview);
        this.infoButton = findViewById(R.id.infoButton);

        fopConfig cfg = fopUtils.fconfig;
        // set controls to the options they are currently saved as
        this.enableWall.setChecked(cfg.getBguse() == 1);
        this.defaultWall.setChecked(cfg.getBgprov() == 0);
        this.customTextColor.setChecked(cfg.getColoren() == 1);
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
        String[] colors = textColorHandler.getTextColors();
        ArrayAdapter<String> coladapter = new ArrayAdapter<>(this, R.layout.spinner_list, colors);
        coladapter.setDropDownViewResource(R.layout.spinner_list);
        this.textColorList.setAdapter(coladapter);
        this.textColorList.setSelection(cfg.getColoruse() - 1);
        // get the colors as ints from everything
        int base_color = cfg.getColor();
        int red = Color.red(base_color);
        int green = Color.green(base_color);
        int blue = Color.blue(base_color);
        this.redBar.setProgress(red);
        this.blueBar.setProgress(blue);
        this.greenBar.setProgress(green);
        SeekBar.OnSeekBarChangeListener junk = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateColorPreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // do nothing, we don't care
                return;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // we also don't care
                return;
            }
        };
        this.redBar.setOnSeekBarChangeListener(junk);
        this.blueBar.setOnSeekBarChangeListener(junk);
        this.greenBar.setOnSeekBarChangeListener(junk);
        // update the color preview also
        this.updateColorPreview();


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
        this.importWallTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runTvPhotopicker();
            }
        });
        this.saveSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // update all values in the configuration file
                fopUtils.fconfig.setBguse(enableWall.isChecked() ? 1 : 0);
                fopUtils.fconfig.setBgprov(defaultWall.isChecked() ? 0 : 1);
                fopUtils.fconfig.setScaletype(scaleList.getSelectedItemPosition());
                fopUtils.fconfig.setColoren(customTextColor.isChecked() ? 1 : 0);
                // HOTFIX: starting with an empty list of wallpapers, importing one, then saving will fail until
                // saved again. this addresses that by making sure the String[] is not stale
                String[] giantaugh = BackgroundUtils.getListOfWallpapers(getApplicationContext());
                fopUtils.fconfig.setBgname(giantaugh[wallpaperList.getSelectedItemPosition()]);
                fopUtils.fconfig.setColoruse(textColorList.getSelectedItemPosition() + 1);
                fopUtils.fconfig.setColor(makeARGBint());
                // TODO: implement and save the rest of the options
                fopUtils.fconfig.save(getBaseContext());
                Intent update = new Intent(getApplicationContext(), MainActivity.class);
                update.putExtra("bruh", 1);
                startActivity(update);
                finish();
            }
        });
        this.infoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // load text file
                    String content;
                    InputStream str = getBaseContext().getAssets().open("credits.txt");
                    List<String> donk = fopUtils.inputstreamToStringList(str);
                    StringBuilder b = new StringBuilder();
                    for (String jelly : donk){
                        b.append(jelly).append("\n");
                    }
                    // cleanup
                    str.close();
                    content = b.toString();
                    runOnUiThread(() -> {
                        AlertDialog.Builder munch = new AlertDialog.Builder(FopOptionsActivity.this);
                        munch.setMessage(content);
                        munch.setTitle("Credits and License");
                        munch.setCancelable(true);
                        munch.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        });
                        // show the thing
                        AlertDialog crack = munch.create();
                        crack.show();
                    });
                } catch (IOException e){
                    fopUtils.displayErrorToastCtx("Error trying to load credits.txt", getApplicationContext());
                }
            }
        });
    }

    private void runTvPhotopicker(){
        if (ContextCompat.checkSelfPermission(getBaseContext(), Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED){
            // just do it
            Intent munch = new Intent(getApplicationContext(), fop_TVImagePicker.class);
            startActivityForResult(munch, SELECT_IMAGE);
        } else {
            // dangit we dont have the permissions we need, time to fix that
            requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 2);
        }
    }

    private void updateColorPreview(){
        int color = this.makeARGBint();
        // update the preview with this new slop color
        this.colorPreview.setBackgroundColor(color);
    }
    private int makeARGBint(){
        // alpha sucks so we ignore it
        String alpha = "FF";
        String red = Integer.toHexString(this.redBar.getProgress());
        String blue = Integer.toHexString(this.blueBar.getProgress());
        String green = Integer.toHexString(this.greenBar.getProgress());
        // combine into ARGB
        String argb = alpha + red + green + blue;
        return HexFormat.fromHexDigits(argb);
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
}