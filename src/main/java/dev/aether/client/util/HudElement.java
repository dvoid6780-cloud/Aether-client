package dev.aether.client.util;

/** A draggable HUD component. Position is stored in screen (scaled) pixels. */
public class HudElement {

    private final String name;
    private final String moduleName;
    private final boolean anchorRight;

    private int x;
    private int y;
    private int width = 40;
    private int height = 10;

    public HudElement(String name, String moduleName, int x, int y, boolean anchorRight) {
        this.name = name;
        this.moduleName = moduleName;
        this.x = x;
        this.y = y;
        this.anchorRight = anchorRight;
    }

    public String getName() { return this.name; }
    public String getModuleName() { return this.moduleName; }
    public boolean isAnchorRight() { return this.anchorRight; }

    public int getX() { return this.x; }
    public int getY() { return this.y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }

    public int getWidth() { return this.width; }
    public int getHeight() { return this.height; }
    public void setSize(int width, int height) { this.width = width; this.height = height; }

    public boolean contains(int mouseX, int mouseY) {
        return mouseX >= this.x && mouseX <= this.x + this.width
                && mouseY >= this.y && mouseY <= this.y + this.height;
    }
}
