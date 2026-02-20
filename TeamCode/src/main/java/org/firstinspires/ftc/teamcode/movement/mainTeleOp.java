package org.firstinspires.ftc.teamcode.movement;

import android.graphics.Color;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.SwitchableLight;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.mechanics.ballIntake;
import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name = "mainTeleOp")
public class mainTeleOp extends OpMode {
    OmniWheelsTest drive = new OmniWheelsTest();
    servoExample bench = new servoExample();
    ballLancer Lancer = new ballLancer();
    ballIntake Intake = new ballIntake();


    private ElapsedTime runtime = new ElapsedTime();
    private ElapsedTime shootingTimer = new ElapsedTime();
    private ElapsedTime sortDelayTimer = new ElapsedTime();

    double forward, strafe, rotate;
    double RtSpeed;
    double TopAngle;
    double distance_cm = 0;

    int colorPatern;

    // IMPORTANT: Set this to match your motor's ticks per revolution.
    private final double LAUNCHER_TICKS_PER_REVOLUTION = 537.7;

    private NormalizedColorSensor colorSensor;
    private final float[] hsvValues = new float[3];
    private float gain = 2;


    private static final boolean USE_WEBCAM = true;
    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    // --- AprilTag Tracking ---
    private static final double KP_TRACKING = 0.005; // Proportional gain for tracking
    private static final int TARGET_APRILTAG_ID = -1; // -1 for any tag, or a specific ID
    private static final int CAMERA_WIDTH = 640; // Assume a 640px wide camera stream

    // State variables for single-press logic
    private boolean yPreviouslyPressed = false;
    private boolean aPreviouslyPressed = false;
    private boolean dpad_upPreviouslyPressed = false;
    private boolean dpad_downPreviouslyPressed = false;
    private boolean xPreviouslyPressed = false;
    private boolean bPreviouslyPressed = false;
    private boolean rightStickButtonPreviouslyPressed = false;

    private boolean ballSpinnerRunning = false;


    // --- Color Sorting State ---
    private enum SortingState {
        CAPTURE_BALL,
        WAITING_TO_SPIN,
        WAIT_FOR_SPIN_FINISH,
        SORTING_COMPLETE
    }
    private SortingState sortingState = SortingState.CAPTURE_BALL;
    private int ballsCaptured = 0;
    private boolean firstBallIsGreen;
    private boolean secondBallIsGreen;
    private boolean thirdBallIsGreen;

    // --- Automatic Shooting State ---
    private enum ShootingState {
        IDLE,
        STEP_1_SPIN_TO_BALL,
        STEP_1_CORRECTION,
        STEP_2_LAUNCHER_ON,
        STEP_3_KICK_1_START,
        STEP_4_KICK_1_END,
        STEP_5_SPIN_TO_BALL_2,
        STEP_5_CORRECTION,
        STEP_6_KICK_2_START,
        STEP_7_KICK_2_END,
        STEP_8_SPIN_TO_BALL_3,
        STEP_8_CORRECTION,
        STEP_9_KICK_3_START,
        STEP_10_KICK_3_END
    }
    private ShootingState shootingState = ShootingState.IDLE;


    @Override
    public void init() {
        drive.init(hardwareMap);
        bench.init(hardwareMap);
        Lancer.init(hardwareMap);
        Intake.init(hardwareMap);

        // Initialize the color sensor
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "color_sensor");
        colorSensor.setGain(gain);

        if (colorSensor instanceof SwitchableLight) {
            ((SwitchableLight) colorSensor).enableLight(true);
        }

        initAprilTag();

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        RtSpeed = 0.5;
        resetColorSorting();
        bench.setServo0(-0.15);
    }

    private void resetColorSorting() {
        ballsCaptured = 0;
        firstBallIsGreen = false;
        secondBallIsGreen = false;
        thirdBallIsGreen = false;
        sortingState = SortingState.CAPTURE_BALL;
    }


    @Override
    public void loop() {
        forward = gamepad1.left_stick_x;
        strafe = gamepad1.left_stick_y;
        rotate = gamepad1.right_stick_x;

        drive.driveFieldRelative(forward, strafe, rotate);

        boolean xCurrentlyPressed = gamepad1.x;
        boolean bCurrentlyPressed = gamepad1.b;
        boolean rightStickButtonCurrentlyPressed = gamepad1.right_stick_button;

        double trackingPower = processAprilTags();

        // --- Color Sensor Logic ---
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        Color.colorToHSV(colors.toColor(), hsvValues);

        String detectedColor = "None";
        float hue = hsvValues[0];
        float saturation = hsvValues[1];
        float value = hsvValues[2];

        if (saturation > 0.2 && value > 0.05) { // Lowered saturation threshold for red
            if (hue < 45 || hue > 315) { // Widened hue range for red
                detectedColor = "Red";
            } else if (hue > 90 && hue < 150) {
                detectedColor = "Green";
            } else if (hue > 210 && hue < 270) {
                detectedColor = "Blue";
            } else if (hue > 270 && hue < 330) {
                detectedColor = "Purple";
            }
        }


        // --- Automatic Shooting Sequence ---
        if (shootingState != ShootingState.IDLE) {
            switch (shootingState) {
                case STEP_2_LAUNCHER_ON:
                    Lancer.setLauncherPower(RtSpeed * -1);
                    if (shootingTimer.seconds() >= 1) { // Let launcher spin up
                        shootingState = ShootingState.STEP_1_SPIN_TO_BALL; // Then start looking for the ball
                        shootingTimer.reset();
                    }
                    break;

                case STEP_1_SPIN_TO_BALL:
                    bench.setServoRot2(0.35);
                    bench.setServoRot3(0.35);
                    if ("red".equalsIgnoreCase(detectedColor) && shootingTimer.seconds() >= 0.2) {
                        shootingState = ShootingState.STEP_1_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_1_CORRECTION:
                    bench.setServoRot2(-0.2);
                    bench.setServoRot3(-0.2);
                    if (shootingTimer.seconds() >= 0.15 && "red".equalsIgnoreCase(detectedColor)) {
                        bench.setServoRot2(0);
                        bench.setServoRot3(0);
                        shootingState = ShootingState.STEP_3_KICK_1_START; // Go directly to kick, launcher is already on
                        shootingTimer.reset();
                    }
                    break;

                case STEP_3_KICK_1_START:
                    bench.setServo0(0.3);
                    if (shootingTimer.seconds() >= 0.4) { // Short pulse for the kick
                        shootingState = ShootingState.STEP_4_KICK_1_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_4_KICK_1_END:
                    bench.setServo0(-0.15);
                    if (shootingTimer.seconds() >= 0.3) { // Wait before next action
                        shootingState = ShootingState.STEP_5_SPIN_TO_BALL_2;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_SPIN_TO_BALL_2:
                    bench.setServoRot2(0.35);
                    bench.setServoRot3(0.35);
                    if ("red".equalsIgnoreCase(detectedColor) && shootingTimer.seconds() >= 0.2) {
                        shootingState = ShootingState.STEP_5_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_CORRECTION:
                    bench.setServoRot2(-0.2);
                    bench.setServoRot3(-0.2);
                    if (shootingTimer.seconds() >= 0.15 && "red".equalsIgnoreCase(detectedColor)) {
                        bench.setServoRot2(0);
                        bench.setServoRot3(0);
                        shootingState = ShootingState.STEP_6_KICK_2_START;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_6_KICK_2_START:
                    bench.setServo0(0.3);
                    if (shootingTimer.seconds() >= 0.4) { // Short pulse for the kick
                        shootingState = ShootingState.STEP_7_KICK_2_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_7_KICK_2_END:
                    bench.setServo0(-0.15);
                    if (shootingTimer.seconds() >= 0.3) { // Wait before next action
                        shootingState = ShootingState.STEP_8_SPIN_TO_BALL_3;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_8_SPIN_TO_BALL_3:
                    bench.setServoRot2(0.35);
                    bench.setServoRot3(0.35);
                    if ("red".equalsIgnoreCase(detectedColor) && shootingTimer.seconds() >= 0.2) {
                        shootingState = ShootingState.STEP_8_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_8_CORRECTION:
                    bench.setServoRot2(-0.2);
                    bench.setServoRot3(-0.2);
                    if (shootingTimer.seconds() >= 0.15 && "red".equalsIgnoreCase(detectedColor)) {
                        bench.setServoRot2(0);
                        bench.setServoRot3(0);
                        shootingState = ShootingState.STEP_9_KICK_3_START;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_9_KICK_3_START:
                    bench.setServo0(0.3);
                    if (shootingTimer.seconds() >= 0.4) { // Short pulse for the kick
                        shootingState = ShootingState.STEP_10_KICK_3_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_10_KICK_3_END:
                    bench.setServo0(-0.15);
                    Lancer.setLauncherPower(0);
                    bench.setServoRot2(0);
                    bench.setServoRot3(0);
                    shootingState = ShootingState.IDLE; // Sequence finished
                    break;
            }
        } else {
            //Manual Controls
            if (rightStickButtonCurrentlyPressed && !rightStickButtonPreviouslyPressed) {
                shootingState = ShootingState.STEP_2_LAUNCHER_ON; // Start sequence by turning on launcher
                shootingTimer.reset();
            } else {
                //RotServo ball spinning and Sorting State Transitions
                if (ballSpinnerRunning && runtime.seconds() >= 0.495) {
                    bench.setServoRot2(0);
                    bench.setServoRot3(0);
                    ballSpinnerRunning = false;
                }

                if ((gamepad1.x || gamepad2.x)) {
                    bench.setServoRot2(0.5);
                    bench.setServoRot3(0.5);
                } else if ((gamepad1.b || gamepad2.b)) {
                    bench.setServoRot2(-0.5);
                    bench.setServoRot3(-0.5);
                } else if (!ballSpinnerRunning) {
                    bench.setServoRot2(0);
                    bench.setServoRot3(0);
                }

                //ballkick
                if (gamepad1.right_bumper || gamepad2.right_bumper) {
                    bench.setServo0(0.3);
                } else {
                    bench.setServo0(-0.15);
                }

                //ballLauncer & adjustableLauncer
                if (gamepad1.right_trigger > 0.5) {
                    Lancer.setLauncherPower(RtSpeed * -1);
                } else {
                    Lancer.setLauncherPower(0);
                }
            }
        }

        //distance measure
        if (distance_cm > 22 && distance_cm < 88) {
            RtSpeed = 0.5;
            TopAngle = 0.8;
            bench.setServo4(TopAngle);
        } else if (distance_cm > 88 && distance_cm < 116) {
            RtSpeed = 0.525;
            TopAngle = 0.65;
            bench.setServo4(TopAngle);
        } else if (distance_cm > 116 && distance_cm < 152) {
            RtSpeed = 0.55;
            TopAngle = 0.5;
            bench.setServo4(TopAngle);
        } else if (distance_cm > 152 && distance_cm < 193) {
            RtSpeed = 0.6;
            TopAngle = 0.5;
            bench.setServo4(TopAngle);
        }


        // Reset the sorting process if 'start' is pressed
        if (gamepad1.start) {
            resetColorSorting();
        }

        // Color sorting state machine
        switch (sortingState) {
            case CAPTURE_BALL:
                if (!"None".equals(detectedColor) && !"Red".equalsIgnoreCase(detectedColor)) {
                    ballsCaptured++;
                    boolean isGreen = "Green".equals(detectedColor);
                    if (ballsCaptured == 1) {
                        firstBallIsGreen = isGreen;
                    } else if (ballsCaptured == 2) {
                        secondBallIsGreen = isGreen;
                    } else if (ballsCaptured == 3) {
                        thirdBallIsGreen = isGreen;
                    }
                    sortingState = SortingState.WAITING_TO_SPIN;
                    sortDelayTimer.reset();
                }
                break;
            case WAITING_TO_SPIN:
                if (sortDelayTimer.seconds() >= 0.2) {
                    bench.setServoRot2(0.5);
                    bench.setServoRot3(0.5);
                    runtime.reset();
                    ballSpinnerRunning = true;
                    sortingState = SortingState.WAIT_FOR_SPIN_FINISH;
                }
                break;
            case WAIT_FOR_SPIN_FINISH:
                if (!ballSpinnerRunning) {
                    if (ballsCaptured >= 3) {
                        sortingState = SortingState.SORTING_COMPLETE;
                    } else {
                        sortingState = SortingState.CAPTURE_BALL;
                    }
                }
                break;
            case SORTING_COMPLETE:
                // Do nothing, wait for reset
                break;
        }

        if (firstBallIsGreen && secondBallIsGreen) {
            colorPatern = 1;
        } else if (firstBallIsGreen && thirdBallIsGreen) {
            colorPatern = 2;
        } else if (secondBallIsGreen && thirdBallIsGreen) {
            colorPatern = 4;
        } else if (firstBallIsGreen) {
            colorPatern = 3;
        } else if (secondBallIsGreen) {
            colorPatern = 5;
        } else if (thirdBallIsGreen) {
            colorPatern = 6;
        } else {
            colorPatern = 7;
        }

        telemetry.addData("ColorPatern", colorPatern);

        // RotServo top spinner with manual override for AprilTag tracking
        if (gamepad1.dpad_left) {
            bench.setServoRot1(1.0);
        } else if (gamepad1.dpad_right) {
            bench.setServoRot1(-1.0);
        } else {
            bench.setServoRot1(trackingPower);
        }

        //throw angle on the top adjustable
        boolean dpad_upCurrentlyPressed = gamepad1.dpad_up;
        if (dpad_upCurrentlyPressed && !dpad_upPreviouslyPressed) {
            TopAngle += 0.1;
            if (TopAngle > 1.0) TopAngle = 1.0;
        }

        boolean dpad_downCurrentlyPressed = gamepad1.dpad_down;
        if (dpad_downCurrentlyPressed && !dpad_downPreviouslyPressed) {
            TopAngle -= 0.1;
            if (TopAngle < 0.0) TopAngle = 0.0;
        }

        if (gamepad1.dpad_up || gamepad1.dpad_down) {
            bench.setServo4(TopAngle);
        }

        // Adjust RtSpeed
        boolean yCurrentlyPressed = gamepad1.y;
        if (yCurrentlyPressed && !yPreviouslyPressed) {
            RtSpeed += 0.05;
            if (RtSpeed > 1.0) RtSpeed = 1.0;
        }

        boolean aCurrentlyPressed = gamepad1.a;
        if (aCurrentlyPressed && !aPreviouslyPressed) {
            RtSpeed -= 0.05;
            if (RtSpeed < 0.0) RtSpeed = 0.0;
        }


        //Intake
        if (gamepad1.left_trigger > 0.5) {
            Intake.ballIntake.setPower(-1);
        } else if (gamepad1.left_bumper) {
            Intake.ballIntake.setPower(1);
        } else {
            Intake.ballIntake.setPower(0);
        }


        // --- Update previously pressed state for all buttons ---
        xPreviouslyPressed = xCurrentlyPressed;
        bPreviouslyPressed = bCurrentlyPressed;
        yPreviouslyPressed = yCurrentlyPressed;
        aPreviouslyPressed = aPreviouslyPressed;
        dpad_upPreviouslyPressed = dpad_upCurrentlyPressed;
        dpad_downPreviouslyPressed = dpad_downCurrentlyPressed;
        rightStickButtonPreviouslyPressed = rightStickButtonCurrentlyPressed;


        // --- Telemetry ---
        telemetry.addData("Status", "Running");
        telemetry.addData("Shooting State", shootingState);
        telemetry.addData("TopAngle", TopAngle);
        telemetry.addData("Launcher RtSpeed", RtSpeed);

        // RPM Telemetry
        double ticksPerSecond = ((DcMotorEx) Lancer.ballLauncher).getVelocity();
        double revolutionsPerSecond = ticksPerSecond / LAUNCHER_TICKS_PER_REVOLUTION;
        double rpm = revolutionsPerSecond * 60;
        telemetry.addData("Launcher RPM", "%.2f", rpm);

        // Color Sensor Telemetry
        telemetry.addLine("--- Color Sensor ---");
        telemetry.addData("Detected Color", detectedColor);
        telemetry.addLine()
                .addData("Red", "%.3f", colors.red)
                .addData("Green", "%.3f", colors.green)
                .addData("Blue", "%.3f", colors.blue);
        telemetry.addLine()
                .addData("Hue", "%.3f", hsvValues[0])
                .addData("Saturation", "%.3f", hsvValues[1])
                .addData("Value", "%.3f", hsvValues[2]);
        telemetry.addData("Alpha", "%.3f", colors.alpha);
        if (colorSensor instanceof DistanceSensor) {
            telemetry.addData("Distance (cm)", "%.3f", ((DistanceSensor) colorSensor).getDistance(DistanceUnit.CM));
        }


        // Color Sorting Telemetry
        telemetry.addLine("--- Color Sorting ---");
        telemetry.addData("Sorting State", sortingState);
        telemetry.addData("Balls Captured", ballsCaptured);
        telemetry.addData("1st Ball is Green", firstBallIsGreen);
        telemetry.addData("2nd Ball is Green", secondBallIsGreen);
        telemetry.addData("3rd Ball is Green", thirdBallIsGreen);

        telemetry.update();
    }

    private void initAprilTag() {

        // Create the AprilTag processor the easy way.
        aprilTag = AprilTagProcessor.easyCreateWithDefaults();

        // Create the vision portal the easy way.
        if (USE_WEBCAM) {
            visionPortal = VisionPortal.easyCreateWithDefaults(
                    hardwareMap.get(WebcamName.class, "Webcam 1"), aprilTag);
        } else {
            visionPortal = VisionPortal.easyCreateWithDefaults(
                    BuiltinCameraDirection.BACK, aprilTag);
        }

    }   // end method initAprilTag()

    /**
     * Add telemetry about AprilTag detections.
     * Displays X, Y, Z coordinates and distance from the AprilTag in centimeters.
     */
    private double processAprilTags() {
        List<AprilTagDetection> currentDetections = aprilTag.getDetections();
        telemetry.addData("# AprilTags Detected", currentDetections.size());

        double servoPower = 0;
        boolean targetFound = false;

        if (currentDetections.isEmpty()) {
            distance_cm = 0;
        } else {
            for (AprilTagDetection detection : currentDetections) {
                if (detection.metadata != null) {
                    if (TARGET_APRILTAG_ID == -1 || detection.id == TARGET_APRILTAG_ID) {
                        if (!targetFound) { // Track the first valid target
                            targetFound = true;
                            // Calculate the error from the center of the camera view
                            double error = detection.center.x - (CAMERA_WIDTH / 2.0);
                            // Apply proportional control
                            servoPower = -error * KP_TRACKING;
                            // Clamp the servo power
                            servoPower = Math.max(-1.0, Math.min(1.0, servoPower));
                        }
                    }

                    telemetry.addLine(String.format("\n==== (ID %d) %s", detection.id, detection.metadata.name));

                    double x_inches = detection.ftcPose.x;
                    double y_inches = detection.ftcPose.y;
                    double z_inches = detection.ftcPose.z;

                    double x_cm = x_inches * 2.54;
                    double y_cm = y_inches * 2.54;
                    double z_cm = z_inches * 2.54;

                    double distance_inches = Math.sqrt(x_inches * x_inches + y_inches * y_inches + z_inches * z_inches);
                    distance_cm = distance_inches * 2.54;

                    telemetry.addLine(String.format("X: %6.1f cm (Right)", x_cm));
                    telemetry.addLine(String.format("Y: %6.1f cm (Forward)", y_cm));
                    telemetry.addLine(String.format("Z: %6.1f cm (Up)", z_cm));
                    telemetry.addLine(String.format("Distance: %6.1f cm", distance_cm));
                    telemetry.addLine(String.format("Range (Y): %6.1f cm", detection.ftcPose.range * 2.54));
                    telemetry.addLine(String.format("Pitch: %6.1f deg", detection.ftcPose.pitch));
                    telemetry.addLine(String.format("Roll: %6.1f deg", detection.ftcPose.roll));
                    telemetry.addLine(String.format("Yaw: %6.1f deg", detection.ftcPose.yaw));

                } else {
                    telemetry.addLine(String.format("\n==== (ID %d) Unknown", detection.id));
                    telemetry.addLine(String.format("Center %6.0f %6.0f   (pixels)", detection.center.x, detection.center.y));
                }
            }
        }

        if (!targetFound) {
            servoPower = 0; // Stop servo if no target is found
        }
        telemetry.addData("Servo Power", servoPower);

        if (currentDetections.isEmpty()) {
            telemetry.addLine("\nNo AprilTags detected. Make sure:");
            telemetry.addLine("1. Webcam is connected and configured as 'Webcam 1'");
            telemetry.addLine("2. AprilTag is visible in camera view");
            telemetry.addLine("3. Lighting is adequate");
        } else {
            telemetry.addLine("\nkey:");
            telemetry.addLine("X = Right (+) / Left (-) distance (cm)");
            telemetry.addLine("Y = Forward (+) / Backward (-) distance (cm)");
            telemetry.addLine("Z = Up (+) / Down (-) distance (cm)");
            telemetry.addLine("Distance = 3D distance from camera to tag (cm)");
        }
        return servoPower;
    }   // end method telemetryAprilTag()
}
