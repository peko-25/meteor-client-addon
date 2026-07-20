package com.peko25.meteoraddon;

import com.peko25.meteoraddon.modules.SlotRefiller;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class MeteorAddon extends MeteorAddon {
    @Override
    public void onInitialize() {
        Modules.get().add(new SlotRefiller());
    }

    @Override
    public String getPackage() {
        return "com.peko25.meteoraddon";
    }
}
