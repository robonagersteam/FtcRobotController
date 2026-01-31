package org.firstinspires.ftc.teamcode.movement;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.mechanics.ballIntake;
import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

@TeleOp(name = "omniWheelsFieldOrientation")
public class omniWheelsFieldOrientation extends OpMode {
    OmniWheelsTest drive = new OmniWheelsTest();
    servoExample bench = new servoExample();
    ballLancer Lancer = new ballLancer();
    ballIntake Intake = new ballIntake();

    double forward, strafe, rotate;

    double RtSpeed;

    double TopAngle;

    // IMPORTANT: Set this to match your motor's ticks per revolution.
    // For example, a goBILDA 5203 series motor is 537.7.
    private final double LAUNCHER_TICKS_PER_REVOLUTION = 537.7;

    private ColorSensor colorSensor;

    // State variables for single-press logic
    private boolean yPreviouslyPressed = false;
    private boolean aPreviouslyPressed = false;

    private boolean dpad_upPreviouslyPressed = false;
    private boolean dpad_downPreviouslyPressed = false;

    @Override
    public void init() {
        drive.init(hardwareMap);
        bench.init(hardwareMap);
        Lancer.init(hardwareMap);
        Intake.init(hardwareMap);

        // Initialize the I2C color sensor
        colorSensor = hardwareMap.get(ColorSensor.class, "color_sensor");

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        RtSpeed = 0.5;

        bench.setServo4(0);

    }

    @Override
    public void loop() {
        forward = gamepad1.left_stick_x;
        strafe = gamepad1.left_stick_y;
        rotate = gamepad1.right_stick_x;

        drive.driveFieldRelative(forward, strafe, rotate);

        //RotServo ball spinning
        if (gamepad1.x) {
            bench.setServoRot2(1.0);
            bench.setServoRot3(1.0);
        } else if (gamepad1.b) {
            bench.setServoRot2(-1.0);
            bench.setServoRot3(-1.0);
        } else {
            bench.setServoRot2(0);
            bench.setServoRot3(0);
        }

        //RotServo top spinner
        if (gamepad1.dpad_left) {
            bench.setServoRot1(-1.0);
        } else if (gamepad1.dpad_right) {
            bench.setServoRot1(1.0);
        } else {
            bench.setServoRot1(0);
        }


        //ballkick
        if (gamepad1.right_bumper) {
            bench.setServo0(0.3);
        } else {
            bench.setServo0(0);
        }


        //throw angle on the top adjustable
        boolean dpad_upCurrentlyPressed = gamepad1.dpad_up;
        if (dpad_upCurrentlyPressed && !dpad_upPreviouslyPressed) {
            TopAngle += 0.1;
            if (TopAngle > 1.0) TopAngle = 1.0; // Clamp to max 1.0

        }
        dpad_upPreviouslyPressed = dpad_upCurrentlyPressed;


        boolean dpad_downCurrentlyPressed = gamepad1.dpad_down;
        if (dpad_downCurrentlyPressed && !dpad_downPreviouslyPressed) {
            TopAngle -= 0.1;
            if (TopAngle < 0.0) TopAngle = 0.0; // Clamp to min 0.0

        }
        dpad_downPreviouslyPressed = dpad_downCurrentlyPressed;

        if (gamepad1.dpad_up) {
            bench.setServo4(TopAngle);;
        }else if (gamepad1.dpad_down) {
            bench.setServo4(TopAngle);
        }

        telemetry.addData("TopAngle", TopAngle);


        //ballLauncer & adjustableLauncer
        if (gamepad1.right_trigger > 0.5) {
            Lancer.setLauncherPower(RtSpeed*-1);
        } else {
            Lancer.setLauncherPower(0);
        }

        // Adjust RtSpeed with single press of Y (up) and A (down)
        boolean yCurrentlyPressed = gamepad1.y;
        if (yCurrentlyPressed && !yPreviouslyPressed) {
            RtSpeed += 0.05;
            if (RtSpeed > 1.0) RtSpeed = 1.0; // Clamp to max 1.0
        }
        yPreviouslyPressed = yCurrentlyPressed;

        boolean aCurrentlyPressed = gamepad1.a;
        if (aCurrentlyPressed && !aPreviouslyPressed) {
            RtSpeed -= 0.05;
            if (RtSpeed < 0.0) RtSpeed = 0.0; // Clamp to min 0.0
        }
        aPreviouslyPressed = aCurrentlyPressed;

        //Intake
        if (gamepad1.left_trigger > 0.5) {
            Intake.ballIntake.setPower(-1);
        } else if (gamepad1.left_bumper) {
            Intake.ballIntake.setPower(1);
        } else {
            Intake.ballIntake.setPower(0);
        }

        // --- RPM Telemetry ---
        // Note: This requires your ballLancer.ballLauncher to be a DcMotorEx.
        double ticksPerSecond = ((DcMotorEx) Lancer.ballLauncher).getVelocity();
        double revolutionsPerSecond = ticksPerSecond / LAUNCHER_TICKS_PER_REVOLUTION;
        double rpm = revolutionsPerSecond * 60;
        telemetry.addData("Launcher RPM", "%.2f", rpm);
        telemetry.addData("ballLauncherPower", Lancer.ballLauncher.getPower());
        telemetry.addData("RtSpeed", RtSpeed);


        // --- Color Sensor Logic ---
        int redValue = colorSensor.red();
        int greenValue = colorSensor.green();
        int blueValue = colorSensor.blue();

        String detectedColor = "None";

        // Add a brightness threshold to avoid misdetections on dark surfaces.
        // This value may need to be adjusted based on your lighting conditions.
        if (redValue + greenValue + blueValue > 150) {
            // Check for Green: Green is the strongest component
            if (greenValue > redValue && greenValue > blueValue) {
                detectedColor = "Green";
            }
            // Check for Purple: Red and Blue are stronger than Green
            else if (redValue > greenValue && blueValue > greenValue) {
                detectedColor = "Purple";
            }
        }

        // Color Sensor Telemetry
        telemetry.addLine("--- Color Sensor ---");
        telemetry.addData("Detected Color", detectedColor);
        telemetry.addData("Red", redValue);
        telemetry.addData("Green", greenValue);
        telemetry.addData("Blue", blueValue);
        telemetry.addData("purple", (blueValue + redValue)/2);




        telemetry.update();

    }
}
