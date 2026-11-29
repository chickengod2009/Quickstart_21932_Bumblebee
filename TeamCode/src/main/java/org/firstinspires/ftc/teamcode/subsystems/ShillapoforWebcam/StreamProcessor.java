package org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import org.firstinspires.ftc.robotcore.external.function.Consumer;
import org.firstinspires.ftc.robotcore.external.function.Continuation;
import org.firstinspires.ftc.robotcore.external.stream.CameraStreamSource;
import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.opencv.android.Utils;
import org.opencv.core.Mat;
import org.opencv.core.Point;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class StreamProcessor implements VisionProcessor, CameraStreamSource {

    private final AprilTagProcessor tags;
    private final Paint linePaint = new Paint();
    private final Paint textPaint = new Paint();

    private final AtomicReference<Bitmap> lastFrame =
            new AtomicReference<>(Bitmap.createBitmap(1, 1, Bitmap.Config.RGB_565));
    private final AtomicInteger frameCount = new AtomicInteger();

    public StreamProcessor(AprilTagProcessor tags) {
        this.tags = tags;
        linePaint.setColor(Color.GREEN);
        linePaint.setStrokeWidth(3);
        textPaint.setColor(Color.YELLOW);
        textPaint.setTextSize(24);
    }

    public int getFrameCount() { return frameCount.get(); }

    @Override
    public void init(int width, int height, CameraCalibration calibration) {
        lastFrame.set(Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565));
    }

    @Override
    public Object processFrame(Mat frame, long captureTimeNanos) {
        frameCount.incrementAndGet();

        Bitmap b = Bitmap.createBitmap(frame.width(), frame.height(), Bitmap.Config.RGB_565);
        Utils.matToBitmap(frame, b);

        Canvas c = new Canvas(b);
        for (AprilTagDetection d : tags.getDetections()) {
            if (d.corners == null) continue;
            for (int i = 0; i < 4; i++) {
                Point p1 = d.corners[i];
                Point p2 = d.corners[(i + 1) % 4];
                c.drawLine((float) p1.x, (float) p1.y, (float) p2.x, (float) p2.y, linePaint);
            }
            c.drawText(String.valueOf(d.id), (float) d.center.x, (float) d.center.y, textPaint);
        }

        lastFrame.set(b);
        return null;
    }

    @Override
    public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight,
                            float scaleBmpPxToCanvasPx, float scaleCanvasDensity,
                            Object userContext) {
    }

    @Override
    public void getFrameBitmap(Continuation<? extends Consumer<Bitmap>> continuation) {
        continuation.dispatch(bitmapConsumer -> bitmapConsumer.accept(lastFrame.get()));
    }
}