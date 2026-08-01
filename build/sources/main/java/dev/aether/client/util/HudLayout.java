package dev.aether.client.util;

import java.util.ArrayList;
import java.util.List;

/** Holds every draggable HUD component so the HUD editor can move them. */
public class HudLayout {

    public static final HudLayout INSTANCE = new HudLayout();

    public final HudElement arrayList = new HudElement("ArrayList", "ArrayList", 0, 2, true);
    public final HudElement info = new HudElement("FPS / Coords", "FPS", 3, 2, false);
    public final HudElement keystrokes = new HudElement("Keystrokes", "Keystrokes", 4, 120, false);
    public final HudElement cps = new HudElement("CPS", "CPS", 4, 100, false);
    public final HudElement watermark = new HudElement("Watermark", "Watermark", 3, 40, false);
    public final HudElement clock = new HudElement("Clock", "Clock", 3, 52, false);

    private final List<HudElement> elements = new ArrayList<HudElement>();

    private HudLayout() {
        this.elements.add(this.arrayList);
        this.elements.add(this.info);
        this.elements.add(this.keystrokes);
        this.elements.add(this.cps);
        this.elements.add(this.watermark);
        this.elements.add(this.clock);
    }

    public List<HudElement> getElements() {
        return this.elements;
    }
}
