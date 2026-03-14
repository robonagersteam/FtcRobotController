package org.firstinspires.ftc.teamcode.ColorSensor;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

public class diffPatern {

    ballLancer Lancer;
    servoExample bench;
    private ElapsedTime shootingTimer = new ElapsedTime();


    public diffPatern(servoExample sharedBench, ballLancer sharedLancer) {
        this.bench = sharedBench;
        this.Lancer = sharedLancer;
    }


    public enum ShootingState {
        NOTHING,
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

    public ShootingState shootingState = ShootingState.NOTHING;
    public double RtSpeed = 0.5;


    public void update() {
        if (shootingState == ShootingState.IDLE) {
            shootingState = ShootingState.STEP_2_LAUNCHER_ON;
            shootingTimer.reset();
        }

        // --- Automatic Shooting Sequence ---
        if (shootingState != ShootingState.IDLE && shootingState != ShootingState.NOTHING) {
            switch (shootingState) {
                case STEP_2_LAUNCHER_ON:
                    Lancer.setLauncherPower(RtSpeed * -1);
                    if (shootingTimer.seconds() >= 2.5) { // Let launcher spin up
                        shootingState = ShootingState.STEP_1_SPIN_TO_BALL; // Then start looking for the ball
                        shootingTimer.reset();
                    }
                    break;

                case STEP_1_SPIN_TO_BALL:
                    // JITTER WHILE GOING TO POSITION (Centered around 0.8)
                    if ((shootingTimer.milliseconds() % 300) < 100) {
                        bench.setServo2(0.85);
                    } else {
                        bench.setServo2(0.75);
                    }
                    if (shootingTimer.seconds() >= 1) {
                        shootingState = ShootingState.STEP_1_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_1_CORRECTION:
                    bench.setServo2(0);
                    if (shootingTimer.seconds() >= 0.4) {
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
                    if (shootingTimer.seconds() >= 0.4 ) {
                        shootingState = ShootingState.STEP_5_SPIN_TO_BALL_2;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_SPIN_TO_BALL_2:
                    bench.setServo4(0.2);
                    if (shootingTimer.seconds() >= 0.5) {
                        shootingState = ShootingState.STEP_5_CORRECTION;
                        shootingTimer.reset();
                    }
                    break;

                case STEP_5_CORRECTION:
                    bench.setServo4(0.8);
                    if (shootingTimer.seconds() >= 0.4) {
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
                    shootingState = ShootingState.NOTHING; // Sequence finished
                    break;
            }
        }
    }
}
