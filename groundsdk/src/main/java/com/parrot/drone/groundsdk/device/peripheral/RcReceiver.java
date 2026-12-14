/*
 * The Disco's receiver for a hobby radio (S.BUS or SUMD on the
 * C.H.U.C.K.), from the ARSDK Rc feature, which the Disco's flight program
 * handles but GroundSdk had no peripheral for.
 */

package com.parrot.drone.groundsdk.device.peripheral;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * RC receiver peripheral: a hobby radio transmitter flying the drone through
 * a receiver plugged on it.
 * <p>
 * The receiver must be calibrated (neutral, then the channel of each
 * {@link #getRequiredActions() required action} by moving it) before it can
 * be {@link #setEnabled enabled}, which the drone only accepts on the
 * ground; once enabled, the radio flies the drone while its take-control
 * switch, if calibrated, is on.
 * <p>
 * This peripheral can be obtained from a {@code Drone} (Disco) using:
 * <pre>{@code drone.getPeripheral(RcReceiver.class)}</pre>
 */
public interface RcReceiver extends Peripheral {

    /** What a channel does. */
    enum Action {
        /** Roll axis. */
        ROLL,
        /** Pitch axis. */
        PITCH,
        /** Yaw axis. */
        YAW,
        /** Throttle axis. */
        GAZ,
        /** Take-off or land. */
        TAKEOFF_LAND,
        /** Emergency. */
        EMERGENCY,
        /** Return home. */
        RETURN_HOME,
        /** Piloting mode. */
        PILOTING_MODE,
        /** The radio takes control (over the remote controller). */
        TAKE_CONTROL
    }

    /** Kind of a channel. */
    enum ChannelType {
        /** Axis centred on zero. */
        SIGNED_AXIS,
        /** Axis from zero. */
        UNSIGNED_AXIS,
        /** Push button. */
        MONOSTABLE_BUTTON,
        /** Two-position switch. */
        BISTABLE_BUTTON,
        /** Three-position switch. */
        TRISTATE_BUTTON,
        /** Rotary knob. */
        ROTARY_BUTTON
    }

    /** Calibration in progress. */
    enum Calibration {
        /** None. */
        NONE,
        /** Neutral: every stick and switch at rest. */
        NEUTRAL,
        /** One action's channel, moved to its ends. */
        MIN_MAX
    }

    /** What the drone accepts for an action, and its calibration. */
    interface ActionInfo {

        /** @return the channel types the action accepts */
        @NonNull
        Set<ChannelType> getSupportedTypes();

        /** @return the calibrated channel type, {@code null} if not calibrated */
        @Nullable
        ChannelType getCalibratedType();

        /** @return whether the channel is inverted */
        boolean isInverted();
    }

    /** A channel's value, while {@link #setMonitoring monitored}. */
    interface Channel {

        /** @return channel id, from 1 */
        int getId();

        /** @return what the channel does, {@code null} if nothing calibrated on it */
        @Nullable
        Action getAction();

        /** @return channel value */
        int getValue();
    }

    /** @return whether a receiver is connected to the drone */
    boolean isConnected();

    /** @return the receiver's protocol ("SBUS", "SUMD"), empty if none */
    @NonNull
    String getProtocol();

    /** @return whether the drone applies the radio */
    boolean isEnabled();

    /**
     * Enables or disables the radio. The drone refuses to enable it in
     * flight, or before the required actions are calibrated: then
     * {@link #isEnabled()} stays false.
     *
     * @param enable true to enable
     */
    void setEnabled(boolean enable);

    /** @return whether channel values are being received */
    boolean isMonitoring();

    /**
     * Starts or stops receiving channel values ({@link #getChannels()}).
     *
     * @param monitor true to receive them
     */
    void setMonitoring(boolean monitor);

    /** @return the channels' values, by id, while monitored */
    @NonNull
    List<Channel> getChannels();

    /** @return the calibration in progress */
    @NonNull
    Calibration getCalibration();

    /** @return the action being calibrated (min/max), {@code null} if none */
    @Nullable
    Action getCalibratingAction();

    /** @return the actions to calibrate before enabling */
    @NonNull
    Set<Action> getRequiredActions();

    /** @return the actions calibrated */
    @NonNull
    Set<Action> getCalibratedActions();

    /** @return whether the neutral position is calibrated */
    boolean isNeutralCalibrated();

    /** Starts the neutral calibration: every stick and switch at rest. */
    void startNeutralCalibration();

    /**
     * Starts calibrating an action: the channel moved to both ends is the
     * action's.
     *
     * @param action action to calibrate
     * @param type   the channel's type, among the action's supported ones
     */
    void startCalibration(@NonNull Action action, @NonNull ChannelType type);

    /** Aborts the calibration in progress. */
    void abortCalibration();

    /** Resets the calibration to its defaults (nothing calibrated). */
    void resetCalibration();

    /** @return the actions the drone supports */
    @NonNull
    Map<Action, ActionInfo> getActions();

    /**
     * Inverts an action's channel.
     *
     * @param action   action
     * @param inverted true to invert
     */
    void setInverted(@NonNull Action action, boolean inverted);
}
