package org.firstinspires.ftc.teamcode.opModeFuncs.telopFuncs;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.control.ShootyBrain;
import org.firstinspires.ftc.teamcode.control.functionality.MasterTrait;
import org.firstinspires.ftc.teamcode.subsystems.SensorStuff.ColorSensors;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.FlowerRamp;
import org.firstinspires.ftc.teamcode.subsystems.Gate;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Squinting;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Webcam;

//@Configurable
public class TeleopFunctions {
  private static MasterTrait master;
  private static Follower follower;
  static ColorSensors CSensors;
  static Drivetrain drive;
  static FlowerRamp ramp;
  //static Gate gate;
  static Intake intake;
  static ShootyBrain shooter;
  static Webcam cam;
  static Squinting squinting;
  static Gate gate;
  static TelemetryManager telemetryManager;
  private static double driveSpeed;

  private enum STATE {LIVING, AGING, DYING}

  private static STATE state;


  public static void init(MasterTrait master) {
    //TeleopFunctions.master = master;
    follower = master.getFollower();
    follower.setPose(new Pose(133.53, 53.86, Math.toDegrees(-90)));
    CSensors = master.getColorSensors();
    drive = master.getDrivetrain();
    TeleopFunctions.ramp = new FlowerRamp(master.getMaster());
    gate = new Gate(master.getMaster());
    TeleopFunctions.intake = master.getIntake();
    TeleopFunctions.shooter = master.getShootyBrain();
    cam = master.getWebcam();
    TeleopFunctions.squinting = master.getSquinter();
    TeleopFunctions.telemetryManager = PanelsTelemetry.INSTANCE.getTelemetry();
    TeleopFunctions.driveSpeed = 1;
    TeleopFunctions.state = STATE.LIVING;

    master.getOpMode().telemetry.setMsTransmissionInterval(500);
    telemetryManager.setUpdateInterval(500);
  }


  public static void start(MasterTrait master) {
    shooter.setOverloadPollen(null);
    shooter.setOverloadNectar(null);
    master.getOpMode().telemetry.addLine(shooter.log());
    shooter.forceThink();

    cam.stopStream();
    TeleopFunctions.ramp.setRampPosition(FlowerRamp.UP);
  }


  public static void update(MasterTrait master) {
//    intake.setAllPower(0);
//    shooter.setOverloadPollen(pollenvectoconf.pollen);
//    shooter.setOverloadNectar(pollenvectoconf.nectar);
    drive.setDrive(master.getOpMode().gamepad1.left_stick_x, master.getOpMode().gamepad1.left_stick_y);
    drive.setAimTurn(master.getOpMode().gamepad1.right_stick_x, 5);
    if (master.getOpMode().gamepad2.left_trigger>.2 ) {
      state = STATE.LIVING;
    }
    if (master.getOpMode().gamepad2.aWasPressed()) {
      state = STATE.DYING;
    }
    if (master.getOpMode().gamepad2.yWasPressed()) {
      state = STATE.LIVING;
    }
    if (master.getOpMode().gamepad2.bWasPressed()) {
      state = STATE.AGING;
    }

    switch (state) {
      case LIVING:
        driveSpeed = 1;
        break;
      case AGING:
        driveSpeed = .75;
        break;
      case DYING:
        driveSpeed = .4;
        break;
    }
//      ------SHOOTING------
    cam.resumeStream();
    if (master.getOpMode().gamepad1.left_bumper) {
      squinting.correctChuddedAim();

    }

//        else if (master.getOpMode().gamepad1.left_bumper) {
//          cam.stopStream();
//        }

    if (master.getOpMode().gamepad1.right_bumper) {
      shooter.activate();

      telemetryManager.addLine("Activated");
    }
    else{
      shooter.deactivate();
      shooter.forceThink();
      if (master.getOpMode().gamepad1.right_trigger >= .5) {
        intake.setAllPower(Intake.intakeSpeed);
      }else{
        intake.setAllPower(0);
      }
    }

//      ------FLOWER------
    if (master.getOpMode().gamepad2.dpadDownWasPressed()) {
      ramp.setRampPosition(FlowerRamp.DOWN);
    }
    if (master.getOpMode().gamepad2.dpadUpWasPressed()) {
      ramp.setRampPosition(FlowerRamp.UP);
    }


//       ------INTAKE------



//      ------EJECT------
    if (master.getOpMode().gamepad1.a) {
      intake.setRollerPower(-.2);
    }
    if (master.getOpMode().gamepad1.b) {
      intake.setIntakePower(-.2);
    }
    if (master.getOpMode().gamepad1.y) {
      shooter.setOverloadNectar(-100.0);
      shooter.setOverloadPollen(-100.0);
    }
    else {
      shooter.setOverloadPollen(null);
      shooter.setOverloadNectar(null);
    }
//      ------OFFSETS------
    if (master.getOpMode().gamepad2.leftBumperWasPressed()) {
      pollenvectoconf.pollenOffset -= pollenvectoconf.offsetIncrement;
    }
    if (master.getOpMode().gamepad2.leftTriggerWasPressed()) {
      pollenvectoconf.nectarOffset -= pollenvectoconf.offsetIncrement;
    }
    if (master.getOpMode().gamepad2.rightBumperWasPressed()) {
      pollenvectoconf.pollenOffset += pollenvectoconf.offsetIncrement;
    }
    if (master.getOpMode().gamepad2.rightTriggerWasPressed()) {
      pollenvectoconf.nectarOffset += pollenvectoconf.offsetIncrement;
    }


//      ------LOCALIZE------
    if (master.getOpMode().gamepad2.leftTriggerWasPressed() && master.getOpMode().gamepad2.rightTriggerWasPressed()) {
      follower.setPose(new Pose(7.8, 8.97, -90));
    } // bottom right corner



    drive.update();
//  ------UPDATE------
    CSensors.update();
    ramp.update();

    intake.update();
    shooter.update();
    follower.update();

//  ------TELEMETRY------


    master.getOpMode().telemetry.addData("STATE", state);
    master.getOpMode().telemetry.addLine("------SHOOTER------");
    master.getOpMode().telemetry.addData("Pollen Vel", shooter.getMortar().getPollenTargetVelocity());
    master.getOpMode().telemetry.addData("Nectar Vel", shooter.getMortar().getNectarTargetVelocity());
    master.getOpMode().telemetry.addData("Offset (P)", pollenvectoconf.pollenOffset);
    master.getOpMode().telemetry.addData("Offset (N)", pollenvectoconf.nectarOffset);
    master.getOpMode().telemetry.addLine("------WEBCAM------");
    master.getOpMode().telemetry.addData("TagID", squinting.targeting());
    master.getOpMode().telemetry.addData("POS", follower.pose());
    master.getOpMode().telemetry.addData("ID", squinting.targeting());
    master.getOpMode().telemetry.addData("Targ", master.getMaster().getTarget());
    master.getOpMode().telemetry.addData("DIST CAM", squinting.rangeFrom(squinting.targeting()));
    master.getOpMode().telemetry.addData("PINPOINT DIST", master.getMaster().getTarget().closestTargetPose(master.getMaster().getPose()));

//    master.getOpMode().telemetry.addLine("------INTAKE------");
//    master.getOpMode().telemetry.addData("Intake Power", intake.getIntakePower());
//    master.getOpMode().telemetry.addData("Rollers Power", intake.getRollersPower());
//    master.getOpMode().telemetry.addLine("------FLOWER------");
//    master.getOpMode().telemetry.addData("Ramp Position", ramp.getRampPosition());
//    master.getOpMode().telemetry.addLine("------GATE------");
//    master.getOpMode().telemetry.addData("Gate Positions", shooter.getGate().getPosition());
//    master.getOpMode().telemetry.addLine("------COLOR SENSORS------");
//    master.getOpMode().telemetry.addData("Pollen", CSensors.bladderFullOfPollen());
//    master.getOpMode().telemetry.addData("Nectar", CSensors.bladderFullOfNectar());


    master.getOpMode().telemetry.update();
    telemetryManager.update(master.getOpMode().telemetry);

  }


  public static void end(MasterTrait master) {
    shooter.off();

  }
}




