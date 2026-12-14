/*
 * The Wi-Fi regulation of a Bebop family drone (Disco).
 */

package com.parrot.drone.groundsdk.device.peripheral;

import androidx.annotation.NonNull;

/**
 * The Wi-Fi country and environment of a Bebop family drone (the Disco).
 * They set which channels the drone may use and its transmit power limits:
 * the drone applies the regulatory domain of the country (and its outdoor
 * rules when outdoor). The Disco handles {@code Common.Settings.Country},
 * {@code Common.Settings.AutoCountry} and {@code Common.WifiSettings.OutdoorSetting},
 * not the {@code wifi} feature used by {@link WifiAccessPoint}. Changing them
 * restarts the drone's Wi-Fi.
 * <p>
 * This peripheral can be obtained from a {@code Drone} using:
 * <pre>{@code drone.getPeripheral(WifiRegulation.class)}</pre>
 */
public interface WifiRegulation extends Peripheral {

    /**
     * Gets the country in use.
     *
     * @return ISO 3166-1 alpha-2 code, empty when unknown
     */
    @NonNull
    String getCountry();

    /**
     * Tells whether the drone picks the country by itself.
     *
     * @return {@code true} when automatic
     */
    boolean isAutomatic();

    /**
     * Tells whether the outdoor rules apply.
     *
     * @return {@code true} when outdoor
     */
    boolean isOutdoor();

    /**
     * Sets a country, and stops the automatic choice.
     *
     * @param code ISO 3166-1 alpha-2 code (two letters)
     *
     * @return {@code true} if the command was sent
     */
    boolean setCountry(@NonNull String code);

    /**
     * Lets the drone pick the country by itself, or keeps the current one.
     *
     * @param automatic {@code true} for automatic
     *
     * @return {@code true} if the command was sent
     */
    boolean setAutomatic(boolean automatic);

    /**
     * Applies the outdoor or indoor rules.
     *
     * @param outdoor {@code true} for outdoor
     *
     * @return {@code true} if the command was sent
     */
    boolean setOutdoor(boolean outdoor);
}
