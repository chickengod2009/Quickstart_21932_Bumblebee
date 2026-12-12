package org.firstinspires.ftc.teamcode.opModeFuncs.autoFuncs;

import static com.pedropathing.ivy.Scheduler.schedule;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.control.AutonPackage;
import org.firstinspires.ftc.teamcode.control.functionality.MasterTrait;
import org.firstinspires.ftc.teamcode.subsystems.SensorStuff.ColorSensors;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Master;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

public class Auton_Two {
    private static MasterTrait master;
    static CommonPaths CP;
    static ColorSensors CSensors;
    static Intake intake;
    //static Shooter shooter;
    static private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    public final Pose endPose = poseFactory.of(123, 46, -90);



    public static void init(MasterTrait master) {
        Auton_Two.master = master;
        Scheduler.reset();
        follower = master.getFollower();
        CP = new CommonPaths(master.getMaster(), Master.getTeam());
        CSensors = master.getColorSensors();
        intake = master.getIntake();
        //shooter = new Shooter(master.getMaster());
        Scheduler.reset();
        follower.update();
        master.getPollenvectoconf().setPollenOffset(-50);

    }

    public static void start(MasterTrait master) {
        schedule(CP.commonPaths_V2());
    }

    public static void loop(MasterTrait master) {
        if (!CP.shooting) {
            intake.setAllPower(Intake.intakeSpeed);
        }

        master.getShootyBrain().update();
        master.getShootyBrain().forceThink();
        intake.update();
        follower.update();
        Scheduler.execute();


        // add your other methods needed in the loop here
        master.getOpMode().telemetry.addData("Path", follower.currentPath() == CP.path1Blue());
        master.getOpMode().telemetry.addData("Drivetrain Power by Wheel", follower.drivetrain.debug().toString());
        master.getOpMode().telemetry.addData("busy?", follower.isBusy());
        master.getOpMode().telemetry.addData("Shooting?", CP.shooting);
        master.getOpMode().telemetry.addData("X", follower.pose().x());
        master.getOpMode().telemetry.addData("Y", follower.pose().y());
        master.getOpMode().telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        master.getOpMode().telemetry.addData("Follower Index" , follower.pathIndex());
        master.getOpMode().telemetry.update();
    }


   public static void fin(MasterTrait master) {
       AutonPackage.assignVariables(master.getFollower().pose());
   }

}
