package org.firstinspires.ftc.teamcode.opModeFuncs.testFuncs;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.panels.Panels;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.control.field.DistFromGoal;
import org.firstinspires.ftc.teamcode.control.functionality.MasterTrait;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Webcam;

public class ShooterCamDistTest {
    static DcMotorEx Flywheel1;
    static DcMotorEx Flywheel2;
    static TelemetryManager telemetryManager;

    static Webcam webcam;
    static Intake intake;
    //static DistFromGoal distFromGoal;


    public static double targetVel;
    public static double targetVel2;
    private static int tag = 0;

    static double[] stepSizes = {1000.0, 100.0, 50.0, 10.0, 1.0, 0.5, 0.05, .005, .0005};
    private static int[] targetTag = {31, 36, 39, 44,};

    static int stepIndex = 1;
    static int tagStep = 0;

    private static int getTag() {
        int seen = webcam.getLatestDetections();
        if (seen > -1) {
            tag = seen;
        }
        return tag;
    }




    public static void init(MasterTrait master) {
        webcam = master.getWebcam();
        intake = master.getIntake();
        Flywheel1 = master.getOpMode().hardwareMap.get(DcMotorEx.class, "flyMotor");
        Flywheel2 = master.getOpMode().hardwareMap.get(DcMotorEx.class, "flyMotor2");
        Flywheel1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        Flywheel2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        Flywheel1.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(21, 0, 0, 13));
        Flywheel1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        Flywheel2.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(22, 0, 0, 11.9));
        Flywheel2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        telemetryManager = PanelsTelemetry.INSTANCE.getTelemetry();
        //distFromGoal = new DistFromGoal(master.getMaster());

        master.getOpMode().telemetry.addLine("Init complete");
        targetVel = 0;
        webcam.resumeStream();
    }

    public static void start (MasterTrait master) {
        master.getFollower().setPose(new Pose(86.8, 132.4));
    }

    public static void loop(MasterTrait master) {
        //get all our gamepad commands
        //set target velocity
        //update master.getOpMode().telemetry


            if (master.getOpMode().gamepad1.bWasPressed()) {
                stepIndex = (stepIndex + 1) % stepSizes.length;
            }
            if (master.getOpMode().gamepad1.dpadUpWasPressed()) {
                targetVel += stepSizes[stepIndex];
            }
            if (master.getOpMode().gamepad1.dpadDownWasPressed()) {
                targetVel -= stepSizes[stepIndex];
            }
            if (master.getOpMode().gamepad1.dpadRightWasPressed()) {
                targetVel2 += stepSizes[stepIndex];
            }
            if (master.getOpMode().gamepad1.dpadLeftWasPressed()) {
                targetVel2 -= stepSizes[stepIndex];
            }
            if (master.getOpMode().gamepad1.aWasPressed()) {
                intake.setAllPower(.4);
            }
            if (master.getOpMode().gamepad1.xWasPressed()) {
                intake.setAllPower(0);
            }

            if (master.getOpMode().gamepad1.yWasPressed()) {
                tagStep = (tagStep + 1) % targetTag.length;
            }

        int currentTag = getTag();

        // set velocity
        Flywheel1.setVelocity(targetVel);
        Flywheel2.setVelocity(targetVel2);
        intake.update();


        double currentVel = Flywheel2.getVelocity();
        double error = targetVel - currentVel;
        webcam.updateExposure();


        Webcam.TagPose pose = webcam.getTagPose(targetTag[tagStep]);
        master.getOpMode().telemetry.addData("April Tag", targetTag[tagStep]);
        if (pose != null) {
            master.getOpMode().telemetry.addData("Distance (in.)", "%.1f", pose.range);
            master.getOpMode().telemetry.addData("Bearing (deg)", "%.1f", pose.bearing);
        } else {
            master.getOpMode().telemetry.addData("Distance (in.)", "tag not visible");
        }
        //master.getOpMode().telemetry.addData("Odo Dist (in.)", DistFromGoal.distMath());
        master.getOpMode().telemetry.addData("Active:", webcam.isActive());
        master.getOpMode().telemetry.addData("Stream frames", webcam.getStreamFrameCount());
        master.getOpMode().telemetry.addData("Camera state", webcam.getCameraState());
        master.getOpMode().telemetry.addData("Target tag (Y)", targetTag[tagStep]);
        master.getOpMode().telemetry.addData("Raw tags", webcam.debugDetections());
        master.getOpMode().telemetry.addLine("-------------------");
        master.getOpMode().telemetry.addData("Target Velocity", targetVel);
        master.getOpMode().telemetry.addData("Current Velocity", currentVel);
        master.getOpMode().telemetry.addData("Error", "%.2f", error);
        master.getOpMode().telemetry.addData("-------------------", 0);
        master.getOpMode().telemetry.addData("Step Size", "%.4f (B Button)", stepSizes[stepIndex]);
        telemetryManager.update(master.getOpMode().telemetry);
    }

    public static void end(MasterTrait master) {

    }
}
