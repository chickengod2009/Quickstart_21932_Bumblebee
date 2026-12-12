package org.firstinspires.ftc.teamcode.control;

import com.pedropathing.math.Pose;

public class AutonPackage {

    private static Pose lastPose = new Pose(0,0,0);

    public static void assignVariables(Pose last){
        lastPose = last;
    }

    public static Pose getLastPose(){
        return lastPose;
    }





}
