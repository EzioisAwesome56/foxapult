package org.lineageos.tv.launcher.fop;

import android.os.Bundle;

import org.lineageos.tv.launcher.ModalActivity;
import org.lineageos.tv.launcher.R;

public class FopOptionsActivity extends ModalActivity {

    public FopOptionsActivity(){
        super(R.layout.fopoptions);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fopoptions);
    }
}