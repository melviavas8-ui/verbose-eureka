package daamky.ua.api.settings.impl;

import daamky.gui.GuiStyle;

/** Appearance "Glass" switch for the Darklayer ClickGUI and HUD. Stored in system/gui.daamky. */
public final class GuiGlassSetting extends BooleanSetting {
    public GuiGlassSetting() {
        super("Glass", "Blurred glass panels for the Darklayer ClickGUI and HUD.", GuiStyle.glass());
        this.addListener((setting, oldValue, newValue) -> GuiStyle.setGlass(Boolean.TRUE.equals(newValue)));
    }

    @Override
    public boolean isPersistent() {
        return false;
    }
}
