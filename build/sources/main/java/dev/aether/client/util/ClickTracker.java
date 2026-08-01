package dev.aether.client.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Rolling one second click counters used by the CPS HUD element. */
public class ClickTracker {

    private static final List<Long> LEFT = new ArrayList<Long>();
    private static final List<Long> RIGHT = new ArrayList<Long>();

    public static void addLeft() { LEFT.add(Long.valueOf(System.currentTimeMillis())); }
    public static void addRight() { RIGHT.add(Long.valueOf(System.currentTimeMillis())); }

    public static int left() { return count(LEFT); }
    public static int right() { return count(RIGHT); }

    private static int count(List<Long> list) {
        long now = System.currentTimeMillis();
        Iterator<Long> iterator = list.iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().longValue() > 1000L) {
                iterator.remove();
            }
        }
        return list.size();
    }
}
