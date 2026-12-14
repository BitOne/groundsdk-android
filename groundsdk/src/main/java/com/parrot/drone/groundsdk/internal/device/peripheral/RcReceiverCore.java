/*
 * Core class for the RcReceiver peripheral.
 */

package com.parrot.drone.groundsdk.internal.device.peripheral;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.parrot.drone.groundsdk.device.peripheral.Peripheral;
import com.parrot.drone.groundsdk.device.peripheral.RcReceiver;
import com.parrot.drone.groundsdk.internal.component.ComponentDescriptor;
import com.parrot.drone.groundsdk.internal.component.ComponentStore;
import com.parrot.drone.groundsdk.internal.component.SingletonComponentCore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/** Core class for the RcReceiver peripheral. */
public class RcReceiverCore extends SingletonComponentCore implements RcReceiver {

    /** Description of RcReceiver. */
    private static final ComponentDescriptor<Peripheral, RcReceiver> DESC =
            ComponentDescriptor.of(RcReceiver.class);

    /** Engine-specific backend. */
    public interface Backend {

        void setEnabled(boolean enable);

        void setMonitoring(boolean monitor);

        void startCalibration(@NonNull Calibration type, @Nullable Action action, @Nullable ChannelType channelType);

        void abortCalibration();

        void resetCalibration();

        void setInverted(@NonNull Action action, boolean inverted);
    }

    /** An action's info. */
    public static final class ActionInfoCore implements ActionInfo {

        @NonNull
        private final Set<ChannelType> mSupported;

        @Nullable
        private final ChannelType mCalibrated;

        private final boolean mInverted;

        public ActionInfoCore(@NonNull Set<ChannelType> supported, @Nullable ChannelType calibrated, boolean inverted) {
            mSupported = Collections.unmodifiableSet(supported.isEmpty()
                    ? EnumSet.noneOf(ChannelType.class) : EnumSet.copyOf(supported));
            mCalibrated = calibrated;
            mInverted = inverted;
        }

        @NonNull
        @Override
        public Set<ChannelType> getSupportedTypes() {
            return mSupported;
        }

        @Nullable
        @Override
        public ChannelType getCalibratedType() {
            return mCalibrated;
        }

        @Override
        public boolean isInverted() {
            return mInverted;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ActionInfoCore)) return false;
            ActionInfoCore that = (ActionInfoCore) o;
            return mInverted == that.mInverted && mSupported.equals(that.mSupported) && mCalibrated == that.mCalibrated;
        }

        @Override
        public int hashCode() {
            return Objects.hash(mSupported, mCalibrated, mInverted);
        }
    }

    /** A channel's value. */
    public static final class ChannelCore implements Channel {

        private final int mId;

        @Nullable
        private final Action mAction;

        private final int mValue;

        public ChannelCore(int id, @Nullable Action action, int value) {
            mId = id;
            mAction = action;
            mValue = value;
        }

        @Override
        public int getId() {
            return mId;
        }

        @Nullable
        @Override
        public Action getAction() {
            return mAction;
        }

        @Override
        public int getValue() {
            return mValue;
        }
    }

    @NonNull
    private final Backend mBackend;

    private boolean mConnected;

    @NonNull
    private String mProtocol = "";

    private boolean mEnabled;

    private boolean mMonitoring;

    /** Channels by id; the list being received replaces them when complete. */
    @NonNull
    private final TreeMap<Integer, ChannelCore> mChannels = new TreeMap<>();

    @NonNull
    private Calibration mCalibration = Calibration.NONE;

    @Nullable
    private Action mCalibratingAction;

    @NonNull
    private Set<Action> mRequired = EnumSet.noneOf(Action.class);

    @NonNull
    private Set<Action> mCalibrated = EnumSet.noneOf(Action.class);

    private boolean mNeutralCalibrated;

    @NonNull
    private final EnumMap<Action, ActionInfo> mActions = new EnumMap<>(Action.class);

    public RcReceiverCore(@NonNull ComponentStore<Peripheral> peripheralStore, @NonNull Backend backend) {
        super(DESC, peripheralStore);
        mBackend = backend;
    }

    @Override
    public boolean isConnected() {
        return mConnected;
    }

    @NonNull
    @Override
    public String getProtocol() {
        return mProtocol;
    }

    @Override
    public boolean isEnabled() {
        return mEnabled;
    }

    @Override
    public void setEnabled(boolean enable) {
        mBackend.setEnabled(enable);
    }

    @Override
    public boolean isMonitoring() {
        return mMonitoring;
    }

    @Override
    public void setMonitoring(boolean monitor) {
        mBackend.setMonitoring(monitor);
    }

    @NonNull
    @Override
    public List<Channel> getChannels() {
        return Collections.unmodifiableList(new ArrayList<>(mChannels.values()));
    }

    @NonNull
    @Override
    public Calibration getCalibration() {
        return mCalibration;
    }

    @Nullable
    @Override
    public Action getCalibratingAction() {
        return mCalibratingAction;
    }

    @NonNull
    @Override
    public Set<Action> getRequiredActions() {
        return Collections.unmodifiableSet(mRequired);
    }

    @NonNull
    @Override
    public Set<Action> getCalibratedActions() {
        return Collections.unmodifiableSet(mCalibrated);
    }

    @Override
    public boolean isNeutralCalibrated() {
        return mNeutralCalibrated;
    }

    @Override
    public void startNeutralCalibration() {
        mBackend.startCalibration(Calibration.NEUTRAL, null, null);
    }

    @Override
    public void startCalibration(@NonNull Action action, @NonNull ChannelType type) {
        mBackend.startCalibration(Calibration.MIN_MAX, action, type);
    }

    @Override
    public void abortCalibration() {
        mBackend.abortCalibration();
    }

    @Override
    public void resetCalibration() {
        mBackend.resetCalibration();
    }

    @NonNull
    @Override
    public Map<Action, ActionInfo> getActions() {
        return Collections.unmodifiableMap(mActions);
    }

    @Override
    public void setInverted(@NonNull Action action, boolean inverted) {
        mBackend.setInverted(action, inverted);
    }

    @NonNull
    public RcReceiverCore updateReceiver(boolean connected, @NonNull String protocol, boolean enabled) {
        if (mConnected != connected || !mProtocol.equals(protocol) || mEnabled != enabled) {
            mConnected = connected;
            mProtocol = protocol;
            mEnabled = enabled;
            mChanged = true;
        }
        return this;
    }

    @NonNull
    public RcReceiverCore updateMonitoring(boolean monitoring) {
        if (mMonitoring != monitoring) {
            mMonitoring = monitoring;
            if (!monitoring) {
                mChannels.clear();
            }
            mChanged = true;
        }
        return this;
    }

    /** Ids of the list being received. */
    @NonNull
    private final java.util.Set<Integer> mListIds = new java.util.HashSet<>();

    /**
     * Updates a channel's value, in place: the same values sent again (the
     * drone sends the whole list periodically) change nothing. Channels
     * missing from a list are removed at its last item.
     *
     * @param first whether it is the first of a list
     * @param last  whether it is the last of a list
     */
    @NonNull
    public RcReceiverCore updateChannel(boolean first, boolean last, int id, @Nullable Action action, int value) {
        if (first) {
            mListIds.clear();
        }
        mListIds.add(id);
        ChannelCore old = mChannels.get(id);
        if (old == null || old.mAction != action || old.mValue != value) {
            mChannels.put(id, new ChannelCore(id, action, value));
            mChanged = true;
        }
        if (last && mChannels.keySet().retainAll(mListIds)) {
            mChanged = true;
        }
        return this;
    }

    @NonNull
    public RcReceiverCore updateCalibration(@NonNull Calibration calibration, @Nullable Action action,
                                            @NonNull Set<Action> required, @NonNull Set<Action> calibrated,
                                            boolean neutralCalibrated) {
        if (mCalibration != calibration || mCalibratingAction != action || !mRequired.equals(required)
            || !mCalibrated.equals(calibrated) || mNeutralCalibrated != neutralCalibrated) {
            mCalibration = calibration;
            mCalibratingAction = action;
            mRequired = required;
            mCalibrated = calibrated;
            mNeutralCalibrated = neutralCalibrated;
            mChanged = true;
        }
        return this;
    }

    @NonNull
    public RcReceiverCore updateAction(@NonNull Action action, @NonNull ActionInfo info) {
        if (!info.equals(mActions.get(action))) {
            mActions.put(action, info);
            mChanged = true;
        }
        return this;
    }
}
