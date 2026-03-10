package org.firstinspires.ftc.teamcode.mains;

public class shootingAuto {

    /*
        if (shootingState != mainTeleOp.ShootingState.IDLE) {
        switch (shootingState) {
            case STEP_2_LAUNCHER_ON:
                Lancer.setLauncherPower(RtSpeed * -1);
                if (shootingTimer.seconds() >= 1) { // Let launcher spin up
                    shootingState = mainTeleOp.ShootingState.STEP_1_SPIN_TO_BALL; // Then start looking for the ball
                    shootingTimer.reset();
                }
                break;

            case STEP_1_SPIN_TO_BALL:
                bench.setServoRot2(0.35);
                bench.setServoRot3(0.35);
                if ("red".equalsIgnoreCase(detectedColor) && shootingTimer.seconds() >= 0.2) {
                    shootingState = mainTeleOp.ShootingState.STEP_1_CORRECTION;
                    shootingTimer.reset();
                }
                break;

            case STEP_1_CORRECTION:
                bench.setServoRot2(-0.2);
                bench.setServoRot3(-0.2);
                if (shootingTimer.seconds() >= 0.15 && "red".equalsIgnoreCase(detectedColor)) {
                    bench.setServoRot2(0);
                    bench.setServoRot3(0);
                    shootingState = mainTeleOp.ShootingState.STEP_3_KICK_1_START; // Go directly to kick, launcher is already on
                    shootingTimer.reset();
                }
                break;

            case STEP_3_KICK_1_START:
                bench.setServo0(0.3);
                if (shootingTimer.seconds() >= 0.4) { // Short pulse for the kick
                    shootingState = mainTeleOp.ShootingState.STEP_4_KICK_1_END;
                    shootingTimer.reset();
                }
                break;

            case STEP_4_KICK_1_END:
                bench.setServo0(-0.15);
                if (shootingTimer.seconds() >= 0.3) { // Wait before next action
                    shootingState = mainTeleOp.ShootingState.STEP_5_SPIN_TO_BALL_2;
                    shootingTimer.reset();
                }
                break;

            case STEP_5_SPIN_TO_BALL_2:
                bench.setServoRot2(0.35);
                bench.setServoRot3(0.35);
                if ("red".equalsIgnoreCase(detectedColor) && shootingTimer.seconds() >= 0.2) {
                    shootingState = mainTeleOp.ShootingState.STEP_5_CORRECTION;
                    shootingTimer.reset();
                }
                break;

            case STEP_5_CORRECTION:
                bench.setServoRot2(-0.2);
                bench.setServoRot3(-0.2);
                if (shootingTimer.seconds() >= 0.15 && "red".equalsIgnoreCase(detectedColor)) {
                    bench.setServoRot2(0);
                    bench.setServoRot3(0);
                    shootingState = mainTeleOp.ShootingState.STEP_6_KICK_2_START;
                    shootingTimer.reset();
                }
                break;

            case STEP_6_KICK_2_START:
                bench.setServo0(0.3);
                if (shootingTimer.seconds() >= 0.4) { // Short pulse for the kick
                    shootingState = mainTeleOp.ShootingState.STEP_7_KICK_2_END;
                    shootingTimer.reset();
                }
                break;

            case STEP_7_KICK_2_END:
                bench.setServo0(-0.15);
                if (shootingTimer.seconds() >= 0.3) { // Wait before next action
                    shootingState = mainTeleOp.ShootingState.STEP_8_SPIN_TO_BALL_3;
                    shootingTimer.reset();
                }
                break;

            case STEP_8_SPIN_TO_BALL_3:
                bench.setServoRot2(0.35);
                bench.setServoRot3(0.35);
                if ("red".equalsIgnoreCase(detectedColor) && shootingTimer.seconds() >= 0.2) {
                    shootingState = mainTeleOp.ShootingState.STEP_8_CORRECTION;
                    shootingTimer.reset();
                }
                break;

            case STEP_8_CORRECTION:
                bench.setServoRot2(-0.2);
                bench.setServoRot3(-0.2);
                if (shootingTimer.seconds() >= 0.15 && "red".equalsIgnoreCase(detectedColor)) {
                    bench.setServoRot2(0);
                    bench.setServoRot3(0);
                    shootingState = mainTeleOp.ShootingState.STEP_9_KICK_3_START;
                    shootingTimer.reset();
                }
                break;

            case STEP_9_KICK_3_START:
                bench.setServo0(0.3);
                if (shootingTimer.seconds() >= 0.4) { // Short pulse for the kick
                    shootingState = mainTeleOp.ShootingState.STEP_10_KICK_3_END;
                    shootingTimer.reset();
                }
                break;

            case STEP_10_KICK_3_END:
                bench.setServo0(-0.15);
                Lancer.setLauncherPower(0);
                bench.setServoRot2(0);
                bench.setServoRot3(0);
                shootingState = mainTeleOp.ShootingState.IDLE; // Sequence finished
                break;
        }
    } else {
        //Manual Controls
        if (rightStickButtonCurrentlyPressed && !rightStickButtonPreviouslyPressed) {
            shootingState = mainTeleOp.ShootingState.STEP_2_LAUNCHER_ON; // Start sequence by turning on launcher
            shootingTimer.reset();
        } else {
            //RotServo ball spinning and Sorting State Transitions
            if (ballSpinnerRunning && runtime.seconds() >= 0.495) {
                bench.setServoRot2(0);
                bench.setServoRot3(0);
                ballSpinnerRunning = false;
            }*/
}
