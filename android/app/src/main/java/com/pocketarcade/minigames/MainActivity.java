package com.pocketarcade.minigames;

import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(AdsEnvPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
