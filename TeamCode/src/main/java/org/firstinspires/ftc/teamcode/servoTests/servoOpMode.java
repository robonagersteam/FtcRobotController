package org.firstinspires.ftc.teamcode.servoTests;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
@Disabled
@TeleOp
public class servoOpMode extends OpMode {

    servoExample bench = new servoExample();

    @Override
    public void init() {
        bench.init(hardwareMap);
    }

    @Override
    public void loop() {

        if (gamepad1.a) {
        bench.setServoRot2(1.0);
        bench.setServoRot3(1.0);
    }
        else {
            bench.setServoRot2(0);
            bench.setServoRot3(0);
        }
        if (gamepad1.b) {
            bench.setServoRot2(-1.0);
            bench.setServoRot3(-1.0);
        }
        else  {
            bench.setServoRot2(0);
            bench.setServoRot3(0);
        }
        }
}
