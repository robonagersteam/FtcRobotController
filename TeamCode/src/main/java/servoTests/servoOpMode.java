package servoTests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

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
        bench.setServoRot0(1.0);
        bench.setServoRot1(1.0);
    }
        else {
            bench.setServoRot0(0);
            bench.setServoRot1(0);
        }
        if (gamepad1.b) {
            bench.setServoRot0(-1.0);
            bench.setServoRot1(-1.0);
        }
        else  {
            bench.setServoRot0(0);
            bench.setServoRot1(0);
        }
        }
}
