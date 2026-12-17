package daamky.ua.api.settings.impl;

import daamky.gui.GuiStyle;

/** Appearance slider (0-100) that tunes the Darklayer glass. Stored in system/gui.daamky. */
public final class GuiGlassTuneSetting extends NumberSetting {
    private final String key;

    public GuiGlassTuneSetting(String key, String name, String description) {
        super(name, description, GuiStyle.glassValue(key), 0.0, 100.0, 1.0);
        this.key = key;
        this.addListener((setting, oldValue, newValue) -> GuiStyle.setGlassValue(this.key, newValue == null ? 0.0F : newValue.floatValue()));
    }

    @Override
    public boolean isPersistent() {
        return false;
    }
}
