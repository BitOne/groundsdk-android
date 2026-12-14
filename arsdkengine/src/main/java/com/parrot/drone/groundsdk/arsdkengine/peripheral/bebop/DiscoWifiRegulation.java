/*
 * The Disco's Wi-Fi country and outdoor setting as the
 * WifiRegulation peripheral.
 */

package com.parrot.drone.groundsdk.arsdkengine.peripheral.bebop;

import androidx.annotation.NonNull;

import com.parrot.drone.groundsdk.arsdkengine.devicecontroller.DroneController;
import com.parrot.drone.groundsdk.arsdkengine.peripheral.DronePeripheralController;
import com.parrot.drone.groundsdk.device.Drone;
import com.parrot.drone.groundsdk.internal.device.peripheral.WifiRegulationCore;
import com.parrot.drone.sdkcore.arsdk.ArsdkFeatureCommon;
import com.parrot.drone.sdkcore.arsdk.command.ArsdkCommand;

/**
 * WifiRegulation peripheral controller for the Disco: {@code Common.Settings.Country},
 * {@code AutoCountry} and {@code Common.WifiSettings.OutdoorSetting}, which the Disco's
 * flight program handles (firmware 1.7.1).
 */
public final class DiscoWifiRegulation extends DronePeripheralController {

    @NonNull
    private final WifiRegulationCore mRegulation;

    public DiscoWifiRegulation(@NonNull DroneController droneController) {
        super(droneController);
        mRegulation = new WifiRegulationCore(mComponentStore, new WifiRegulationCore.Backend() {

            @Override
            public boolean setCountry(@NonNull String code) {
                return sendCommand(ArsdkFeatureCommon.Settings.encodeAutoCountry(0))
                       && sendCommand(ArsdkFeatureCommon.Settings.encodeCountry(code));
            }

            @Override
            public boolean setAutomatic(boolean automatic) {
                return sendCommand(ArsdkFeatureCommon.Settings.encodeAutoCountry(automatic ? 1 : 0));
            }

            @Override
            public boolean setOutdoor(boolean outdoor) {
                return sendCommand(ArsdkFeatureCommon.WifiSettings.encodeOutdoorSetting(outdoor ? 1 : 0));
            }
        });
    }

    @Override
    public void onConnected() {
        if (mDeviceController.getDevice().getModel() == Drone.Model.DISCO) {
            mRegulation.publish();
        }
    }

    @Override
    public void onDisconnected() {
        mRegulation.unpublish();
    }

    @Override
    public void onCommandReceived(@NonNull ArsdkCommand command) {
        int feature = command.getFeatureId();
        if (feature == ArsdkFeatureCommon.SettingsState.UID) {
            ArsdkFeatureCommon.SettingsState.decode(command, mSettingsCallback);
        } else if (feature == ArsdkFeatureCommon.WifiSettingsState.UID) {
            ArsdkFeatureCommon.WifiSettingsState.decode(command, mWifiCallback);
        }
    }

    private final ArsdkFeatureCommon.SettingsState.Callback mSettingsCallback =
            new ArsdkFeatureCommon.SettingsState.Callback() {

                @Override
                public void onCountryChanged(String code) {
                    mRegulation.updateCountry(code == null ? "" : code).notifyUpdated();
                }

                @Override
                public void onAutoCountryChanged(int automatic) {
                    mRegulation.updateAutomatic(automatic != 0).notifyUpdated();
                }
            };

    private final ArsdkFeatureCommon.WifiSettingsState.Callback mWifiCallback =
            new ArsdkFeatureCommon.WifiSettingsState.Callback() {

                @Override
                public void onOutdoorSettingsChanged(int outdoor) {
                    mRegulation.updateOutdoor(outdoor != 0).notifyUpdated();
                }
            };
}
