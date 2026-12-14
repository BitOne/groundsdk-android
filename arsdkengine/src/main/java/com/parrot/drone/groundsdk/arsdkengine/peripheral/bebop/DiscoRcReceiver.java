/*
 * The Disco's RC receiver (ARSDK Rc feature) as the RcReceiver
 * peripheral.
 */

package com.parrot.drone.groundsdk.arsdkengine.peripheral.bebop;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.parrot.drone.groundsdk.arsdkengine.devicecontroller.DroneController;
import com.parrot.drone.groundsdk.arsdkengine.peripheral.DronePeripheralController;
import com.parrot.drone.groundsdk.device.Drone;
import com.parrot.drone.groundsdk.device.peripheral.RcReceiver;
import com.parrot.drone.groundsdk.internal.device.peripheral.RcReceiverCore;
import com.parrot.drone.sdkcore.arsdk.ArsdkFeatureRc;
import com.parrot.drone.sdkcore.arsdk.command.ArsdkCommand;

import java.util.EnumSet;
import java.util.Set;

/** RcReceiver peripheral controller for the Disco. */
public final class DiscoRcReceiver extends DronePeripheralController {

    /** First item of a list (ARSDK generic list flags, bit 0). */
    private static final int LIST_FIRST = 1;

    /** Last item of a list (bit 1). */
    private static final int LIST_LAST = 2;

    @NonNull
    private final RcReceiverCore mRc;

    public DiscoRcReceiver(@NonNull DroneController droneController) {
        super(droneController);
        mRc = new RcReceiverCore(mComponentStore, mBackend);
    }

    @Override
    public void onConnected() {
        if (mDeviceController.getDevice().getModel() == Drone.Model.DISCO) {
            mRc.publish();
        }
    }

    @Override
    public void onDisconnected() {
        mRc.updateMonitoring(false);
        mRc.unpublish();
    }

    @Override
    public void onCommandReceived(@NonNull ArsdkCommand command) {
        if (command.getFeatureId() == ArsdkFeatureRc.UID) {
            ArsdkFeatureRc.decode(command, mCallback);
        }
    }

    @Nullable
    private static RcReceiver.Action action(@Nullable ArsdkFeatureRc.ChannelAction a) {
        if (a == null || a == ArsdkFeatureRc.ChannelAction.INVALID) return null;
        try {
            return RcReceiver.Action.valueOf(a.name());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Nullable
    private static RcReceiver.ChannelType type(@Nullable ArsdkFeatureRc.ChannelType t) {
        if (t == null || t == ArsdkFeatureRc.ChannelType.INVALID) return null;
        try {
            return RcReceiver.ChannelType.valueOf(t.name());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @NonNull
    private static Set<RcReceiver.Action> actions(int bitfield) {
        Set<RcReceiver.Action> out = EnumSet.noneOf(RcReceiver.Action.class);
        for (ArsdkFeatureRc.ChannelAction a : ArsdkFeatureRc.ChannelAction.fromBitfield(bitfield)) {
            RcReceiver.Action x = action(a);
            if (x != null) out.add(x);
        }
        return out;
    }

    @NonNull
    private static Set<RcReceiver.ChannelType> types(int bitfield) {
        Set<RcReceiver.ChannelType> out = EnumSet.noneOf(RcReceiver.ChannelType.class);
        for (ArsdkFeatureRc.ChannelType t : ArsdkFeatureRc.ChannelType.fromBitfield(bitfield)) {
            RcReceiver.ChannelType x = type(t);
            if (x != null) out.add(x);
        }
        return out;
    }

    private final ArsdkFeatureRc.Callback mCallback = new ArsdkFeatureRc.Callback() {

        @Override
        public void onReceiverState(@Nullable ArsdkFeatureRc.ReceiverState state, String protocol, int enabled) {
            mRc.updateReceiver(state == ArsdkFeatureRc.ReceiverState.CONNECTED,
                    protocol == null ? "" : protocol, enabled != 0).notifyUpdated();
        }

        @Override
        public void onChannelsMonitorState(int state) {
            mRc.updateMonitoring(state != 0).notifyUpdated();
        }

        @Override
        public void onChannelValue(int id, @Nullable ArsdkFeatureRc.ChannelAction channelAction, int value,
                                   int listFlagsBitField) {
            mRc.updateChannel((listFlagsBitField & LIST_FIRST) != 0, (listFlagsBitField & LIST_LAST) != 0, id,
                    action(channelAction), value).notifyUpdated();
        }

        @Override
        public void onCalibrationState(@Nullable ArsdkFeatureRc.CalibrationType calibrationType,
                                       @Nullable ArsdkFeatureRc.ChannelAction channelAction, int requiredBitField,
                                       int calibratedBitField, int neutralCalibrated) {
            RcReceiver.Calibration calibration = calibrationType == null ? RcReceiver.Calibration.NONE
                    : RcReceiver.Calibration.valueOf(calibrationType.name());
            mRc.updateCalibration(calibration, action(channelAction), actions(requiredBitField),
                    actions(calibratedBitField), neutralCalibrated != 0).notifyUpdated();
        }

        @Override
        public void onChannelActionItem(@Nullable ArsdkFeatureRc.ChannelAction channelAction,
                                        int supportedTypeBitField,
                                        @Nullable ArsdkFeatureRc.ChannelType calibratedType, int inverted) {
            RcReceiver.Action a = action(channelAction);
            if (a == null) return;
            mRc.updateAction(a, new RcReceiverCore.ActionInfoCore(types(supportedTypeBitField),
                    type(calibratedType), inverted != 0)).notifyUpdated();
        }
    };

    @NonNull
    private static ArsdkFeatureRc.ChannelAction arsdk(@Nullable RcReceiver.Action a) {
        return a == null ? ArsdkFeatureRc.ChannelAction.INVALID : ArsdkFeatureRc.ChannelAction.valueOf(a.name());
    }

    @NonNull
    private static ArsdkFeatureRc.ChannelType arsdk(@Nullable RcReceiver.ChannelType t) {
        return t == null ? ArsdkFeatureRc.ChannelType.INVALID : ArsdkFeatureRc.ChannelType.valueOf(t.name());
    }

    private final RcReceiverCore.Backend mBackend = new RcReceiverCore.Backend() {

        @Override
        public void setEnabled(boolean enable) {
            sendCommand(ArsdkFeatureRc.encodeEnableReceiver(enable ? 1 : 0));
        }

        @Override
        public void setMonitoring(boolean monitor) {
            sendCommand(ArsdkFeatureRc.encodeMonitorChannels(monitor ? 1 : 0));
        }

        @Override
        public void startCalibration(@NonNull RcReceiver.Calibration type, @Nullable RcReceiver.Action action,
                                     @Nullable RcReceiver.ChannelType channelType) {
            sendCommand(ArsdkFeatureRc.encodeStartCalibration(ArsdkFeatureRc.CalibrationType.valueOf(type.name()),
                    arsdk(action), arsdk(channelType)));
        }

        @Override
        public void abortCalibration() {
            sendCommand(ArsdkFeatureRc.encodeAbortCalibration());
        }

        @Override
        public void resetCalibration() {
            sendCommand(ArsdkFeatureRc.encodeResetCalibration());
        }

        @Override
        public void setInverted(@NonNull RcReceiver.Action action, boolean inverted) {
            sendCommand(ArsdkFeatureRc.encodeInvertChannel(arsdk(action), inverted ? 1 : 0));
        }
    };
}
