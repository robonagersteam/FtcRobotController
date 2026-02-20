package org.firstinspires.ftc.teamcode.auto;

import android.graphics.Color;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.SwitchableLight;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.mechanics.ballIntake;
import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.movement.OmniWheelsTest;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

@Autonomous(name = "mainAuto")
public class mainAuto extends OpMode {

    OmniWheelsTest drive = new OmniWheelsTest();
    ballLancer Lancer = new ballLancer();
    servoExample bench = new servoExample();
    ballIntake Intake = new ballIntake();
    double forward, strafe, rotate;
    int state;

    private ElapsedTime runtime = new ElapsedTime();
    private ElapsedTime shootingTimer = new ElapsedTime();

    private NormalizedColorSensor colorSensor;
    private final float[] hsvValues = new float[3];
    private float gain = 2;
    private String detectedColor = "None";

    private enum ShootingState {
        IDLE,
        STEP_1_SPIN_TO_BALL,
        STEP_1_CORRECTION,
        STEP_2_LAUNCHER_ON,
        STEP_3_KICK_1_START,
        STEP_4_KICK_1_END,
        STEP_5_KICK_2_START,
        STEP_6_KICK_2_END,
        STEP_7_KICK_3_START,
        STEP_8_KICK_3_END,
        FINISHED
    }
    private ShootingState shootingState = ShootingState.IDLE;

    private enum SortingState {
        CAPTURE_BALL,
        WAITING_TO_SPIN,
        WAIT_FOR_SPIN_FINISH,
        SORTING_COMPLETE
    }
    private SortingState sortingState = SortingState.CAPTURE_BALL;
    private int ballsCaptured = 0;
    private boolean firstBallIsGreen = false;
    private boolean secondBallIsGreen = false;
    private boolean thirdBallIsGreen = false;
    private ElapsedTime sortDelayTimer = new ElapsedTime();
    private boolean ballSpinnerRunning = false;

    @Override
    public void init() {
        drive.init(hardwareMap);
        bench.init(hardwareMap);
        Lancer.init(hardwareMap);
        Intake.init(hardwareMap);

        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "color_sensor");
        colorSensor.setGain(gain);
        if (colorSensor instanceof SwitchableLight) {
            ((SwitchableLight) colorSensor).enableLight(true);
        }

        state = 0;
        telemetry.addData("Status", "Ready to run");
        telemetry.update();
    }

    @Override
    public void start() {
        runtime.reset();
    }

    @Override
    public void loop() {
        updateColorSensor();
        colorSorting();

        switch (state) {
            case 0:
                forward = 0.5;
                strafe = 0;
                rotate = -0.5;
                if (runtime.seconds() >= 1.0) {
                    state = 1;
                }
                break;
            case 1:
                forward = 0;
                strafe = -0.2;
                rotate = 0;
                Intake.ballIntake.setPower(-1);
                if (runtime.seconds() >= 3.0) {
                    state = 2;
                }
                break;
            case 2:
                forward = 0;
                strafe = 0;
                rotate = 0.5;
                if (runtime.seconds() >= 3.5) {
                    state = 3;
                    shootingState = ShootingState.STEP_2_LAUNCHER_ON;
                    shootingTimer.reset();
                }
                break;
            case 3:
                forward = 0;
                strafe = 0;
                rotate = 0;
                runShootingSequence();
                if (shootingState == ShootingState.FINISHED) {
                    state = 4;
                }
                break;
            case 4:
            default:
                stopRobot();
                break;
        }

        drive.driveFieldRelative(forward, strafe, rotate);

        telemetry.addData("State", state);
        telemetry.addData("Shooting State", shootingState);
        telemetry.addData("Timer (s)", "%.1f", runtime.seconds());
        telemetry.addData("Shooting Timer (s)", "%.1f", shootingTimer.seconds());
        telemetry.addData("Detected Color", detectedColor);
        telemetry.update();
    }

    private void updateColorSensor() {
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        Color.colorToHSV(colors.toColor(), hsvValues);

        detectedColor = "None";
        float hue = hsvValues[0];
        float saturation = hsvValues[1];
        float value = hsvValues[2];

        if (saturation > 0.3 && value > 0.05) {
            if (hue < 30 || hue > 330) {
                detectedColor = "Red";
            } else if (hue > 90 && hue < 150) {
                detectedColor = "Green";
            } else if (hue > 210 && hue < 270) {
                detectedColor = "Blue";
            } else if (hue > 270 && hue < 330) {
                detectedColor = "Purple";
            }
        }
    }

    private void runShootingSequence() {
        switch (shootingState) {
            case STEP_2_LAUNCHER_ON:
                Lancer.setLauncherPower(-1.0);
                if (shootingTimer.seconds() >= 1.0) {
                    shootingState = ShootingState.STEP_1_SPIN_TO_BALL;
                    shootingTimer.reset();
                }
                break;

            case STEP_1_SPIN_TO_BALL:
                bench.setServoRot2(0.5);
                bench.setServoRot3(0.5);
                if ("Red".equalsIgnoreCase(detectedColor) && shootingTimer.seconds() >= 0.2) {
                    shootingState = ShootingState.STEP_1_CORRECTION;
                    shootingTimer.reset();
                } else if (shootingTimer.seconds() > 3.0) {
                    shootingState = ShootingState.FINISHED;
                }
                break;

            case STEP_1_CORRECTION:
                bench.setServoRot2(-0.2);
                bench.setServoRot3(-0.2);
                if (shootingTimer.seconds() >= 0.15) {
                    if ("Red".equalsIgnoreCase(detectedColor)) {
                        bench.setServoRot2(0);
                        bench.setServoRot3(0);
                        shootingState = ShootingState.STEP_3_KICK_1_START;
                        shootingTimer.reset();
                    } else {
                        shootingState = ShootingState.STEP_1_SPIN_TO_BALL;
                        shootingTimer.reset();
                    }
                }
                break;

            case STEP_3_KICK_1_START:
                bench.setServo0(0.3);
                if (shootingTimer.seconds() >= 0.4) {
                    shootingState = ShootingState.STEP_4_KICK_1_END;
                    shootingTimer.reset();
                }
                break;

            case STEP_4_KICK_1_END:
                bench.setServo0(-0.15);
                if (shootingTimer.seconds() >= 0.4) {
                    shootingState = ShootingState.STEP_1_SPIN_TO_BALL;
                    shootingTimer.reset();
                }
                break;

            default:
                shootingState = ShootingState.FINISHED;
                break;
        }
    }
    private void colorSorting() {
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
                    sortDelayTimer.reset();
                    ballSpinnerRunning = true;
                    sortingState = SortingState.WAIT_FOR_SPIN_FINISH;
                }
                break;
            case WAIT_FOR_SPIN_FINISH:
                if (sortDelayTimer.seconds() >= 0.5) { // Assume spin takes 0.5s
                    bench.setServoRot2(0);
                    bench.setServoRot3(0);
                    ballSpinnerRunning = false;
                }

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
    }

    private void stopRobot() {
        forward = 0;
        strafe = 0;
        rotate = 0;
        Lancer.setLauncherPower(0);
        bench.setServo0(-0.15);
        bench.setServoRot2(0);
        bench.setServoRot3(0);
    }
}
