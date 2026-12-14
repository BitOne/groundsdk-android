/*
 * Core class for the WifiRegulation peripheral.
 */

package com.parrot.drone.groundsdk.internal.device.peripheral;

import androidx.annotation.NonNull;

import com.parrot.drone.groundsdk.device.peripheral.Peripheral;
import com.parrot.drone.groundsdk.device.peripheral.WifiRegulation;
import com.parrot.drone.groundsdk.internal.component.ComponentDescriptor;
import com.parrot.drone.groundsdk.internal.component.ComponentStore;
import com.parrot.drone.groundsdk.internal.component.SingletonComponentCore;

import java.util.Locale;

/** Core class for the WifiRegulation peripheral. */
public class WifiRegulationCore extends SingletonComponentCore implements WifiRegulation {

    /** Description of WifiRegulation. */
    private static final ComponentDescriptor<Peripheral, WifiRegulation> DESC =
            ComponentDescriptor.of(WifiRegulation.class);

    /** Engine-specific backend. */
    public interface Backend {

        boolean setCountry(@NonNull String code);

        boolean setAutomatic(boolean automatic);

        boolean setOutdoor(boolean outdoor);
    }

    @NonNull
    private final Backend mBackend;

    @NonNull
    private String mCountry = "";

    private boolean mAutomatic;

    private boolean mOutdoor;

    public WifiRegulationCore(@NonNull ComponentStore<Peripheral> peripheralStore, @NonNull Backend backend) {
        super(DESC, peripheralStore);
        mBackend = backend;
    }

    @NonNull
    @Override
    public String getCountry() {
        return mCountry;
    }

    @Override
    public boolean isAutomatic() {
        return mAutomatic;
    }

    @Override
    public boolean isOutdoor() {
        return mOutdoor;
    }

    @Override
    public boolean setCountry(@NonNull String code) {
        String c = code.trim().toUpperCase(Locale.ROOT);
        if (!c.matches("[A-Z]{2}")) {
            return false;
        }
        return mBackend.setCountry(c);
    }

    @Override
    public boolean setAutomatic(boolean automatic) {
        return mBackend.setAutomatic(automatic);
    }

    @Override
    public boolean setOutdoor(boolean outdoor) {
        return mBackend.setOutdoor(outdoor);
    }

    @NonNull
    public WifiRegulationCore updateCountry(@NonNull String code) {
        if (!mCountry.equals(code)) {
            mCountry = code;
            mChanged = true;
        }
        return this;
    }

    @NonNull
    public WifiRegulationCore updateAutomatic(boolean automatic) {
        if (mAutomatic != automatic) {
            mAutomatic = automatic;
            mChanged = true;
        }
        return this;
    }

    @NonNull
    public WifiRegulationCore updateOutdoor(boolean outdoor) {
        if (mOutdoor != outdoor) {
            mOutdoor = outdoor;
            mChanged = true;
        }
        return this;
    }
}
