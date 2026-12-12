package org.firstinspires.ftc.teamcode.opModeFuncs.autoFuncs;

import static com.pedropathing.api.Paths.*;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.config.Modifier;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.InterruptedBehavior;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.utils.Timer;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.branch;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.teamcode.control.ShootyBrain;
import org.firstinspires.ftc.teamcode.pedro.Constants;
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

    // Poses
    private final Pose startPose;

    //BLUE POSES
    private final PoseFactory poseFactoryBlue = PoseFactory.degrees();

    private final Pose bluePose = poseFactoryBlue.of(85.5506, 133.8993, 180);
    private final Pose path1Blue = poseFactoryBlue.of(85.5007, 124.6212, 180);
    private final Pose point2Blue = poseFactoryBlue.of(132.6558, 134.4255, 0.2387);
    private final Pose point2Control1Blue = poseFactoryBlue.of(91.1311, 134.2525, 0);
    private final Pose point3Blue = poseFactoryBlue.of(85.2508, 18.4181, 9.0554);
    private final Pose point3Control1Blue = poseFactoryBlue.of(114, 23, 0);
    private final Pose point4Blue = poseFactoryBlue.of(94.4349, 13.5827, -90);
    private final Pose point5StartBlue = poseFactoryBlue.of(94.4349, 13.5827, -90);
    private final Pose point5Blue = poseFactoryBlue.of(85.5985, 18.0958, 0);
    private final Pose point6Blue = poseFactoryBlue.of(127.57, 93.8943, -0.9416);
    private final Pose point6Control1Blue = poseFactoryBlue.of(119.1947, 31.9578, 0);
    private final Pose point6Control2Blue = poseFactoryBlue.of(101.3551, 94.3251, 0);
    private final Pose point7StartBlue = poseFactoryBlue.of(127.57, 93.8943, 0);
    private final Pose point7Blue = poseFactoryBlue.of(85.4412, 124.119, 180);
    private final Pose point8Blue = poseFactoryBlue.of(132.0325, 47.6168, -90.188);
    private final Pose point8Control1Blue = poseFactoryBlue.of(132.2355, 109.4909, 0);
    public Path path1Blue() {
        return Paths.line(bluePose, path1Blue).linear(bluePose, path1Blue);
    }

    public Path path2Blue() {
        return Paths.curve(follower.pose(), point2Control1Blue, point2Blue).tangent()
                .with(Constants.foresightConfig.maxPathSpeed.at(.5));
    }

    public Path path3Blue() {
        return Paths.curve(follower.pose(), point3Control1Blue, point3Blue).heading(Interpolator.piecewise().until(.7, Interpolator.tangent.reverse()).until(1, Interpolator.linear(follower.pose().heading(), 0)));
    }

    public Path path4Blue() {
        return Paths.line(follower.pose(), point4Blue).constant(point4Blue);
    }

    public Path path4BlueSpecial() {

        switch (this.position){
            case ShootingFar:
                return Paths.line(follower.pose(), point4Blue).constant(point4Blue);
            case ShootingClose:
                return Paths.curve(follower.pose(),new Pose(153.05,90.28), point4Blue)
                        .constant(point4Blue);//.heading(Interpolator.piecewise().until(.7, Interpolator.tangent).until(1, Interpolator.linear(follower.pose(), point4Blue)));
        }

        return null;


    }

    public Path path5Blue() {
        return Paths.line(follower.pose(), point5Blue).linear(point5StartBlue, point5Blue);
    }

    public Path path6Blue() {
        return Paths.curve(follower.pose(), point6Control1Blue, point6Control2Blue, point6Blue).tangent();
    }

    public Path path7Blue() {
        return Paths.line(follower.pose(), point7Blue).linear(point7StartBlue, point7Blue);
    }

    public Path path8Blue() {
        return Paths.curve(follower.pose(), point8Control1Blue, point8Blue).tangent();
    }


    //RED POSES
    private final PoseFactory poseFactoryRed = PoseFactory.degrees().mirrorX(70.75).mirrorY(70.75);

    private final Pose redPose = poseFactoryRed.of(85.5506, 133.8993, 180);
    private final Pose path1Red = poseFactoryRed.of(85.5007, 124.6212, 180);
    private final Pose point2Red = poseFactoryRed.of(132.6558, 134.4255, 0.2387);
    private final Pose point2Control1Red = poseFactoryRed.of(91.1311, 134.2525, 0);
    private final Pose point3Red = poseFactoryRed.of(85.2508, 18.4181, 9.0554);
    private final Pose point3Control1Red = poseFactoryRed.of(114, 23, 0);
    private final Pose point4Red = poseFactoryRed.of(94.4349, 13.5827, -90);
    private final Pose point5StartRed = poseFactoryRed.of(94.4349, 13.5827, -90);
    private final Pose point5Red = poseFactoryRed.of(85.5985, 18.0958, 0);
    private final Pose point6Red = poseFactoryRed.of(127.57, 93.8943, -0.9416);
    private final Pose point6Control1Red = poseFactoryRed.of(119.1947, 31.9578, 0);
    private final Pose point6Control2Red = poseFactoryRed.of(101.3551, 94.3251, 0);
    private final Pose point7StartRed = poseFactoryRed.of(127.57, 93.8943, 0);
    private final Pose point7Red = poseFactoryRed.of(85.4412, 124.119, 180);
    private final Pose point8Red = poseFactoryRed.of(132.0325, 47.6168, -90.188);
    private final Pose point8Control1Red = poseFactoryRed.of(132.2355, 40, 0);

    public Path path1Red() {
        return Paths.line(redPose, path1Red).linear(redPose, path1Red);
    }

    public Path path2Red() {
        return Paths.curve(path1Red, point2Control1Red, point2Red).tangent();
    }

    public Path path3Red() {
        return Paths.curve(point2Red, point3Control1Red, point3Red).tangent();
    }

    public Path path4Red() {
        return Paths.line(point3Red, point4Red).constant(point4Red);
    }
    public Path path4RedSpecial() {

        switch (this.position){
            case ShootingFar:
                return Paths.line(follower.pose(), point4Red).constant(point4Red);
            case ShootingClose:
                return Paths.curve(follower.pose(),new Pose(46,130), point4Red)
                        .constant(point4Red);//.heading(Interpolator.piecewise().until(.7, Interpolator.tangent).until(1, Interpolator.linear(follower.pose(), point4Blue)));
        }

        return null;


    }

    public Path path5Red() {
        return Paths.line(point4Red, point5Red).reverseTangent();
    }

    public Path path6Red() {
        return Paths.curve(point5Red, point6Control1Red, point6Control2Red, point6Red).tangent();
    }

    public Path path7Red() {
        return Paths.line(point7StartRed, point7Red).linear(point7StartRed, point7Red);
    }

    public Path path8Red() {
        return Paths.curve(point7Red, point8Control1Red, point8Red).tangent();
    }

    public Pos position = Pos.ShootingClose;

    private int failedAttempts =0;

    public CommonPaths(Master master, Master.TeamColor teamColor) {
        this.master = master;
        switch (teamColor) {
            case BLUE: startPose = bluePose; break;
            case RED: startPose = redPose; break;
            default: startPose = path1Blue;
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
                waitUntil(() -> pathTimer.seconds() >= 10)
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
            .setDone(() -> shootTimer.seconds() > 3.5)
            .setEnd(endCondition -> {
                shooter.deactivate();
                //gate.setAllPosition("close");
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


    private Path specialTopBlue(){
        Pose cp1 = new Pose(110, 10,180);
        Pose cp2 = new Pose(141, 82, 180);
        Pose cp3 = new Pose(108,104, 180);
        return curve(
                follower.pose(),
                cp1,
                cp2,
                cp3,
                new Pose(86, 116, 180)
        ).heading(Interpolator.piecewise().until(.65, Interpolator.tangent).until(1, Interpolator.linear(follower.pose().heading(), Math.toRadians(180))));
    }
    private Path specialTopRed(){
        PoseFactory fact = new PoseFactory((Pose pose) -> pose, true).mirrorX(71);
        Pose cp1 = fact.of(110, 10, 180);
        Pose cp2 = fact.of(141, 82,180);
        Pose cp3 =  fact.of(108,104, 180);
        return curve(
                follower.pose(),
                cp1,
                cp2,
                cp3,
                fact.of(86, 116, 180)
        ).heading(Interpolator.piecewise().until(.65, Interpolator.tangent).until(1, Interpolator.linear(follower.pose().heading(), Math.toRadians(180))));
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
                fact.of(86, 125,0 )
        ).heading(Interpolator.piecewise().until(.65, Interpolator.tangent).until(1, Interpolator.linear(follower.pose().heading(), 0)));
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
        ).heading(Interpolator.piecewise().until(.65, Interpolator.tangent).until(1, Interpolator.linear(follower.pose().heading(), 0)));
    }

    public Path assumePosition180(){
        return line(follower.pose(), new Pose(follower.pose().x(), follower.pose().y(), 180));
    }
//    private Path flowerShoot1() {
//        return path(toFlower1(), toScore2());
//    }
//    private Path flowerShoot2() {
//        return path(toFlower2(), toScore1());
//
//    }


    public Path specialParkBlue(){

        return curve(follower.pose(), new Pose(142,110), point8Blue).tangent();


    }
    public Path specialParkRed(){

        switch (position){
            case ShootingClose:
                return curve(follower.pose(), new Pose(13,30), point8Blue).tangent();
            case ShootingFar:
                return line(follower.pose(), point8Blue).tangent();
        }

        return null;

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
                followLazy(this::path1Blue),
                drainBalls,
                //Commands.instant(()->intake.setAllPower(Intake.intakeSpeed)),
                followLazy(this::path2Blue),
                followLazy(this::path3Blue),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
                followLazy(this::path4Blue),
                followLazy(this::path5Blue),
                drainBalls,
                followLazy(this::path6Blue),
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
                followLazy(this::path7Blue),
                //TODO: add automated pathing
                followLazy(this::path8Blue),
                Commands.instant(()->intake.setAllPower(0))

        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }

    public Command commonPathsBlue_V2() {

        return sequential(
                Commands.instant(() -> {ramp.setRampPosition(FlowerRamp.UP); ramp.update();}),
                followLazy(this::path1Blue),
                Commands.instant(() -> position = Pos.ShootingClose),
                drainBalls,
                Commands.instant(() -> Constants.foresightConfig.maxPathSpeed.set(.7)),
                followLazy(this::path2Blue),
                Commands.instant(() -> Constants.foresightConfig.maxPathSpeed.set(1.0)),
                followLazy(this::path3Blue),
                Commands.instant(() -> position = Pos.ShootingFar),
                shootOrRelocate(2),
                //Commands.instant(() -> {ramp.setRampPosition(FlowerRamp.DOWN); ramp.update();}),
//                waitMs(100),
//                followLazy(this::path4BlueSpecial),
//                waitMs(1000),
//                Commands.instant(() -> {ramp.setRampPosition(FlowerRamp.UP); ramp.update();}),
                followLazy(this::specialParkBlue)
//                followLazy(this::path5Blue),
//                Commands.instant(() -> position = Pos.ShootingClose),
//                shootOrRelocate(2),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
//                followLazy(this::path6Blue),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
//                followLazy(this::path7Blue),
//                //TODO: add automated pathing
//                followLazy(this::path8Blue)
        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }

    public Command commonPathsRed_V2() {

        return sequential(
                followLazy(this::path1Red),
                Commands.instant(() -> position = Pos.ShootingClose),
                drainBalls,
                Commands.instant(() -> Constants.foresightConfig.maxPathSpeed.set(.7)),
                followLazy(this::path2Red),
                Commands.instant(() -> Constants.foresightConfig.maxPathSpeed.set(1.0)),
                followLazy(this::path3Red),
                Commands.instant(() -> position = Pos.ShootingFar),
                shootOrRelocate(2)
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
//                followLazy(this::path4RedSpecial),
//                Commands.instant(() -> {ramp.setRampPosition(FlowerRamp.UP); ramp.update();}),
//                followLazy(this::path5Blue),
//                Commands.instant(() -> position = Pos.ShootingClose),
//                shootOrRelocate(2),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
//                followLazy(this::path6Blue),
//                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
//                followLazy(this::path7Blue),
//                //TODO: add automated pathing
//                followLazy(this::path8Blue)
        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }


    public Command commonPathsRed() {

        return sequential(
                followLazy(this::path1Red),
                drainBalls,
                Commands.instant(()->intake.setAllPower(Intake.intakeSpeed)),
                followLazy(this::path2Red),
                followLazy(this::path3Red),
                drainBalls,
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.DOWN)),
                followLazy(this::path4Red),
                followLazy(this::path5Red),
                drainBalls,
                followLazy(this::path6Red),
                Commands.instant(() -> ramp.setRampPosition(FlowerRamp.UP)),
                followLazy(this::path7Red),
                //TODO: add automated pathing
                followLazy(this::path8Red),
                Commands.instant(()->intake.setAllPower(0))

        ).setInterruptedBehavior(InterruptedBehavior.SUSPEND);
    }
    public Command pathTest() {

        return sequential(
                follow(follower, path1Blue()),
                follow(follower, path2Blue()),
                follow(follower, path3Blue()),
                follow(follower, path4Blue()),
                follow(follower, path5Blue()),
                follow(follower, path6Blue()),
                follow(follower, path7Blue()),
                follow(follower, path8Blue())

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
    public Command commonPaths_V2(){
        if(master != null){
            switch (Master.getTeam()){
                case RED:
                    return commonPathsRed_V2();
                case BLUE:
                    return commonPathsBlue_V2();
            }
        }
        return null;
    }


    private Command shootOrRelocate(int attemptsLeft) {
        if (attemptsLeft <= 0) return drainBalls;   // give up and shoot anyway

        BooleanSupplier seesTag = () -> {
            int u =squinting.seeID();
            switch (Master.getTeam()){
                case RED:
                    return 31 <= u &&  u<=36;
                case BLUE:
                    return 39<=u && u<=44;
            }
            return false;
        };

        LinkedHashMap<BooleanSupplier, Command> options = new LinkedHashMap<>();
        options.put(seesTag, drainBalls);
        options.put(() -> true,
                sequential(goToNextGoal(), shootOrRelocate(attemptsLeft - 1)));

        return sequential(
                race(waitUntil(seesTag), waitMs(500)),  // up to 500 ms to find a tag
                branch(options));
    }




}
