package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {


    public static MecanumConfig drivetrainConfig = new MecanumConfig(
            c -> {
                c.frontLeftName.set("frontLeftMotor");
                c.frontRightName.set("frontRightMotor");
                c.backLeftName.set("backLeftMotor");
                c.backRightName.set("backRightMotor");
                c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
                c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
                c.manualBrakeMode.set(true);
            }
    );
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(4.598570395642378);
        c.yPodOffset.set(-8.91815185546875);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
//                Controller primaryTranslationalForward = Controller.proportional(0.39576762356650785/2);
//                Controller secondaryTranslationalForward = Controller.proportional(0.14622556180215845);
//                Controller primaryTranslationalLateral = Controller.proportional(0.7709088242416028);
//                Controller secondaryTranslationalLateral = Controller.proportional(0.2848302114941101);
                Controller primaryTranslationalForward = Controller.proportional(0.15);
                Controller secondaryTranslationalForward = Controller.proportional(0.05);
                Controller primaryTranslationalLateral = Controller.proportional(0.15);
                Controller secondaryTranslationalLateral = Controller.proportional(0.05);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.011790091729946208));
                c.brake.set(Controller.proportionalFeedforward(0.010021577970454276));

                c.headingFeedback.set(Controller.proportional(7.7416298843423705));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06770975480592273, 0.006443823875351325));

                c.linearBrakeCoefficients.set(Matrix.diag(0.08561421134711776, 0.05984792746673952));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0023874163453195137, 0.0021207800370253264));

                c.maxAchievableForwardVelocity.set(81.98973160960338);
                c.maxAchievableStrafeVelocity.set(62.49998567759718);
                c.naturalForwardDeceleration.set(29.385920266548645);
                c.naturalStrafeDeceleration.set(79.34053821194891);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }

}