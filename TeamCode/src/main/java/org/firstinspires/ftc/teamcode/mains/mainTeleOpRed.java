package org.firstinspires.ftc.teamcode.mains;


import static com.sun.tools.doclint.Entity.or;

import static org.firstinspires.ftc.teamcode.ColorSensor.diffPatern.ShootingState.STEP_2_LAUNCHER_ON;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.ColorSensor.ballCount;
import org.firstinspires.ftc.teamcode.ColorSensor.colorTest;
import org.firstinspires.ftc.teamcode.ColorSensor.diffPatern;
import org.firstinspires.ftc.teamcode.ColorSensor.gpp3;
import org.firstinspires.ftc.teamcode.ColorSensor.pgp2;
import org.firstinspires.ftc.teamcode.ColorSensor.ppg1;
import org.firstinspires.ftc.teamcode.camera.distanceCam;
import org.firstinspires.ftc.teamcode.mechanics.Lift;
import org.firstinspires.ftc.teamcode.mechanics.ballIntake;
import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.mechanics.topSpinner;
import org.firstinspires.ftc.teamcode.movement.OmniWheelsTest;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

@TeleOp(name = "mainTeleOpRed")
public class mainTeleOpRed extends OpMode {
    OmniWheelsTest drive = new OmniWheelsTest();
    servoExample bench = new servoExample();
    ballLancer Lancer = new ballLancer();
    ballIntake Intake = new ballIntake();
    colorTest colorSensors = new colorTest();

    diffPatern randomShoot = new diffPatern();
    gpp3 gpp = new gpp3();
    pgp2 pgp = new pgp2();
    ppg1 ppg = new ppg1();

    ballCount ballCount = new ballCount();
    distanceCam distanceCam = new distanceCam();
    topSpinner topSpinner = new topSpinner();
    Lift lift = new Lift();

    private ElapsedTime shootingTimer = new ElapsedTime();

    double forward, strafe, rotate;
    double RtSpeed;
    double TopAngle;

    double distance = 0;

    int colorPatern;

    // IMPORTANT: Set this to match your motor's ticks per revolution.
    private final double LAUNCHER_TICKS_PER_REVOLUTION = 537.7;

    private Limelight3A limelight;

    // --- AprilTag Tracking PID (Tuned for REV Core Hex Motor) ---
    private static final double KP_TRACKING = -0.060; // Slightly lower KP
    private static final double KI_TRACKING = -0.003; 
    private static final double KD_TRACKING = -0.040; // Increased KD for damping
    private static final double MIN_TRACKING_POWER = 0.07;
    private double lastError = 0;
    private double totalError = 0;
    private double trackingPower = 0;

    // State variables for single-press logic
    private boolean dpad_upPreviouslyPressed = false;
    private boolean dpad_downPreviouslyPressed = false;
    private boolean rightStickButtonPreviouslyPressed = false;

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
        STEP_10_KICK_3_END
    }
    private ShootingState shootingState = ShootingState.IDLE;


    @Override
    public void init() {
        // Init drive first to initialize drive.imu
        drive.init(hardwareMap);
        bench.init(hardwareMap);
        Lancer.init(hardwareMap);
        Intake.init(hardwareMap);
        topSpinner.init(hardwareMap);
        distanceCam.init(hardwareMap);
        lift.init(hardwareMap);
        colorSensors.init(hardwareMap);
        ppg.init(hardwareMap);
        pgp.init(hardwareMap);
        gpp.init(hardwareMap);

        ballCount.resetColor();

        TopAngle = 0.5;
        RtSpeed = 0.5;

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();

        telemetry.addData("Status", "Initialized");
        telemetry.update();
    }


    @Override
    public void loop() {
        // Field relative drive
        forward = -gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        LLResult llResult = limelight.getLatestResult();

        drive.driveFieldRelative(forward, strafe, rotate);

        if (gamepad1.options){
            drive.resetYaw();
        }


        boolean rightStickButtonCurrentlyPressed = gamepad1.right_stick_button;

        llResult = limelight.getLatestResult();
        if (llResult !=null && llResult.isValid()) {
            // Get the list of all AprilTags currently in view
            java.util.List<LLResultTypes.FiducialResult> fiducials = llResult.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducials) {
                // fr.getFiducialId() returns the actual ID (e.g., 23 or 3)
                if (fr.getFiducialId() == 23) {
                    // Your logic for when Tag 23 or 3 is detected
                    telemetry.addData("Target Found", "ID: " + fr.getFiducialId());
                    colorPatern = 1;
                } else if (fr.getFiducialId() == 22) {
                    telemetry.addData("Target Found", "ID: " + fr.getFiducialId());
                    colorPatern = 2;
                } else if (fr.getFiducialId() == 21) {
                    telemetry.addData("Target Found", "ID: " + fr.getFiducialId());
                    colorPatern = 3;
                } else {
                    telemetry.addData("Target Found", "NO PATTERN" + fr.getFiducialId());
                }

            }
        }
        // --- Automatic Shooting Sequence ---
        if (ballCount.getPurpleCount() == 2 && ballCount.getGreenCount() == 1 && shootingState == ShootingState.IDLE && rightStickButtonCurrentlyPressed && !rightStickButtonPreviouslyPressed) {
            if (colorPatern == 1) {
                ppg.currentState = ppg1.State.IDLE_1;
            } else if (colorPatern == 2) {
                pgp.currentState = pgp2.State.IDLE_2;
            } else if (colorPatern == 3) {
                gpp.currentState = gpp3.State.IDLE_3;
            }
        } else if (ballCount.getPurpleCount() != 2 && ballCount.getGreenCount() != 1 && shootingState == ShootingState.IDLE && rightStickButtonCurrentlyPressed && !rightStickButtonPreviouslyPressed
        || ballCount.getTotalCount() !=3 && shootingState == ShootingState.IDLE && rightStickButtonCurrentlyPressed && !rightStickButtonPreviouslyPressed) {
            randomShoot.shootingState = STEP_2_LAUNCHER_ON;
        }else {
                //Manual Controls
                if ((gamepad1.x || gamepad2.x)) {
                    bench.setServo2(0.8);
                } else if ((gamepad1.a || gamepad2.a)) {
                    bench.setServo3(0.2);
                } else if ((gamepad1.b || gamepad2.b)) {
                    bench.setServo4(0.2);
                }
                else {
                    bench.setServo2(0);
                    bench.setServo3(0.8);
                    bench.setServo4(0.8);
                }

                //roboLift
                if (gamepad1.touchpad) {
                    lift.liftMotor.setPower(-0.4);
                } else if (gamepad1.left_stick_button) {
                    lift.liftMotor.setPower(0.4);
                } else {
                    lift.liftMotor.setPower(0);
                }


                //ballLauncer & adjustableLauncer
                llResult = limelight.getLatestResult();
                if (llResult !=null && llResult.isValid()) {
                    Lancer.setLauncherPower(RtSpeed * -1);
                } else if (gamepad1.right_trigger > 0.5) {
                    Lancer.setLauncherPower(RtSpeed * -1);
                } else {
                    Lancer.setLauncherPower((RtSpeed / 2) * -1);
                }
        }

        //limelight logic using drive.imu
        double robotYaw = 0;
        if (drive.imu != null) {
            YawPitchRollAngles orientation = drive.imu.getRobotYawPitchRollAngles();
            robotYaw = orientation.getYaw(AngleUnit.DEGREES);
            limelight.updateRobotOrientation(robotYaw);
        }

        llResult = limelight.getLatestResult();
        if (llResult !=null && llResult.isValid()) {
            double tx = llResult.getTx();
            
            if (Math.abs(tx) > 2) {
                double errorChange = tx - lastError;
                totalError = Math.max(-50, Math.min(50, totalError + tx)); // Windup protection
                
                trackingPower = (tx * KP_TRACKING) + (totalError * KI_TRACKING) + (errorChange * KD_TRACKING);
                
                // Overcome motor static friction
                trackingPower += Math.signum(trackingPower) * MIN_TRACKING_POWER;
            } else {
                totalError = 0;
                trackingPower = 0;
            }
            
            lastError = tx;
            distance = getDistance(llResult.getTa());

            telemetry.addData("Distance (cm)", distance);
            telemetry.addData("Tx", llResult.getTx());
            telemetry.addData("Ta", llResult.getTa());
        } else {
            // Keep trackingPower if we are shooting to handle temporary tag loss
            if (shootingState == ShootingState.IDLE) {
                trackingPower = 0;
            }
            lastError = 0;
            totalError = 0;
        }



        //distance measure
        if (distance > 22 && distance < 80) {
            RtSpeed = 0.45;
            TopAngle = 0.8;
            bench.setServo0(TopAngle);
        } else if (distance > 80 && distance < 116) {
            RtSpeed = 0.5;
            TopAngle = 0.70;
            bench.setServo0(TopAngle);
        } else if (distance > 116 && distance < 152) {
            RtSpeed = 0.55;
            TopAngle = 0.55;
            bench.setServo0(TopAngle);
        } else if (distance > 152 && distance < 193) {
            RtSpeed = 0.65;
            TopAngle = 0.4;
            bench.setServo0(TopAngle);
        }


        // RotServo top spinner with manual override for AprilTag tracking
        if (gamepad1.dpad_left) {
            topSpinner.setPowerWithLimits(-1.0);
        } else if (gamepad1.dpad_right) {
            topSpinner.setPowerWithLimits(1.0);
        } else {
            topSpinner.setPowerWithLimits(-trackingPower);
        }

        //throw angle on the top adjustable
        boolean dpad_upCurrentlyPressed = gamepad1.dpad_up;
        if (dpad_upCurrentlyPressed && !dpad_upPreviouslyPressed) {
            TopAngle += 0.1;
            if (TopAngle > 1.0) TopAngle = 1.0;
            bench.setServo0(TopAngle);
        }

        //distanceCam on intake
        double intakeCamDistance = distanceCam.getDistance();
        telemetry.addData("Intake Cam distance", "%.2f cm", intakeCamDistance);

        boolean dpad_downCurrentlyPressed = gamepad1.dpad_down;
        if (dpad_downCurrentlyPressed && !dpad_downPreviouslyPressed) {
            TopAngle -= 0.1;
            if (TopAngle < 0.0) TopAngle = 0.0;
            bench.setServo0(TopAngle);
        }



        //Intake
        if (intakeCamDistance < 25) {
            Intake.ballIntake.setPower(0.5);
        } else if (gamepad1.left_trigger > 0.5) {
            Intake.ballIntake.setPower(0.5);
        } else if (gamepad1.left_bumper) {
            Intake.ballIntake.setPower(-0.5);
        } else {
            Intake.ballIntake.setPower(0.2);
        }

        // --- Update previously pressed state ---
        dpad_upPreviouslyPressed = dpad_upCurrentlyPressed;
        dpad_downPreviouslyPressed = dpad_downCurrentlyPressed;
        rightStickButtonPreviouslyPressed = rightStickButtonCurrentlyPressed;


        // --- Telemetry ---
        telemetry.addData("Status", "Running");
        telemetry.addData("Shooting State", shootingState);
        telemetry.addData("TopAngle", TopAngle);
        telemetry.addData("Launcher RtSpeed", RtSpeed);
        telemetry.addData("Robot Yaw", robotYaw);
        telemetry.addData("Turret Power", trackingPower);

        // RPM Telemetry
        double ticksPerSecond = Lancer.ballLauncher.getVelocity();
        double revolutionsPerSecond = ticksPerSecond / LAUNCHER_TICKS_PER_REVOLUTION;
        double rpm = revolutionsPerSecond * 60;
        telemetry.addData("Launcher RPM", "%.2f", rpm);

        // Color Sensor Telemetry
        telemetry.addLine("--- Color Sensors ---");
        telemetry.addData("Ball 1 Green", firstBallIsGreen);
        telemetry.addData("Ball 2 Green", secondBallIsGreen);
        telemetry.addData("Ball 3 Green", thirdBallIsGreen);

        telemetry.update();
    }

    public double getDistance(double ta) {
        if (ta <= 0) return 0;
        double scale = 112.0;
        double offset = 4.0;
        return (scale / Math.sqrt(ta)) + offset;
    }
}
