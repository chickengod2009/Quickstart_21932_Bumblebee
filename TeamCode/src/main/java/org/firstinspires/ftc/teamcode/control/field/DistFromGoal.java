package org.firstinspires.ftc.teamcode.control.field;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.subsystems.Master;

public class DistFromGoal {
    static Master master;
    static Pose goalPose;
    public DistFromGoal(Master master) {
        DistFromGoal.master = master;
    }

    public void pickGoal() {
        switch (Master.getTeam()) {
            case BLUE:
                if (master.getFollower().pose().y() < 70.55) {
                    goalPose = Field.blueGoalBottom;
                }
                else goalPose = Field.blueGoalTop;
                break;
            case RED:
                if (master.getFollower().pose().y() < 70.55) {
                    goalPose = Field.redGoalBottom;
                }
                else goalPose = Field.redGoalTop;
                break;
        }
    }
    public static double distMath() {
        double a = Math.abs(master.getPose().x() - goalPose.x()); //I realized I don't need the abs too late...
        double b = Math.abs(master.getPose().y() - goalPose.y());
        return Math.sqrt(a*a + b*b);
    }

    public void update() {
        pickGoal();
        distMath();
    }
}
