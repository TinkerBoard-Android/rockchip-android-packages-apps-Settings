/*
 * Copyright (C) 2019 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.deviceinfo.firmwareversion;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.preference.Preference;

import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.DeviceInfoUtils;
import com.android.settingslib.core.lifecycle.LifecycleObserver;
import com.android.settingslib.core.lifecycle.events.OnResume;

// LINT.IfChange
public class KernelVersionPreferenceController extends BasePreferenceController
        implements LifecycleObserver, OnResume {

    private static final String TAG = "KernelVersionPrefCtrl";

    // ASUS: tap the kernel version 10 times quickly to open AsusDebugger.
    static final int TAPS_TO_START_DEBUGGER = 10;
    static final long TAP_TIMEOUT_MS = 500;
    static final String ACTION_DEBUGGER = "com.asus.debugger.SETTING_DEBUGGER";

    private long mDebuggerHitTime;
    private int mDebuggerHitCountdown = TAPS_TO_START_DEBUGGER;
    private Toast mDebuggerHitToast;

    public KernelVersionPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        return DeviceInfoUtils.getFormattedKernelVersion(mContext);
    }

    @Override
    public void onResume() {
        mDebuggerHitCountdown = TAPS_TO_START_DEBUGGER;
        mDebuggerHitToast = null;
    }

    @Override
    public boolean handlePreferenceTreeClick(Preference preference) {
        if (!TextUtils.equals(preference.getKey(), getPreferenceKey())) {
            return false;
        }

        final long now = SystemClock.uptimeMillis();
        if (mDebuggerHitCountdown != TAPS_TO_START_DEBUGGER
                && now - mDebuggerHitTime > TAP_TIMEOUT_MS) {
            // Too slow: start counting again from this tap.
            mDebuggerHitCountdown = TAPS_TO_START_DEBUGGER;
            return true;
        }
        mDebuggerHitTime = now;

        mDebuggerHitCountdown--;
        if (mDebuggerHitToast != null) {
            mDebuggerHitToast.cancel();
            mDebuggerHitToast = null;
        }
        if (mDebuggerHitCountdown == 0) {
            mDebuggerHitCountdown = TAPS_TO_START_DEBUGGER;
            try {
                mContext.startActivity(new Intent(ACTION_DEBUGGER)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (ActivityNotFoundException e) {
                Log.w(TAG, "AsusDebugger is not installed", e);
            }
        } else if (mDebuggerHitCountdown < TAPS_TO_START_DEBUGGER - 2) {
            mDebuggerHitToast = Toast.makeText(mContext, "Remaining " + mDebuggerHitCountdown,
                    Toast.LENGTH_SHORT);
            mDebuggerHitToast.show();
        }
        return true;
    }
}
// LINT.ThenChange(KernelVersionPreference.kt)
