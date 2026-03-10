package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.ColorSensor.colorTest;
import org.firstinspires.ftc.teamcode.camera.distanceCam;
import org.firstinspires.ftc.teamcode.mechanics.ballIntake;
import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.mechanics.topSpinner;
import org.firstinspires.ftc.teamcode.movement.OmniWheelsTest;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

@Autonomous(name = "mainAuto")
public class autoTopLeftMap extends OpMode {
    OmniWheelsTest drive = new OmniWheelsTest();
    servoExample bench = new servoExample();
    ballLancer Lancer = new ballLancer();
    ballIntake Intake = new ballIntake();
    colorTest colorSensors = new colorTest();

    distanceCam distanceCam = new distanceCam();
    topSpinner topSpinner = new topSpinner();

    private ElapsedTime runtime = new ElapsedTime();
    private ElapsedTime stateTime = new ElapsedTime();
    private ElapsedTime shootingTimer = new ElapsedTime();

    private Limelight3A limelight;
    private IMU imu;

    double RtSpeed = 0.3;
    double TopAngle = 0.5;
    double distance = 0;

    // --- AprilTag Tracking PID (Tuned for REV Core Hex Motor) ---
    private static final double KP_TRACKING = -0.060;
    private static final double KI_TRACKING = -0.003;
    private static final double KD_TRACKING = -0.040;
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

    private enum InitialShootingState {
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

    private AutoState currentState = AutoState.STATE_0_INITIAL_SHOOT;
    private ShootingState shootingState = ShootingState.IDLE;
    private InitialShootingState initialShootingState = InitialShootingState.IDLE;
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
        shootingState = ShootingState.IDLE;
        initialShootingState = InitialShootingState.IDLE;
        shootingTriggered = false;
        
        // Reset IMU at start of auto
        drive.resetYaw();
        imu.resetYaw();

        bench.setServo2(0);
        bench.setServo4(0.8);
        bench.setServo3(0.8);
    }

    @Override
    public void loop() {
        // Limelight / AprilTag Tracking Logic (Full PID for Core Hex Motor)
        double trackingPower = 0.0;
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        double robotYaw = orientation.getYaw(AngleUnit.DEGREES);
        limelight.updateRobotOrientation(robotYaw);
        
        LLResult llResult = limelight.getLatestResult();
        if (llResult != null && llResult.isValid()) {
            double tx = llResult.getTx();
            
            if (Math.abs(tx) > 0.5) { // 0.5 degree deadband
                double errorChange = tx - lastError;
                totalError += tx;
                totalError = Math.max(-50, Math.min(50, totalError)); // Windup protection
                
                trackingPower = (tx * KP_TRACKING) + (totalError * KI_TRACKING) + (errorChange * KD_TRACKING);
                
                // Overcome motor static friction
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
                RtSpeed = 0.475;
                TopAngle = 0.65;
            } else if (distance > 116 && distance < 152) {
                RtSpeed = 0.525;
                TopAngle = 0.5;
            } else if (distance > 152 && distance < 193) {
                RtSpeed = 0.55;
                TopAngle = 0.5;
            }
            bench.setServo0(TopAngle);
        } else {
            lastError = 0;
            totalError = 0;
        }

        // Apply tracking with the 180-degree limits defined in topSpinner
        topSpinner.setPowerWithLimits(-trackingPower);

        // --- Main Autonomous State Machine ---
        switch (currentState) {
            case STATE_0_INITIAL_SHOOT:
                drive.driveFieldRelative(0, 0, 0);
                if (!shootingTriggered) {
                    shootingTimer.reset();
                    initialShootingState = InitialShootingState.STEP_2_LAUNCHER_ON;
                    shootingTriggered = true;
                } else if (initialShootingState == InitialShootingState.IDLE) {
                    newState(AutoState.STATE_1_FORWARD);
                }
                break;

            case STATE_1_FORWARD:
                drive.driveFieldRelative(0, -0.55, 0);
                if (stateTime.seconds() >= 2) {
                    newState(AutoState.STATE_2_STRAFE_RIGHT);
                }
                break;

            case STATE_2_STRAFE_RIGHT:
                drive.driveFieldRelative(0.5, 0, 0);
                if (stateTime.seconds() >= 1.5) {
                    newState(AutoState.STATE_3_SHOOT);
                }
                break;

            case STATE_3_SHOOT:
                drive.driveFieldRelative(-0.5, 0, 0);
                if (stateTime.seconds() > 1.2) {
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
                    shootingState = ShootingState.STEP_2_LAUNCHER_ON;
                    shootingTriggered = true;
                } else if (shootingState == ShootingState.IDLE) {
                    newState(AutoState.STATE_6_ROTATE_CCW);
                }
                break;


            case STATE_6_ROTATE_CCW:
                drive.driveFieldRelative(0, -0.55, 0);
                if (stateTime.seconds() > 2.) {
                    newState(AutoState.STATE_7_DIAGONAL_1);
                }
                break;

            case STATE_7_DIAGONAL_1:
                drive.driveFieldRelative(0.5, 0, 0);
                if (stateTime.seconds() > 1.5) {
                    newState(AutoState.STATE_8_DIAGONAL_2);
                }
                break;

            case STATE_8_DIAGONAL_2:
                drive.driveFieldRelative(-0.5, 0, 0);
                if (stateTime.seconds() > 1) {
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
                    shootingState = ShootingState.STEP_2_LAUNCHER_ON;
                    shootingTriggered = true;
                } else if (shootingState == ShootingState.IDLE) {
                    newState(AutoState.STATE_11);
                }
                break;

            case STATE_11:
                drive.driveFieldRelative(0.5, 0, 0);
                if (stateTime.seconds() > 1.0) {
                    newState(AutoState.STATE_12);
                }
                break;

            case STATE_12:
                drive.driveFieldRelative(-0.5, 0, 0);
                if (stateTime.seconds() > 1.0) {
                    newState(AutoState.STATE_13);
                }
                break;

            case STATE_13:
                drive.driveFieldRelative(0, 0, 0);
                if (!shootingTriggered) {
                    shootingTimer.reset();
                    shootingState = ShootingState.STEP_2_LAUNCHER_ON;
                    shootingTriggered = true;
                } else if (shootingState == ShootingState.IDLE) {
                    newState(AutoState.DONE);
                }
                break;

            case DONE:
                drive.driveFieldRelative(0, 0, 0);
                Lancer.setLauncherPower(0);
                Intake.ballIntake.setPower(0);
                break;
        }

        // --- Initial Automatic Shooting Sequence ---
        if (initialShootingState != InitialShootingState.IDLE) {
            switch (initialShootingState) {
                case STEP_2_LAUNCHER_ON:
                    Lancer.setLauncherPower(RtSpeed * -1);
                    if (shootingTimer.seconds() >= 0.8) {
                        shootingTimer.reset();
                        initialShootingState = InitialShootingState.STEP_1_SPIN_TO_BALL;
                    }
                    break;

                case STEP_1_SPIN_TO_BALL:
                    bench.setServo2(0.8);
                    if (shootingTimer.seconds() >= 0.5 && bench.getServo2() >= 0.7) {
                        initialShootingState = InitialShootingState.STEP_1_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_1_CORRECTION:
                    bench.setServo2(0);
                    if (shootingTimer.seconds() >= 0.5) {
                        initialShootingState = InitialShootingState.STEP_3_KICK_1_START;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_3_KICK_1_START:
                    bench.setServo3(0.2);
                    if (shootingTimer.seconds() >= 0.5) {
                        initialShootingState = InitialShootingState.STEP_4_KICK_1_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_4_KICK_1_END:
                    bench.setServo3(0.8);
                    if (shootingTimer.seconds() >= 0.5) {
                        initialShootingState = InitialShootingState.STEP_5_SPIN_TO_BALL_2;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_SPIN_TO_BALL_2:
                    bench.setServo4(0.3);
                    if (shootingTimer.seconds() >= 0.5) {
                        initialShootingState = InitialShootingState.STEP_5_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_CORRECTION:
                    bench.setServo4(0.8);
                    if (shootingTimer.seconds() >= 0.5) {
                        initialShootingState = InitialShootingState.STEP_10_KICK_3_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_10_KICK_3_END:
                    bench.setServo0(-0.15);
                    Lancer.setLauncherPower(0);
                    bench.setServo2(0);
                    bench.setServo3(0.8);
                    bench.setServo4(0.8);
                    initialShootingState = InitialShootingState.IDLE;
                    break;
            }
        }

        // --- Automatic Shooting Sequence ---
        if (shootingState != ShootingState.IDLE) {
            switch (shootingState) {
                case STEP_2_LAUNCHER_ON:
                    Lancer.setLauncherPower(RtSpeed * -1);
                    if (shootingTimer.seconds() >= 0.3) {
                        shootingTimer.reset();
                        shootingState = ShootingState.STEP_1_SPIN_TO_BALL;
                    }
                    break;

                case STEP_1_SPIN_TO_BALL:
                    bench.setServo2(0.8);
                    if (shootingTimer.seconds() >= 0.5 && bench.getServo2() >= 0.7) {
                        shootingState = ShootingState.STEP_1_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_1_CORRECTION:
                    bench.setServo2(0);
                    if (shootingTimer.seconds() >= 0.5) {
                        shootingState = ShootingState.STEP_3_KICK_1_START;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_3_KICK_1_START:
                    bench.setServo3(0.2);
                    if (shootingTimer.seconds() >= 0.5) {
                        shootingState = ShootingState.STEP_4_KICK_1_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_4_KICK_1_END:
                    bench.setServo3(0.8);
                    if (shootingTimer.seconds() >= 0.5) {
                        shootingState = ShootingState.STEP_5_SPIN_TO_BALL_2;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_SPIN_TO_BALL_2:
                    bench.setServo4(0.3);
                    if (shootingTimer.seconds() >= 0.5) {
                        shootingState = ShootingState.STEP_5_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_CORRECTION:
                    bench.setServo4(0.8);
                    if (shootingTimer.seconds() >= 0.5) {
                        shootingState = ShootingState.STEP_10_KICK_3_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_10_KICK_3_END:
                    bench.setServo0(-0.15);
                    Lancer.setLauncherPower(0);
                    bench.setServo2(0);
                    bench.setServo3(0.8);
                    bench.setServo4(0.8);
                    shootingState = ShootingState.IDLE;
                    break;
            }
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
        telemetry.addData("Shooting State", shootingState);
        telemetry.addData("Initial Shooting State", initialShootingState);
        telemetry.addData("Distance", "%.2f cm", distance);
        telemetry.addData("Robot Yaw", "%.2f", robotYaw);
        telemetry.addData("Tracking Power", "%.3f", trackingPower);
        telemetry.addData("State Time", "%.2f", stateTime.seconds());
        telemetry.addData("Total Runtime", "%.2f", runtime.seconds());
        telemetry.update();
    }

    private void newState(AutoState nextState) {
        currentState = nextState;
        stateTime.reset();
        shootingTriggered = false; // Allow shooting in the next state if needed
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
