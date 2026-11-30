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
        c.xPodOffset.set(4.543253981222318);
        c.yPodOffset.set(-7.10736);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.4517064475227552);
                Controller secondaryTranslationalForward = Controller.proportional(0.1668934625410872);
                Controller primaryTranslationalLateral = Controller.proportional(0.9302796942842996);
                Controller secondaryTranslationalLateral = Controller.proportional(0.3437134895068097);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.013271719724823293));
                c.brake.set(Controller.proportionalFeedforward(0.011280961766099799));

                c.headingFeedback.set(Controller.proportional(7.850669364381212));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06041816710239658, 0.007243711268429954));

                c.linearBrakeCoefficients.set(Matrix.diag(0.07813347273331787, 0.05277424783391251));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.00222452383943784, 0.001821584797543751));

                c.maxAchievableForwardVelocity.set(81.30643571441472);
                c.maxAchievableStrafeVelocity.set(61.778111307256);
                c.naturalForwardDeceleration.set(38.32370302398072);
                c.naturalStrafeDeceleration.set(80.27302303537591);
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