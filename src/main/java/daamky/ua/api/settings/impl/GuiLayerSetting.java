package daamky.ua.api.settings.impl;

import daamky.gui.GuiStyle;

/** ClickGUI "Style" switch: Darklayer (one fixed GUI) or Legacy (Window / DropDown / Radial). Stored in system/gui.daamky. */
public final class GuiLayerSetting extends ModeSetting {
    public GuiLayerSetting() {
        super("Style", "Exiled: new ClickGUI and HUD. Darklayer: System ClickGUI and HUD. Legacy: the old GUIs.", false, GuiStyle.layer(), GuiStyle.LAYERS.toArray(String[]::new));
        this.addListener((setting, oldValue, newValue) -> GuiStyle.selectLayer(newValue));
    }

    @Override
    protected String normalize(String value) {
        return GuiStyle.findLayer(value);
    }

    @Override
    public boolean isPersistent() {
        return false;
    }
}
