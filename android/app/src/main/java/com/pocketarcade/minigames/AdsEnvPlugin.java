package com.pocketarcade.minigames;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Small bridge so the web layer knows if this is a debug build and can start App Open ads. */
@CapacitorPlugin(name = "PAEnv")
public class AdsEnvPlugin extends Plugin {

    @PluginMethod
    public void info(PluginCall call) {
        JSObject res = new JSObject();
        res.put("debug", PocketArcadeApp.isDebuggable(getContext()));
        call.resolve(res);
    }

    @PluginMethod
    public void appOpenReady(PluginCall call) {
        ((PocketArcadeApp) getContext().getApplicationContext()).enableAppOpen();
        call.resolve();
    }
}
