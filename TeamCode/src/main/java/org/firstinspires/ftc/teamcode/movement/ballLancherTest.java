package org.firstinspires.ftc.teamcode.movement;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

@TeleOp(name = "ballLauncherTest")
public class ballLancherTest extends OpMode {
    
    ballLancer lancer = new ballLancer();
    servoExample bench = new servoExample();

    @Override
    public void init(){
        lancer.init(hardwareMap);
        bench.init(hardwareMap);
    }

    @Override
    public void loop(){
        if (gamepad1.a){
            lancer.ballLauncher.setPower(-1);
        } else {
            lancer.ballLauncher.setPower(0);
        }

        if (gamepad1.y) {
            bench.setServo0(0.3);
        }
        if (gamepad1.x) {
            bench.setServo0(0);
        }
    }
}