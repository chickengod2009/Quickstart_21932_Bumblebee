package org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam;

import android.util.Size;


import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraName;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.subsystems.Master;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

import com.bylazar.camerastream.PanelsCameraStream;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.HashMap;
import java.util.List;

public class Webcam {

    private final VisionPortal visionPortal;

    private final AprilTagProcessor aprilTagProcessor;
    private List<AprilTagDetection> aprilTagDetections;
    private int aprilTag;


    public final int cameraWidth = 640, cameraHeight = 480; // TODO: set proper aspect ratio and resolution if needed
    private final StreamProcessor streamProcessor;


    public Webcam(Master master) {
        final double TAG_SIZE_IN = 3.25;

        AprilTagLibrary.Builder lib = new AprilTagLibrary.Builder();
        for (int id = 30; id <= 45; id++) {
            lib.addTag(id, "Tag " + id, TAG_SIZE_IN, DistanceUnit.INCH);
        }

        aprilTagProcessor = new AprilTagProcessor.Builder()
                .setTagLibrary(lib.build())
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .build();
        streamProcessor = new StreamProcessor(aprilTagProcessor);

        visionPortal = new VisionPortal.Builder()
                .setCamera((CameraName)master.get("webcam1"))
                .addProcessors(aprilTagProcessor, streamProcessor)
                .setCameraResolution(new Size(cameraWidth, cameraHeight))
                .setStreamFormat(VisionPortal.StreamFormat.YUY2)
                .enableLiveView(true)
                .setAutoStopLiveView(true)
                .build();
        PanelsCameraStream.INSTANCE.startStream(streamProcessor, 30);
    }

    public List<AprilTagDetection> detectAprilTags() {
        aprilTagDetections = aprilTagProcessor.getFreshDetections();
        return aprilTagDetections;
    }

    public int getLatestDetections() {
        aprilTag = -1;
        for (AprilTagDetection d : aprilTagProcessor.getDetections()) {
            if (d.metadata != null) {
                aprilTag = d.id;
            }
        }
        return aprilTag;
    }
    public String debugDetections() {
        List<AprilTagDetection> all = aprilTagProcessor.getDetections();
        StringBuilder sb = new StringBuilder("count=" + all.size());
        for (AprilTagDetection d : all) {
            sb.append(" | id=").append(d.id).append(d.metadata == null ? " (no metadata)" : " ok");
        }
        return sb.toString();
    }
    private boolean primed;

    public void stopStream() {
        android.util.Log.w("WebcamDebug", "stopStream called", new Throwable());
        primed = false;
        if (visionPortal != null) {
            visionPortal.stopStreaming();
        }
    }
    public boolean isActive(){
        return primed;
    }
    public void resumeStream() {
        primed=true;
        if (visionPortal != null) {
            visionPortal.resumeStreaming();
        }
    }
    public static class TagPose {
        public final int id;
        public final double yaw;     //tag rotation relative to camera (deg)
        public final double range;   //straight line distance to tag (in.)
        public final double bearing; //angle to tag (degrees). positive = tag is to the left

        public TagPose(int id, double yaw, double range, double bearing) {
            this.id = id;
            this.yaw = yaw;
            this.range = range;
            this.bearing = bearing;
        }
    }

    public TagPose getTagPose(int tagId) {
        List<AprilTagDetection> detections = aprilTagProcessor.getDetections();
        for (AprilTagDetection d : detections) {
            if (d.metadata != null && d.id == tagId) {
                return new TagPose(d.id, d.ftcPose.yaw, d.ftcPose.range, d.ftcPose.bearing);
            }

        }
        return null;
    }

    public int getStreamFrameCount() { return streamProcessor.getFrameCount(); }

    public VisionPortal.CameraState getCameraState() {
        return visionPortal.getCameraState();
    }
}