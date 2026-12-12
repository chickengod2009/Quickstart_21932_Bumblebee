package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.api.Paths.*;

import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.control.ShootyBrain;
import org.firstinspires.ftc.teamcode.control.functionality.MasterTrait;
import org.firstinspires.ftc.teamcode.control.functionality.OpModeFunctions;
import org.firstinspires.ftc.teamcode.opModeFuncs.autoFuncs.CommonPaths;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;
import org.firstinspires.ftc.teamcode.subsystems.Gate;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Master;
import org.firstinspires.ftc.teamcode.subsystems.SensorStuff.ColorSensors;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Squinting;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Webcam;

@Autonomous
public class LarpAuto extends LinearOpMode{

    Master master;
//    MasterTrait masterTrait;
    Follower follower;
    Squinting squinting;
    //Webcam cam;
    Gate gate;
    Intake intake;
    ColorSensors CSensors;
    FlowerRamp ramp;
    ShootyBrain shooter;
    Webcam cam;
    Timer flowerTimer, shootTimer, gateTimer;
    CommonPaths CP;
    public boolean shooting;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86.8, 132.4, -90);
    private final Pose path1 = poseFactory.of(87, 116, 180);
    private final Pose point2 = poseFactory.of(132.9056, 133.5509, 1.0905);
    private final Pose point2Control1 = poseFactory.of(104.1254, 133.0031, 0);
    private final Pose point3 = poseFactory.of(85.6256, 22.9161, 0.1694);
    private final Pose point3Control1 = poseFactory.of(114, 23, 0);
    private final Pose point4 = poseFactory.of(94.4349, 13.5827, -90);
    private final Pose point5Start = poseFactory.of(94.4349, 13.5827, -90);
    private final Pose point5 = poseFactory.of(86.3481, 22.4689, 0);
    private final Pose point6 = poseFactory.of(127.57, 93.8943, -0.9416);
    private final Pose point6Control1 = poseFactory.of(119.1947, 31.9578, 0);
    private final Pose point6Control2 = poseFactory.of(101.3551, 94.3251, 0);
    private final Pose point7Start = poseFactory.of(127.57, 93.8943, 0);
    private final Pose point7 = poseFactory.of(86.6907, 116.6223, 180);
    private final Pose point8 = poseFactory.of(132.0325, 47.6168, -90.188);
    private final Pose point8Control1 = poseFactory.of(132.2355, 109.4909, 0);

     //Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                drainBalls,
                follow(follower, path2()),
                follow(follower, path3()),
                drainBalls,
                follow(follower, path4()),
                follow(follower, path5()),
                follow(follower, path6()),
                follow(follower, path7()),
                follow(follower, path8())
        );
    }




        @Override
        public void runOpMode(/*MasterTrait masterTrait*/) throws InterruptedException{
        master = new Master(this, Master.TeamColor.BLUE, OpModeFunctions.AUTON_TWO);
        //this.masterTrait = masterTrait;
        CP = new CommonPaths(master.getMaster(), Master.TeamColor.BLUE);
        gate = master.getGate();
        cam = master.getWebcam();
        CSensors = master.colorSensors;
        intake = master.getIntake();
        ramp = new FlowerRamp(master);
        shooter = master.getShootyBrain();
        shooting = false;
        flowerTimer = new Timer();
        shootTimer = new Timer();
        squinting = master.getSquinter();
        Scheduler.reset();
        follower = master.getFollower();
        follower.setPose(start);
        follower.update();



        waitForStart();
        schedule(CP.commonPaths());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            telemetry.addData("Drivetrain", follower.drivetrain.debug());
            telemetry.addData("Shooting", CP.shooting);


            if (follower.currentPath() != null) {
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(path1, point2Control1, point2).tangent();
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).reverseTangent();
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }

    public Path path5() {
        return Paths.line(point5Start, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.curve(point5, point6Control1, point6Control2, point6).tangent();
    }

    public Path path7() {
        return Paths.line(point7Start, point7).linear(point7Start, point7);
    }

    public Path path8() {
        return Paths.curve(point7, point8Control1, point8).tangent();
    }


    Command drainBalls = Command.build()
            .setStart(() -> {
                shooting = true;
                cam.resumeStream();
                shootTimer.reset();
                shooter.activate();
            })
            .setExecute(() -> {

            })
            .setDone(() -> shootTimer.seconds() > 5)
            .setEnd(endCondition -> {
                shooter.deactivate();
                gate.setAllPosition("close");
                shooting = false;
                intake.setAllPower(0);
            });
}
