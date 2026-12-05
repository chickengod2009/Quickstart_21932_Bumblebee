package org.firstinspires.ftc.teamcode.opModeFuncs.autoFuncs;

import static com.pedropathing.api.Paths.*;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.InterruptedBehavior;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.utils.Timer;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.branch;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.teamcode.control.ShootyBrain;
import org.firstinspires.ftc.teamcode.subsystems.SensorStuff.ColorSensors;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;
import org.firstinspires.ftc.teamcode.subsystems.Gate;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Master;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Squinting;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Webcam;

import java.util.LinkedHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class CommonPaths {


    public enum Pos{
        ShootingClose,
        ShootingFar,
        FlowerClose,
        FlowerFar,
        ELSE
    }
    Master master;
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
    public boolean shooting;
    private final PoseFactory poseFactoryBlue = PoseFactory.degrees();
    // Poses
    private final Pose startPose;

    //BLUE POSES
    private final Pose bluePose = poseFactoryBlue.of(86.7,132.4,-90);
    private final Pose scorePoseBlue1 = poseFactoryBlue.of(86.7, 116, -180);
    private final Pose scorePoseBlue2 = poseFactoryBlue.of(95.5, 23, 0);
    public  Pose parkPoseBlue = poseFactoryBlue.of(123, 46, -90);
    private final Pose gardenPoseBlue = poseFactoryBlue.of(0, 12, 0);
    private final Pose flowerPose1Blue = poseFactoryBlue.of(94.5, 13.5, -90);
    private final Pose flowerPose2Blue = poseFactoryBlue.of(127.5, 94, 0);


    //RED POSES
    private final PoseFactory poseFactoryRed = PoseFactory.degrees().mirrorX(70.75).mirrorY(70.75);
    private final Pose redPose = poseFactoryRed.of(86.7,132.4,-90); //TODO find pose
    private final Pose scorePoseRed1 = poseFactoryRed.of(86.7, 116, 0);
    private final Pose scorePoseRed2 = poseFactoryRed.of(95.5, 23, 180);
    public  Pose parkPoseRed = poseFactoryRed.of(123, 46, -90);
    private final Pose gardenPoseRed = poseFactoryRed.of(0, 12, 0);
    private final Pose flowerPose1Red = poseFactoryRed.of(94.5, 13.5, -90);
    private final Pose flowerPose2Red = poseFactoryRed.of(127.5, 94, 0);

    public Pos position = Pos.ShootingClose;

    private int failedAttempts =0;

    public CommonPaths(Master master, Master.TeamColor teamColor) {
        this.master = master;
        switch (teamColor) {
            case BLUE: startPose = bluePose; break;
            case RED: startPose = redPose; break;
            default: startPose = scorePoseBlue1;
        }
        follower = master.getFollower();

        follower.setPose(startPose);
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




    }
    Pos target = Pos.ELSE;
    Timer pathTimer = new Timer();

    Command goToNextGoal() {
        return Command.build().setStart(() -> {
            if (this.position == Pos.ShootingFar) {
                this.target = Pos.ShootingClose;
                follower.follow((Master.getTeam() == Master.TeamColor.RED) ? (specialTopRed()) : specialTopBlue());

            }else{
                this.target = Pos.ShootingFar;
                 follower.follow((Master.getTeam() == Master.TeamColor.RED) ?  specialBottomRed() : specialBottomBlue());
            }
            pathTimer.reset();
        }).setDone(
                () -> !follower.isBusy()
        ).raceWith(
                Commands.waitUntil(() -> pathTimer.seconds() >= 10)
        ).setEnd(
                (end) -> {
                    switch (end){
                        case NATURALLY: this.position = this.target; break;
                        case SUSPENDED:
                        case INTERRUPTED:
                            follower.stop();
                            break;
                    }
                }
        ).unless(
                () -> this.position != Pos.ShootingClose && this.position != Pos.ShootingFar
        );
//        if (this.position == Pos.ShootingFar) {
//            this.position = Pos.ShootingClose;
//            return (Master.getTeam() == Master.TeamColor.RED) ? followLazy(this::toScore1Red) : followLazy(this::toScore1Blue);
//
//        }else{
//            this.position = Pos.ShootingFar;
//            return (Master.getTeam() == Master.TeamColor.RED) ?  followLazy(this::toScore2Red) : followLazy(this::toScore2Blue);
//        }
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
//    Command operateRamp = Command.build()
//            .setStart(() -> {
//                flowerTimer.reset();
//                ramp.setRampPosition(FlowerRamp.DOWN);
//            })
//            .setDone(() -> flowerTimer.seconds() == 5)
//            .setEnd(endCondition -> {
//                ramp.setRampPosition(FlowerRamp.UP);
//            });

    public Path startToScoreBlue() {
        return line(startPose, scorePoseBlue1).linear(startPose, scorePoseBlue1);
    }
    private Path parkBlue(){
        return curve(scorePoseBlue1, new Pose(133, 111.5), parkPoseBlue).tangent();
    }
    private Path toGardenBlue() {
        return curve(scorePoseBlue1, new Pose(104, 133), gardenPoseBlue).tangent();
    }
    private Path toFlower1Blue() {
        return line(scorePoseBlue2, flowerPose1Blue).constant(Math.toRadians(-90));
    }
    private Path toFlower2Blue() {
        return curve(scorePoseBlue2, new Pose(119, 32), new Pose(101, 94), flowerPose2Blue);
    }
    private Path toScore1Blue() {
        return line(flowerPose2Blue, scorePoseBlue1).tangent();
    }
    private Path toScore2Blue() {
        return line(flowerPose1Blue, scorePoseBlue2).tangent();
    }
    private Path fromGardenBlue() {
        return curve(gardenPoseBlue, new Pose(114, 23), scorePoseBlue2).tangent();
    }
    private Path gardenShootBlue() {
        return path(toGardenBlue(), fromGardenBlue());
    }

    private Path specialTopBlue(){
        Pose cp1 = new Pose(110, 10);
        Pose cp2 = new Pose(141, 82);
        Pose cp3 = new Pose(108,104);
        return curve(
                follower.pose(),
                cp1,
                cp2,
                cp3,
                new Pose(86, 116)
        ).linear(follower.pose().heading(),Math.toRadians(90));
    }
    private Path specialTopRed(){
        PoseFactory fact = new PoseFactory((Pose pose) -> pose, true).mirrorX(71);
        Pose cp1 = fact.of(110, 10, 0);
        Pose cp2 = fact.of(141, 82,0);
        Pose cp3 =  fact.of(108,104, 0);
        return curve(
                follower.pose(),
                cp1,
                cp2,
                cp3,
                fact.of(86, 116, 0)
        ).linear(follower.pose().heading(),Math.toRadians(90));
    }

    private Path specialBottomBlue(){
        PoseFactory fact = new PoseFactory((Pose pose) -> pose, true).mirrorY(71);
        Pose cp1 = fact.of(110, 10,0);
        Pose cp2 = fact.of(141, 82,0);
        Pose cp3 = fact.of(108,104,0);
        return curve(
                follower.pose(),
                cp1,
                cp2,
                cp3,
                fact.of(86, 116,0 )
        ).linear(follower.pose().heading(),Math.toRadians(-90));
    }
    private Path specialBottomRed(){
        PoseFactory fact = new PoseFactory((Pose pose) -> pose, true).mirrorY(71).mirrorX(71);
        Pose cp1 = fact.of(110, 10, 0);
        Pose cp2 = fact.of(141, 82,0);
        Pose cp3 =  fact.of(108,104, 0);
        return curve(
                follower.pose(),
                cp1,
                cp2,
                cp3,
                fact.of(86, 116, 0)
        ).linear(follower.pose().heading(),Math.toRadians(-90));
    }
//    private Path flowerShoot1() {
//        return path(toFlower1(), toScore2());
//    }
//    private Path flowerShoot2() {
//        return path(toFlower2(), toScore1());
//
//    }

    private Path startToScoreRed() {
        return line(startPose, scorePoseRed1).linear(startPose, scorePoseRed1);
    }
    private Path parkRed(){
        return curve(follower.pose(), poseFactoryRed.of(133, 111.5,0), parkPoseRed).tangent();
    }
    private Path toGardenRed() {
        return curve(follower.pose(), poseFactoryRed.of(104, 133,0), gardenPoseRed).tangent();
    }
    private Path toFlower1Red() {
        return line(follower.pose(), flowerPose1Red).constant(Math.toRadians(-90));
    }
    private Path toFlower2Red() {
        return curve(follower.pose(), poseFactoryRed.of(119, 32,0), poseFactoryRed.of(101, 94,0), flowerPose2Red);
    }
    private Path toScore1Red() {
        return line(follower.pose(), scorePoseRed1).tangent();
    }
    private Path toScore2Red() {
        return line(follower.pose(), scorePoseRed2).tangent();
    }
    private Path fromGardenRed() {
        return curve(gardenPoseRed, poseFactoryRed.of(114, 23,0), scorePoseRed2).tangent();
    }
    private Path gardenShootRed() {
        return path(toGardenRed(), fromGardenRed());
    }

    //private final LinkedHashMap<BooleanSupplier, Command> witchWichGoalRed;

    private Command followLazy(Supplier<Path> pathSupplier) {     // java.util.function.Supplier
        return Command.build()
                .setStart(() -> follower.follow(pathSupplier.get()))
                .setDone(() -> !follower.isBusy())
                .setEnd(interrupted -> { });
    }

    public Command commonPathsBlue() {

        return sequential(
                follow(follower, startToScoreBlue()),
                drainBalls,
                followLazy(this::gardenShootBlue),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
                followLazy(this::toFlower1Blue),
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
                followLazy(this::toScore2Blue),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
                followLazy(this::toFlower2Blue),
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
                followLazy(this::toScore1Blue),
                //TODO: add automated pathing
                follow(follower, parkBlue())

        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }

    public Command commonPathsBlue_V2() {

        return sequential(
//                followLazy(this::startToScoreBlue),
//                Commands.instant(() -> position = Pos.ShootingClose),
//                drainBalls,
//                followLazy(this::gardenShootBlue),
//                Commands.instant(() -> position = Pos.FlowerFar),
//                shootOrRelocate(5),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
//                followLazy(this::toFlower1Blue),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
//                followLazy(this::toScore2Blue),
//                Commands.instant(() -> position = Pos.ShootingClose),
//                shootOrRelocate(5),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
//                followLazy(this::toFlower2Blue),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
//                followLazy(this::toScore1Blue),
//                //TODO: add automated pathing
//                followLazy(this::parkBlue)

                follow(follower, startToScoreBlue()),
                drainBalls,
                follow(follower, gardenShootBlue()),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
                follow(follower, toFlower1Blue()),
                Commands.waitMs(3000),
                follow(follower, toScore2Blue()),
                drainBalls,
                follow(follower, toFlower2Blue()),
                follow(follower, toScore1Blue()),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
                //TODO: add automated pathing
                follow(follower, parkBlue())
        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }


    public Command commonPathsRed() {

        return sequential(
                followLazy(this::startToScoreRed),
                drainBalls,
                followLazy(this::gardenShootRed),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
                followLazy(this::toFlower1Red),
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
                followLazy(this::toScore2Red),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
                followLazy(this::toFlower2Red),
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
                followLazy(this::toScore1Red),
                //TODO: add automated pathing
                follow(follower, parkRed())
        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }
    public Command pathTest() {

        return sequential(
                follow(follower, startToScoreBlue())
//                follow(follower, toGardenBlue()),
//                follow(follower, fromGardenBlue()),
//                follow(follower, toFlower1Blue()),
//                follow(follower, toScore2Blue()),
//                follow(follower, toFlower2Blue()),
//                follow(follower, toScore1Blue()),
//                //TODO: add automated pathing
//                follow(follower, parkBlue())

        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }


    public Command commonPaths(){
        if(master != null){
            switch (Master.getTeam()){
                case RED:
                    return commonPathsRed();
                case BLUE:
                    return commonPathsBlue();
            }
        }
        return null;
    }

    private Command defer(Supplier<Command> supplier) {
        final Command[] current = new Command[1];
        return Command.build()
                .setStart(() -> {
                    current[0] = supplier.get();   // fresh instance every start
                    current[0].start();
                })
                .setExecute(() -> {
                    if (!current[0].done()) current[0].execute();
                })
                .setDone(() -> current[0] == null || current[0].done())
                .setEnd(end -> {
                    if (current[0] != null) current[0].end(end);
                });
    }
    private Command shootOrRelocate(int attemptsLeft) {
        if (attemptsLeft <= 0) return drainBalls;   // give up and shoot anyway

        LinkedHashMap<BooleanSupplier, Command> options = new LinkedHashMap<>();
        options.put(() -> squinting.seeID() >= 0, drainBalls);
        options.put(() -> true,
                sequential(goToNextGoal(), shootOrRelocate(attemptsLeft - 1)));
        return branch(options);
    }




}
