package org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.ExposureControl;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.FocusControl;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.GainControl;
import org.firstinspires.ftc.vision.VisionPortal;

import java.util.concurrent.TimeUnit;

@Configurable
public class Exposure {

    // Tunable from Panels
    public static boolean lockFocus = true;
    public static int focusLength = 0;   // C920: 0 is infinity, higher focuses closer (as far as I know)
    public static boolean manualExposure = false;
    public static int exposureMs = 13;
    public static int gain = 700;

    private final VisionPortal portal;

    private boolean applied = false;
    private boolean lastLock;
    private int lastFocus;
    private boolean lastManual;
    private int lastExposureMs;
    private int lastGain;

    public Exposure(VisionPortal portal) {
        this.portal = portal;
    }

    /** Call every loop. Applies settings once the camera is streaming, and again whenever a value changes. */
    public void update() {
        if (portal.getCameraState() != VisionPortal.CameraState.STREAMING) return;

        if (applied
                && lastLock == lockFocus
                && lastFocus == focusLength
                && lastManual == manualExposure
                && lastExposureMs == exposureMs
                && lastGain == gain) {
            return;
        }

        applyFocus();
        applyExposure();

        lastLock = lockFocus;
        lastFocus = focusLength;
        lastManual = manualExposure;
        lastExposureMs = exposureMs;
        lastGain = gain;
        applied = true;
    }

    private void applyFocus() {
        FocusControl focus = portal.getCameraControl(FocusControl.class);
        if (focus == null) return;

        if (lockFocus) {
            if (focus.isModeSupported(FocusControl.Mode.Fixed)) {
                focus.setMode(FocusControl.Mode.Fixed);
                if (focus.isFocusLengthSupported()) {
                    double fl = Math.max(focus.getMinFocusLength(),
                            Math.min(focus.getMaxFocusLength(), focusLength));
                    focus.setFocusLength(fl);
                }
            }
        } else if (focus.isModeSupported(FocusControl.Mode.Auto)) {
            focus.setMode(FocusControl.Mode.Auto);
        }
    }

    private void applyExposure() {
        ExposureControl exposure = portal.getCameraControl(ExposureControl.class);

        if (!manualExposure) {
            exposure.setMode(ExposureControl.Mode.Auto);
        } else if (exposure.isExposureSupported()) {
            if (exposure.getMode() != ExposureControl.Mode.Manual) {
                exposure.setMode(ExposureControl.Mode.Manual);
            }
            long minExp = exposure.getMinExposure(TimeUnit.MILLISECONDS);
            long maxExp = exposure.getMaxExposure(TimeUnit.MILLISECONDS);
            long clampedExp = Math.max(minExp, Math.min(maxExp, exposureMs));
            exposure.setExposure(clampedExp, TimeUnit.MILLISECONDS);

            GainControl gainControl = portal.getCameraControl(GainControl.class);
            int clampedGain = Math.max(gainControl.getMinGain(), Math.min(gainControl.getMaxGain(), gain));
            gainControl.setGain(clampedGain);
        }
    }

    /** Forces the settings to be re-applied on the next update() (e.g. after the stream restarts). */
    public void markDirty() {
        applied = false;
    }
}