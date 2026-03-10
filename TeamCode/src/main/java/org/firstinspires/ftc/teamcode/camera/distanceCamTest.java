package org.firstinspires.ftc.teamcode.camera;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Distance Cam Test")
public class distanceCamTest extends LinearOpMode {
    distanceCam sensor = new distanceCam();

    @Override
    public void runOpMode() {
        sensor.init(hardwareMap);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            telemetry.addData("Distance (cm)", "%.2f", sensor.getDistance());
            telemetry.update();
        }
    }
}
