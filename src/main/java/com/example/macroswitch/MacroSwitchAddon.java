package com.example.macroswitch;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class MacroSwitchAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("Macros");

    @Override
    public void onInitialize() {
        for (int i = 1; i <= 5; i++) Modules.get().add(new MacroBlocker(i));
                Modules.get().add(new XbowCart());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.example.macroswitch";
    }
}
