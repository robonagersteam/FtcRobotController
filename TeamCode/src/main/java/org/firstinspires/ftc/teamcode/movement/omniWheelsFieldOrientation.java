package org.firstinspires.ftc.teamcode.movement;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.servoTests.servoExample;
@TeleOp
public class omniWheelsFieldOrientation extends OpMode {
    OmniWheelsTest drive = new OmniWheelsTest();
    servoExample bench = new servoExample();
    double forward, strafe, rotate;

    @Override
    public void init() {
        drive.init(hardwareMap);
        bench.init(hardwareMap);
    }

    @Override
    public void loop() {
        forward = gamepad1.left_stick_x;
        strafe = gamepad1.left_stick_y;
        rotate = gamepad1.right_stick_x;

        drive.driveFieldRelative(forward, strafe, rotate);

        //RotServo ball spinning
        if (gamepad1.a) {
            bench.setServoRot2(1.0);
            bench.setServoRot3(1.0);
        }
        if (gamepad1.aWasReleased()) {
            bench.setServoRot2(0);
            bench.setServoRot3(0);
        }
        if (gamepad1.b) {
            bench.setServoRot2(-1.0);
            bench.setServoRot3(-1.0);
        }
        if (gamepad1.bWasReleased()) {
            bench.setServoRot2(0);
            bench.setServoRot3(0);
        }


        //RotServo top spinner
        if (gamepad1.dpad_left) {
            bench.setServoRot1(1.0);
        }
        if (gamepad1.dpadLeftWasReleased()) {
            bench.setServoRot1(0);
        }
        if (gamepad1.dpad_right) {
            bench.setServoRot1(-1.0);
        }
        if (gamepad1.dpadRightWasReleased()){
            bench.setServoRot1(0);
        }

        //PosServo ball kicker
        if (gamepad1.y) {
            bench.setServo0(0.3);
        }
        if (gamepad1.x) {
            bench.setServo0(0);
        }

        //throw angle on the top
        if (gamepad1.dpad_up) {
            bench.setServoRot4(1);
        }
        if (gamepad1.dpadUpWasReleased()) {
            bench.setServoRot4(0);
        }
        if (gamepad1.dpad_down) {
            bench.setServoRot4(-1);
        }
        if (gamepad1.dpadDownWasReleased()) {
            bench.setServoRot4(0);
        }
    }
}

