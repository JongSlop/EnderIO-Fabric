package com.enderio.api.transfer;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Fluids are stored in droplets (Fabric's unit, 81000 per bucket) but shown to players, and written in configs and
 * recipes, in millibuckets. Every conversion goes through here.
 */
public final class FluidUnits {
    public static final long DROPLETS_PER_MB = 81;
    public static final long BUCKET = 81_000;

    private static final ThreadLocal<DecimalFormat> FORMAT = ThreadLocal.withInitial(
        () -> new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.ROOT)));

    private FluidUnits() {
    }

    /**
     * Millibuckets (as written in configs and recipes) to droplets.
     */
    public static long fromMb(long mb) {
        return mb * DROPLETS_PER_MB;
    }

    /**
     * Droplets to whole millibuckets, rounded down.
     */
    public static long toMb(long droplets) {
        return droplets / DROPLETS_PER_MB;
    }

    /**
     * Droplets as a millibucket number for display: integers for whole mB, up to 2 decimals otherwise.
     * Never shows 0 for a non-zero amount.
     */
    public static String formatMb(long droplets) {
        if (droplets == 0) {
            return "0";
        }
        double mb = droplets / (double) DROPLETS_PER_MB;
        // One droplet is ~0.012 mB, so 2 decimals never truncate a non-zero amount to 0.
        // Truncate rather than round so a nearly-full amount never displays as full.
        double truncated = Math.floor(mb * 100) / 100;
        return FORMAT.get().format(truncated);
    }
}
