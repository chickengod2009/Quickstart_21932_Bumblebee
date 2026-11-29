package org.firstinspires.ftc.teamcode.control.field;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.subsystems.Master;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;

public class Field {


    public static PoseBody seesaws(){

        Pose topLeft = new Pose(46,90);
        Pose topRed = new Pose(58,80);
        Pose topBlue = new Pose(84,80);
        Pose topRight = new Pose(95,90);
        Pose bottomRight = new Pose(95,52);
        Pose bottomBlue = new Pose(84,60);
        Pose bottomRed = new Pose(58,60);
        Pose bottomLeft = new Pose(46,52);

        return new PoseBody((ArrayList<Pose>) Arrays.asList(new Pose[]{topLeft,topRed,topBlue,topRight,bottomRight,bottomBlue,bottomRed,bottomLeft}));
        
        

    }

    public static PoseBody[] all(){
        throw Master.TODO();
    }
    public static final Pose redGoalTop =
         new Pose(58,91);
    public static final Pose redGoalBottom =
            new Pose(58,50);
    public static final Pose blueGoalTop =
            new Pose(84,91);
    public static final Pose blueGoalBottom =
            new Pose(84,50);

    public static void l(Pose po){
        po.invert();
    }

}
