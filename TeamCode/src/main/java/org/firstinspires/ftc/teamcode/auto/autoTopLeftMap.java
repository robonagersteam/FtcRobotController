package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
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
import org.firstinspires.ftc.teamcode.mechanics.ballIntake;
import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.mechanics.topSpinner;
import org.firstinspires.ftc.teamcode.movement.OmniWheelsTest;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

@Autonomous(name = "autoTopLeft")
public class autoTopLeftMap extends OpMode {
    OmniWheelsTest drive = new OmniWheelsTest();
    servoExample bench = new servoExample();
    ballLancer Lancer = new ballLancer();
    ballIntake Intake = new ballIntake();
    colorTest colorSensors = new colorTest();

    // Field declarations
    ppg1 ppg;
    pgp2 pgp;
    gpp3 gpp;
    diffPatern randomShoot;
    ballCount ballCount = new ballCount();

    distanceCam distanceCam = new distanceCam();
    topSpinner topSpinner = new topSpinner();

    private ElapsedTime runtime = new ElapsedTime();
    private ElapsedTime stateTime = new ElapsedTime();
    private ElapsedTime shootingTimer = new ElapsedTime();

    private Limelight3A limelight;
    private IMU imu;

    double RtSpeed = 0.3;
    double TopAngle = 0.8;
    double distance = 0;
    int colorPatern = 0;

    // --- AprilTag Tracking PID (Tuned for REV Core Hex Motor) ---
    private static final double KP_TRACKING = -0.040;
    private static final double KI_TRACKING = -0.001;
    private static final double KD_TRACKING = -0.0120;
    private static final double MIN_TRACKING_POWER = 0.05;
    private double lastError = 0;
    private double totalError = 0;

    private enum AutoState {
        STATE_0_INITIAL_SHOOT,
        STATE_1_FORWARD,
        STATE_2_STRAFE_RIGHT,
        STATE_3_SHOOT,
        STATE_4_STRAFE_LEFT,
        STATE_4_5_ADJUST,
        STATE_5_SHOOT_2,
        STATE_5_6_ADJUST,
        STATE_6_ROTATE_CCW,
        STATE_7_DIAGONAL_1,
        STATE_8_DIAGONAL_2,
        STATE_9_SPIN_STOP,
        STATE_9_5_ADJUST,
        STATE_10_FINAL_MOVE,
        STATE_11,
        STATE_12,
        STATE_13,
        DONE
    }

    private AutoState currentState = AutoState.STATE_0_INITIAL_SHOOT;
    private boolean shootingTriggered = false;

    @Override
    public void init() {
        drive.init(hardwareMap);
        bench.init(hardwareMap);
        Lancer.init(hardwareMap);
        Intake.init(hardwareMap);
        topSpinner.init(hardwareMap);
        distanceCam.init(hardwareMap);
        colorSensors.init(hardwareMap);
        
        // Initialize these after hardware init to avoid null components
        ppg = new ppg1(bench, colorSensors);
        pgp = new pgp2(bench, colorSensors);
        gpp = new gpp3(bench, colorSensors);
        randomShoot = new diffPatern(bench, Lancer);

        initAprilTag();

        telemetry.addData("Status", "Initialized");
        telemetry.update();
    }

    @Override
    public void start() {
        runtime.reset();
        stateTime.reset();
        shootingTimer.reset();
        currentState = AutoState.STATE_0_INITIAL_SHOOT;
        shootingTriggered = false;
        
        // Reset IMU at start of auto
        drive.resetYaw();

        bench.setServo2(0);
        bench.setServo4(0.8);
        bench.setServo3(0.8);
        ballCount.resetColor();
    }

    @Override
    public void loop() {
        // Limelight / AprilTag Tracking Logic
        double trackingPower = 0.0;
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        double robotYaw = orientation.getYaw(AngleUnit.DEGREES);
        limelight.updateRobotOrientation(robotYaw);
        
        LLResult llResult = limelight.getLatestResult();
        if (llResult != null && llResult.isValid()) {
            double tx = llResult.getTx();
            
            // Detect AprilTag for color pattern
            java.util.List<LLResultTypes.FiducialResult> fiducials = llResult.getFiducialResults();
            for (LLResultTypes.FiducialResult fr : fiducials) {
                if (fr.getFiducialId() == 23) colorPatern = 1;
                else if (fr.getFiducialId() == 22) colorPatern = 2;
                else if (fr.getFiducialId() == 21) colorPatern = 3;
            }

            if (Math.abs(tx) > 1.5) {
                double errorChange = tx - lastError;
                totalError += tx;
                totalError = Math.max(-50, Math.min(50, totalError));
                trackingPower = (tx * KP_TRACKING) + (totalError * KI_TRACKING) + (errorChange * KD_TRACKING);
                trackingPower += Math.signum(trackingPower) * MIN_TRACKING_POWER;
            } else {
                totalError = 0;
            }
            
            lastError = tx;
            distance = getDistance(llResult.getTa());

            if (distance > 22 && distance < 88) {
                RtSpeed = 0.45;
                TopAngle = 0.8;
            } else if (distance > 88 && distance < 116) {
                RtSpeed = 0.5;
                TopAngle = 0.7;
            } else if (distance > 116 && distance < 152) {
                RtSpeed = 0.55;
                TopAngle = 0.55;
            } else if (distance > 152 && distance < 193) {
                RtSpeed = 0.65;
                TopAngle = 0.4;
            }
            bench.setServo0(TopAngle);
        } else {
            lastError = 0;
            totalError = 0;
        }

        topSpinner.setPowerWithLimits(-trackingPower);

        // Update Color Sensors and sorting logic
        colorSensors.update();
        ballCount.updateCount();
        ppg.update();
        pgp.update();
        gpp.update();
        randomShoot.update();

        boolean isAutoShooting = (ppg.currentState != ppg1.State.IDLE_1) ||
                (pgp.currentState != pgp2.State.IDLE_2) ||
                (gpp.currentState != gpp3.State.IDLE_3) ||
                (randomShoot.shootingState != diffPatern.ShootingState.IDLE && randomShoot.shootingState != diffPatern.ShootingState.NOTHING);

        // --- Main Autonomous State Machine ---
        switch (currentState) {
            case STATE_0_INITIAL_SHOOT:
                drive.driveFieldRelative(0, 0, 0);
                if (!shootingTriggered) {
                    shootingTimer.reset();
                    triggerShooting();
                    shootingTriggered = true;
                } else if (!isAutoShooting && shootingTimer.seconds() > 2.0) {
                    newState(AutoState.STATE_1_FORWARD);
                }
                break;

            case STATE_1_FORWARD:
                drive.driveFieldRelative(0, -0.55, 0);
                if (stateTime.seconds() >= 1.6) {
                    newState(AutoState.STATE_2_STRAFE_RIGHT);
                }
                break;

            case STATE_2_STRAFE_RIGHT:
                drive.driveFieldRelative(0.75, 0, 0);
                if (stateTime.seconds() >= 1.4) {
                    drive.driveFieldRelative(0, 0, 0);
                    newState(AutoState.STATE_3_SHOOT);
                }
                break;

            case STATE_3_SHOOT:
                drive.driveFieldRelative(-0.75, 0, 0);
                if (stateTime.seconds() > 0.7) {
                    newState(AutoState.STATE_4_STRAFE_LEFT);
                }
                break;

            case STATE_4_STRAFE_LEFT:
                drive.driveFieldRelative(0, 0.55, 0);
                Lancer.setLauncherPower(RtSpeed * -1);
                if (stateTime.seconds() > 1.0) {
                    newState(AutoState.STATE_5_SHOOT_2);
                }
                break;

            case STATE_5_SHOOT_2:
                drive.driveFieldRelative(0, 0, 0);
                if (!shootingTriggered) {
                    shootingTimer.reset();
                    triggerShooting();
                    shootingTriggered = true;
                } else if (!isAutoShooting && shootingTimer.seconds() > 2.0) {
                    newState(AutoState.STATE_6_ROTATE_CCW);
                }
                break;


            case STATE_6_ROTATE_CCW:
                drive.driveFieldRelative(0, -0.55, 0);
                if (stateTime.seconds() > 1.8) {
                    newState(AutoState.STATE_7_DIAGONAL_1);
                }
                break;

            case STATE_7_DIAGONAL_1:
                drive.driveFieldRelative(0.75, 0, 0);
                if (stateTime.seconds() > 1.4) {
                    drive.driveFieldRelative(0, 0, 0);
                    newState(AutoState.STATE_8_DIAGONAL_2);
                }
                break;

            case STATE_8_DIAGONAL_2:
                drive.driveFieldRelative(-0.75, 0, 0);
                if (stateTime.seconds() > 0.7) {
                    newState(AutoState.STATE_9_SPIN_STOP);
                }
                break;

            case STATE_9_SPIN_STOP:
                drive.driveFieldRelative(0, 0.55, 0);
                Lancer.setLauncherPower(RtSpeed * -1);
                if (stateTime.seconds() > 2) {
                    newState(AutoState.STATE_10_FINAL_MOVE);
                }
                break;


            case STATE_10_FINAL_MOVE:
                drive.driveFieldRelative(0, 0, 0);
                if (!shootingTriggered) {
                    shootingTimer.reset();
                    triggerShooting();
                    shootingTriggered = true;
                } else if (!isAutoShooting && shootingTimer.seconds() > 2.0) {
                    newState(AutoState.STATE_11);
                }
                break;

            case STATE_11:
                drive.driveFieldRelative(0.8, 0, 0);
                if (stateTime.seconds() > 1.0) {
                    newState(AutoState.STATE_12);
                }
                break;

            case STATE_12:
                drive.driveFieldRelative(-0.8, 0, 0);
                if (stateTime.seconds() > 0.6) {
                    newState(AutoState.STATE_13);
                }
                break;

            case STATE_13:
                drive.driveFieldRelative(0, 0, 0);
                if (!shootingTriggered) {
                    shootingTimer.reset();
                    triggerShooting();
                    shootingTriggered = true;
                } else if (!isAutoShooting && shootingTimer.seconds() > 2.0) {
                    newState(AutoState.DONE);
                }
                break;

            case DONE:
                drive.driveFieldRelative(0, 0, 0);
                Lancer.setLauncherPower(0);
                Intake.ballIntake.setPower(0);
                break;
        }

        // --- Intake Logic (Works like mainTeleOp all the time) ---
        if (currentState != AutoState.DONE) {
            double intakeCamDistance = distanceCam.getDistance();
            if (intakeCamDistance < 25) {
                Intake.ballIntake.setPower(0.5);
            } else {
                Intake.ballIntake.setPower(0.2);
            }
        }

        telemetry.addData("Current State", currentState);
        telemetry.addData("Auto Shooting", isAutoShooting);
        telemetry.addData("Green Count", ballCount.getGreenCount());
        telemetry.addData("Purple Count", ballCount.getPurpleCount());

        telemetry.addData("RtSpeed", RtSpeed);
        telemetry.addData("TopAngle", TopAngle);

        telemetry.update();
    }

    private void newState(AutoState nextState) {
        currentState = nextState;
        stateTime.reset();
        shootingTriggered = false;
    }

    private void triggerShooting() {
        Lancer.setLauncherPower(RtSpeed * -1);

        if (ballCount.getTotalCount() > 1) {
            if (colorPatern == 1) ppg.currentState = ppg1.State.SCANNING_1;
            else if (colorPatern == 2) pgp.currentState = pgp2.State.SCANNING_2;
            else if (colorPatern == 3) gpp.currentState = gpp3.State.SCANNING_3;
        } else {
            randomShoot.shootingState = diffPatern.ShootingState.STEP_2_LAUNCHER_ON;
        }
    }

    public double getDistance(double ta) {
        if (ta <= 0) return 0;
        double scale = 112.0;
        double offset = 4.0;
        return (scale / Math.sqrt(ta)) + offset;
    }

    private void initAprilTag() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
        imu = hardwareMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot Revorientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP);
        imu.initialize(new IMU.Parameters(Revorientation));
    }
}
