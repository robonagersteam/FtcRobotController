package org.firstinspires.ftc.teamcode.ColorSensor;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

public class diffPatern {

    ballLancer Lancer = new ballLancer();
    servoExample bench = new servoExample();
    private ElapsedTime shootingTimer = new ElapsedTime();

    public enum ShootingState {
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

    public ShootingState shootingState = ShootingState.IDLE;
    public double RtSpeed = 0.5;

    public void init(HardwareMap hwMap) {
        bench.init(hwMap);
        Lancer.init(hwMap);
    }

    public void startShooting() {
        if (shootingState == ShootingState.IDLE) {
            shootingState = ShootingState.STEP_2_LAUNCHER_ON;
            shootingTimer.reset();
        }
    }

    public void loop() {
        // --- Automatic Shooting Sequence ---
        if (shootingState != ShootingState.IDLE) {
            switch (shootingState) {
                case STEP_2_LAUNCHER_ON:
                    Lancer.setLauncherPower(RtSpeed * -1);
                    if (shootingTimer.seconds() >= 0.3) { // Let launcher spin up
                        shootingState = ShootingState.STEP_1_SPIN_TO_BALL; // Then start looking for the ball
                        shootingTimer.reset();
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
                        shootingState = ShootingState.STEP_3_KICK_1_START; // Go directly to kick, launcher is already on
                        shootingTimer.reset();
                    }
                    break;

                case STEP_3_KICK_1_START:
                    bench.setServo3(0.2);
                    if (shootingTimer.seconds() >= 0.5) { // Short pulse for the kick
                        shootingState = ShootingState.STEP_4_KICK_1_END;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_4_KICK_1_END:
                    bench.setServo3(0.8);
                    if (shootingTimer.seconds() >= 0.5) { // Wait before next action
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
                    bench.setServo2(0.0);
                    bench.setServo3(0.8);
                    bench.setServo4(0.8);
                    shootingState = ShootingState.IDLE; // Sequence finished
                    break;
            }
        }
    }
}
