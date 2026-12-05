package org.firstinspires.ftc.teamcode.opModeFuncs.testFuncs;

import android.text.style.ImageSpan;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class PedroDrivetrainTest extends OpMode {
    Follower follower;
    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

    }

    @Override
    public void loop() {
        follower.manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        follower.update();
    }
}
