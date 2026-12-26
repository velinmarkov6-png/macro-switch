package com.example.macroswitch;

import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;

import java.util.List;

public class MacroBlocker extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<List<String>> macros = sgGeneral.add(new StringListSetting.Builder()
        .name("macros")
        .description("Names of the macros to disable. Leave empty to disable all of them.")
        .build()
    );

    public MacroBlocker(int slot) {
        super(MacroSwitchAddon.CATEGORY, "disable-macros-" + slot, "While on, the listed macros do nothing.");
    }

    private boolean blocks(String name) {
        return macros.get().isEmpty() || macros.get().stream().anyMatch(name::equalsIgnoreCase);
    }

    public static boolean isBlocked(String name) {
        for (Module module : Modules.get().getAll()) {
            if (module instanceof MacroBlocker blocker && blocker.isActive() && blocker.blocks(name)) return true;
        }
        return false;
    }
}
