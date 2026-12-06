package org.firstinspires.ftc.teamcode.OPS.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.control.functionality.OpModeFunctions;
import org.firstinspires.ftc.teamcode.subsystems.Master;

@TeleOp(name = "TeleopBlue", group = "Teleops")
public class TeleopBlue extends OpMode {
    Master master;

    public void init() {
        master = new Master(this, Master.TeamColor.BLUE, OpModeFunctions.TELOP);
        master.init();
    }

    public void start(){
        master.start();}

    public void loop(){
        master.update();

    }

    public void stop(){
        master.stop();
    }
}
