package org.firstinspires.ftc.teamcode.subsystems.ShillapoforWebcam;

import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainPedro;
import org.firstinspires.ftc.teamcode.subsystems.Master;

public class Squinting {
    Webcam webcam;
    Drivetrain drive;
    private double bearingRange = 10, correctionSpeed = 1, pitchRange = 10, speedThresh;
    private int tagID =0;


    public boolean isActive(){
        return webcam.isActive();
    }

    public void prime(){

        webcam.resumeStream();
    }
    public void unPrime(){
        webcam.stopStream();
    }

    public Squinting (Master master) {
        webcam = master.getWebcam();
//        drive = master.getDrivetrain();
    }

    public void aiming() {
//        if (webcam.getTagPose(tagID).bearing > bearingRange) {
//            drive.manualUpdate(0,0, -correctionSpeed);
//        }
//        else if (webcam.getTagPose(tagID).bearing < -bearingRange) {
//            drive.manualUpdate(0,0, correctionSpeed);
//        }


        Webcam.TagPose pose = webcam.getTagPose(tagID);

        if(pose == null){
            return;
        }

        double yaw = pose.yaw;


        if (Math.abs(yaw) <= bearingRange){
            return;
        }
        double minTurn =  .1;
        double dir = yaw <0 ?  1 : -1;
        double rate = .05;
        double turn = rate * yaw;
        turn = Math.max(Math.abs(turn), (minTurn)) * dir;

        drive.setAimTurn(Drivetrain.clamp(turn, Drivetrain.AIM_MAX_TURN), 100000);




    }

    public void adjusting() {
        //TODO: larp some speed formula to adjust based off of range (dist)
    }

    public int targeting() {
        switch (Master.getTeam()) {
            case BLUE:
                if (webcam.getTagPose(44) != null) {
                    tagID = 44;
                }
                else if (webcam.getTagPose(43) != null) {
                    tagID = 43;
                }
                if (webcam.getTagPose(40) != null) {
                    tagID = 40;
                }
                else if (webcam.getTagPose(39) != null) {
                    tagID = 39;
                }
            break;

            case RED:
                if (webcam.getTagPose(31) != null) {
                    tagID = 31;
                }
                else if (webcam.getTagPose(32) != null) {
                    tagID = 32;
                }
                if (webcam.getTagPose(35) != null) {
                    tagID = 35;
                }
                else if (webcam.getTagPose(36) != null) {
                    tagID = 36;
                }
            break;
        }
        return tagID;
    }


    public int seeID(){
        return this.webcam.getLatestDetections();
    }
    public int seeIDColor(){
        int g = this.webcam.getLatestDetections();
        switch (Master.getTeam()){
            case RED:
                if(g < 38 || g> 45) g=-1;
                break;
            case BLUE:
                if(g < 30 || g>= 38) g=-1;
                break;
        }
        return g;
    }

    public double rangeFrom(int tagID){
        Webcam.TagPose tag = webcam.getTagPose(tagID);
        if (tag == null) return -1;
        return tag.range;
    }

    public void correctChuddedAim() {
        webcam.resumeStream();
        targeting();
        aiming();
        adjusting();
    }
}
