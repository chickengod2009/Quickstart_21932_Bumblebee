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
                Controller primaryTranslationalForward = Controller.proportional(0.4867087139957791);
                Controller secondaryTranslationalForward = Controller.proportional(0.17982586472508413);
                Controller primaryTranslationalLateral = Controller.proportional(1.318234815954651);
                Controller secondaryTranslationalLateral = Controller.proportional(0.48705254061223374);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.014225695037402421));
                c.brake.set(Controller.proportionalFeedforward(0.012091840781792058));

                c.headingFeedback.set(Controller.proportional(10.597250836006435));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.057208519066691166, 0.007257679726940079));

                c.linearBrakeCoefficients.set(Matrix.diag(0.09232675128527268, 0.0546871944170431));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.001719801649916251, 0.0019506128347252607));

                c.maxAchievableForwardVelocity.set(74.08441850790237);
                c.maxAchievableStrafeVelocity.set(51.815510688585036);
                c.naturalForwardDeceleration.set(32.26341478198334);
                c.naturalStrafeDeceleration.set(74.13441458147776);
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