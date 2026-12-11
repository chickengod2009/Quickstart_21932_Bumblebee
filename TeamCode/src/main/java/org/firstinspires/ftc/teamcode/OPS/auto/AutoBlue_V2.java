package org.firstinspires.ftc.teamcode.OPS.auto;


import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.control.functionality.OpModeFunctions;
import org.firstinspires.ftc.teamcode.subsystems.Master;

import java.util.List;

@Configurable
@Autonomous(name = "AutoBlue_V2", group = "Autos")
public class AutoBlue_V2 extends LinearOpMode {

    Master master;
    public void inits() {
        master = new Master(this, Master.TeamColor.BLUE, OpModeFunctions.AUTON_TWO);
        master.init();
    }
    public void starts(){
        master.start();
    }

    public void loops(){
        master.update();

    }

    public void stops(){
        master.stop();
    }
    @Override
    public void runOpMode() throws InterruptedException {
        inits();

        waitForStart();
        starts();
//        List<LynxModule> allHubs = hardwareMap.getAll(LynxModule.class);
//
//        for (LynxModule hub : allHubs) {
//            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
//        }

        while (opModeIsActive()) {
//            for (LynxModule hub : allHubs) {
//                hub.clearBulkCache();
//            }
            loops();
            if (isStopRequested()) {
                stops();
            }
        }
    }
}
