package org.firstinspires.ftc.teamcode.OPS.test;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.control.functionality.OpModeFunctions;
import org.firstinspires.ftc.teamcode.subsystems.SensorStuff.ColorSensors;
import org.firstinspires.ftc.teamcode.subsystems.Master;
@Configurable
@TeleOp(name = "a communist, a conservative, and a liberal")
public class ColorSensorTest extends OpMode {
    Master master;
    ColorSensors CSensors;
    public static ColorSensors.RGB.SensorID ColorSensor= ColorSensors.RGB.SensorID.ONE;

    TelemetryManager telemetryManager;
    @Override
    public void init() {
        master = new Master(this, Master.TeamColor.BLUE, OpModeFunctions.TEST_1);
        CSensors = new ColorSensors(master);
        telemetryManager = PanelsTelemetry.INSTANCE.getTelemetry();
    }

    @Override
    public void loop() {
        CSensors.update();
        telemetryManager.addData("R Value: ", CSensors.getR(ColorSensor));
        telemetryManager.addData("G Value: ", CSensors.getG(ColorSensor));
        telemetryManager.addData("B Value: ", CSensors.getB(ColorSensor));
        telemetryManager.addData("hasBall", CSensors.hasBall(ColorSensor));
        telemetryManager.update(telemetry);
    }

}