package org.firstinspires.ftc.teamcode.subsystems;

import androidx.annotation.NonNull;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.control.ShootyBrain;
import org.firstinspires.ftc.teamcode.control.field.Field;
import org.firstinspires.ftc.teamcode.control.functionality.MasterTrait;
import org.firstinspires.ftc.teamcode.control.log.Loggable;
import org.firstinspires.ftc.teamcode.control.functionality.Testable;
import org.firstinspires.ftc.teamcode.control.functionality.DefaultUpdate;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.control.functionality.OpModeFunctions;
import org.firstinspires.ftc.teamcode.opModeFuncs.telopFuncs.Pollenvectoconf;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.LimelightLarp.BallSniffer;
import org.firstinspires.ftc.teamcode.subsystems.LimelightLarp.SauronHandler;
import org.firstinspires.ftc.teamcode.subsystems.LimelightLarp.TowerOfSauron;
import org.firstinspires.ftc.teamcode.subsystems.SensorStuff.ColorSensors;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Squinting;
import org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam.Webcam;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

/**
 *
 *
 * This is designed to both get rid of boilerplate code while allowing for easy
 * access to the devices.
 * Due to how FTC control hub works, this class, whenever initiated, must be closed as,
 * if not, the motor ptrs will point to invalid memory.
 * <pre>{@code
 * public Master ut = new Master(Opmode);
 *  //opmode end function
 * public void stop(){
 *     ut.close();
 * }
 *
 * //you could also use a try with resources to auto close
 *
 * try (Master ut = new Master(opmode)){
 *     //program
 * }catch (Exception e){
 *     //other stuff
 * }
 * //auto closes here
 *
 *
 * // using get function
 * Master master = new Master(opmode);
 * DcMotorSimple = master.get("motor_name"); // Auto converts to DcmotorSimple if you gave right name
 * master.close();
 *
 * //Despite being auto closeable, it is best practice to call the clean up ptrs function at the begging of your program incase the previous program interuppted before reaching a close statement
 *
 *
 * }
 *
 *
 * </>
 * **/
public class Master implements Testable, DefaultUpdate, Loggable, MasterTrait {

  //Collect all the motors and other devices at once, and you don't need to call hardwaremap.get multiple times
  private volatile HashMap<String, HardwareDevice> devices = null;
  //private Pose targetPose;

  @Override
  public String log() {
    throw TODO();
  }

  @Override
  public void update() {
    //currentPose= this.follower.pose();

    


    //this.targetPose = this.target.closestTarget(Master.color, this.currentPose);

    this.func.update.accept(this);
    //throw TODO();
  }

  @Override
  public Master getMaster(){
    return this;
  }
  @Override
  public HardwareMap getHM(){
    return this.opmode.hardwareMap;
  }

  @Override
  public ColorSensors getColorSensors() {
    return this.colorSensors;
  }


  @Override
  public SauronHandler getLLHandler() {
    return this.sauron;
  }

  @Override
  public BallSniffer getBallSniffer() {
    return this.balls;
  }

  @Override
  public Follower getFollower() {
    return this.follower;
  }

  private final Intake intake;
  private final Drivetrain drivetrain;
  private final ShootyBrain shooty;

  public void start(){
//    this.intake = new Intake(this);
//    this.drivetrain = new Drivetrain(this);
//    this.shooty= new ShootyBrain(this);
//    //all new devices have to be made before this function call, or a nullptr exception could be thrown
    this.func.start.accept(this);
  }

  public void stop(){
    this.func.fin.accept(this);
  }

  @Override
  public void test() throws InterruptedException {
      throw TODO();
  }

  @Override
  public OpMode getOpMode() {
    return this.opmode;
  }

  @Override
  public Drivetrain getDrivetrain() {
    return this.drivetrain;
  }

  @Override @NonNull
  public ShootyBrain getShootyBrain() {
    return this.shooty;
  }

  @Override
  public Intake getIntake() {
    return this.intake;
  }

  //So you only have to actually call all the get methods once
  public enum TeamColor{RED(0), BLUE(1); public final int index; TeamColor(int index){this.index = index;}}
  private static TeamColor color;

  public final OpMode opmode;

  public final Follower follower;

  public final OpModeFunctions func;

  public final ColorSensors colorSensors;
  public final SauronHandler sauron;
  public final BallSniffer balls;

  public final Squinting squinter;
  public final Webcam webcam;

  public final Gate gate;
  public final Pollenvectoconf pollenvectoconf;


  public Master(OpMode op, TeamColor color, OpModeFunctions auto){
    if (op == null || color==null || auto == null || !auto.isSafe()) throw new RuntimeException("Need an opmode for Master");
    //All the device naming and getting goes here
    this.open(op);
    Master.color = color;
    this.follower= Constants.create(op.hardwareMap);




    this.pollenvectoconf = new Pollenvectoconf(this);
    this.opmode = op;

    this.func =auto;
    this.balls= new BallSniffer(this);
    this.drivetrain =new Drivetrain(this);
    this.intake = new Intake(this);
    this.webcam = new Webcam(this);
    this.squinter = new Squinting(this);
    this.gate = new Gate(this);
    this.colorSensors = new ColorSensors(this);
    this.shooty = new ShootyBrain(this);


    this.sauron = new SauronHandler(new TowerOfSauron(this));









  }

  public void init(){
    this.func.init.accept(this);
  }


  //STATES LOGIC

  //An idea for states for the robot
  public enum States{SHOOTING, DRIVING, PARKING, EXTRACTING}

  public States getState(){return state;}

  public void setState(States state){this.state = state;}

  States state = States.DRIVING;

  
  //REVERSE LOGIC

  //make motor direction switches less verbose
  //Master.reverse("MotorName");
  public static <T extends DcMotorSimple> void reverseMotorAndCRServoIGB(@NonNull T[] motors){
    for (DcMotorSimple motor : motors){
    switch (motor.getDirection()){
      case REVERSE:
        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        break;
      case FORWARD:
        motor.setDirection(DcMotorSimple.Direction.REVERSE);
        break;


    }   
    }
  
  } 

  //Master.reverse("ServoName")
  public static <T extends Servo> void reverseServo(@NonNull T[] servos){

    for (Servo servo : servos){
    switch (servo.getDirection()){
      case REVERSE:
        servo.setDirection(Servo.Direction.FORWARD);
        break;
      case FORWARD:
        servo.setDirection(Servo.Direction.REVERSE);
        break;
        
    }   
    }
  
  }

  //DRIVER STATION LOGIC
  /**
   *
   * @param op
   * This function is used by constructor, but it can be used to reopen a closed
   * master. Note that the map is static, so closing one master closes all, and same for opening!
   * It takes in an opmode
   * and goes through all the hardware, assigning a device to a string in the hash map.
   * <pre>{@code
   *
   * Master master = new Master(op);
   * //code
   * master.close();
   * //more code and now we need master again
   * master.open();
   *
   * }</>
   */

  private void open(@NotNull OpMode op){
    this.devices = new HashMap<>();

    devices.put("frontLeftMotor",      op.hardwareMap.dcMotor.get("frontLeftMotor")); //port 0
    devices.put("backLeftMotor",       op.hardwareMap.dcMotor.get("backLeftMotor")); // port 1
    devices.put("frontRightMotor",     op.hardwareMap.dcMotor.get("frontRightMotor")); // port 2
    devices.put("backRightMotor",      op.hardwareMap.dcMotor.get("backRightMotor")); // port 3
    devices.put("intake",              op.hardwareMap.dcMotor.get("intakeMotor")); // port 1
    devices.put("roller",              op.hardwareMap.dcMotor.get("rollersMotor")); // port 2
    devices.put("webcam1",             op.hardwareMap.get(WebcamName.class, "Webcam 1"));
    devices.put("shooter",             op.hardwareMap.get(DcMotorEx.class, "flyMotor")); // port 3
    devices.put("shooterTwo",          op.hardwareMap.get(DcMotorEx.class, "flyMotor2")); // port 0
    devices.put("gate",                op.hardwareMap.servo.get("pollenGate")); //port 5
    devices.put("gate2",               op.hardwareMap.servo.get("nectarGate"));//port 2
    devices.put("ramp",                op.hardwareMap.servo.get("ramp"));//port 0
//    devices.put("firstSensor",         op.hardwareMap.get(ColorSensor.class, "firstSensor"));//chub port 2
//    devices.put("secondSensor",         op.hardwareMap.get(ColorSensor.class, "secondSensor")); // chub port 3
//    devices.put("thirdSensor",         op.hardwareMap.get(ColorSensor.class, "thirdSensor")); // ehub port 0
    devices.put("fourthSensor",        op.hardwareMap.get(ColorSensor.class, "fourthSensor")); // ehub port 1
    devices.put("fifthSensor",         op.hardwareMap.get(ColorSensor.class, "fifthSensor")); // ehub port 2

  }


  

  public static <T extends DcMotorSimple> void reverseMotorAndCRServoIGB(@NonNull T motor){
    Master.reverseMotorAndCRServoIGB(new DcMotorSimple[]{motor});
  }

  @Override
  public Squinting getSquinter(){
    return this.squinter;
  }

  @Override
  public Webcam getWebcam() {
    return this.webcam;
  }

  @Override
  public Gate getGate(){
    return gate;
  }

  @Override
  public Pollenvectoconf getPollenvectoconf() {
    return this.pollenvectoconf;
  }


  public static <T extends HardwareDevice> void reverse(@NonNull T[] device){
    byte i =0;
    for(T dev : device){
      if(dev instanceof DcMotorSimple){
        Master.reverseMotorAndCRServoIGB((DcMotorSimple)device[i]);
        i++;
        
      } else if(dev instanceof Servo){
        Master.reverseServo(new Servo[]{(Servo)device[i]});
      }  else{ /*maybe just do nothing or maybe throw error*/}
        
        
    }  
    

  }


  /**
   *
   * @param name
   * @return T
   * @param <T>
   *
   * This works as a generic get function that can give any stored device
   *
   * <pre>{@code
   * Master.cleanUpPtrs();
   * Master master =new Master(opmode);
   * Servo servo = master.get("servo name");
   * DcMotorEx motor  = master.get("motor name");
   *
   * }</>
   *
   */
  @Override
  @SuppressWarnings("unchecked") 
  public <T extends HardwareDevice> T get(String name) {
    //if(!haveIBeenLookedAt) throw new RuntimeException("Utility has been closed! OpMode is no longer available, must reopen.");
    T ret;
    HardwareDevice dev = (devices.get(name));

    if (dev == null) throw new RuntimeException("Device " + name + "does not exist");

    try {
      ret = (T) dev;
    } catch (ClassCastException e) {
      throw new IllegalArgumentException(e.toString() + "\nDevice name:" + name);
    }
    return ret;

  }


  //BUM LARP LOGIC
  public static RuntimeException TODO(){
    return new RuntimeException("TODO!");
  }

  public static RuntimeException TODO(String str){
    return new RuntimeException("TODO!" + str);
  }




  //TARGET LOGIC
  public static TeamColor getTeam(){return color;}

  public enum Target{
    SEESAW,
    FLOWERS;



    private Pose closestRedSeesaw(Pose pose){
      double distance_bottom = pose.distance(Field.redGoalBottom);
      double distance_top = pose.distance(Field.redGoalTop);
      return (distance_top <= distance_bottom) ? Field.redGoalTop : Field.redGoalBottom;

    }

    private Pose closestBlueSeesaw(Pose pose){

      double distance_bottom = pose.distance(Field.blueGoalBottom);
      double distance_top = pose.distance(Field.blueGoalTop);
      return (distance_top <= distance_bottom) ? Field.blueGoalTop : Field.blueGoalBottom;


    }

    private Pose closestSeesaw(Pose pose){

      switch(Master.color){
        case RED:
          return closestRedSeesaw(pose);
        case BLUE:
          return closestBlueSeesaw(pose);
        default:
          throw Master.TODO();

      }

    }

    private Pose closestFlower(Pose pose){

      throw Master.TODO();
    }

    public Pose closestTargetPose(Pose pose){
      switch (this){
        case SEESAW:
          return closestSeesaw(pose);
        case FLOWERS:
          return closestFlower(pose);
        default: throw Master.TODO();
      }

    }
    // final PoseBody body;

    // Target(PoseBody bod){
    //     this.body = bod;
    // }
  }
  public Target target = Target.SEESAW;
  public Target getTarget(){return target;}
  public void setTarget(Target targ) {this.target = targ;}

  //returns the current pos of Robot
  Pose currentPose = new Pose(0,0);
  public Pose getPose() {return currentPose;}




  public static boolean isNull(Object obj) { return obj == null; }








}
