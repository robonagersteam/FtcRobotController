package org.firstinspires.ftc.teamcode.ColorSensor;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

public class ppg1 {
    colorTest colorSensors;
    servoExample bench;
    private ElapsedTime timer = new ElapsedTime();

    public ppg1(servoExample sharedBench, colorTest sharedSensors) {
        this.bench = sharedBench;
        this.colorSensors = sharedSensors;
    }


    public enum State {
        IDLE_1,
        SCANNING_1,
        BALL1_STEP1_1,
        BALL1_STEP2_1,
        BALL1_STEP3_1,
        BALL1_STEP4_1,
        BALL1_STEP5_1,
        BALL2_STEP1_1,
        BALL2_STEP2_1,
        BALL2_STEP3_1,
        BALL2_STEP4_1,
        BALL2_STEP5_1,
        BALL3_STEP1_1,
        BALL3_STEP2_1,
        BALL3_STEP3_1,
        BALL3_STEP4_1,
        BALL3_STEP5_1
    }

    public State currentState = State.IDLE_1;


    public void update() {
        switch (currentState) {
            case IDLE_1:
                // Nothing happens here
                break;

            case SCANNING_1:
                if (colorSensors.isBall1Green()) {
                    currentState = State.BALL1_STEP1_1;
                    timer.reset();
                } else if (colorSensors.isBall2Green()) {
                    currentState = State.BALL2_STEP1_1;
                    timer.reset();
                } else if (!colorSensors.isBall1Green() && !colorSensors.isBall2Green()) {
                    currentState = State.BALL3_STEP1_1;
                    timer.reset();
                }
                break;

            // Ball 1 Sequence
            case BALL1_STEP1_1:
                if ((timer.milliseconds() % 300) < 100) {
                    bench.setServo4(0.1); 
                } else {
                    bench.setServo4(0.3);  
                }
                if (timer.seconds() >= 1.0) {
                    currentState = State.BALL1_STEP2_1;
                    timer.reset();
                }
                break;

            case BALL1_STEP2_1:
                bench.setServo4(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL1_STEP3_1;
                    timer.reset();
                }
                break;
            case BALL1_STEP3_1:
                bench.setServo3(0.2);
                if (timer.seconds() >= 0.5) {
                    currentState = State.BALL1_STEP4_1;
                    timer.reset();
                }
                break;
            case BALL1_STEP4_1:
                bench.setServo3(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL1_STEP5_1;
                    timer.reset();
                }
                break;
            case BALL1_STEP5_1:
                bench.setServo2(0.8);
                if (timer.seconds() >= 0.5) {
                    bench.setServo2(0);
                    currentState = State.IDLE_1;
                }
                break;

            // Ball 2 Sequence
            case BALL2_STEP1_1:
                if ((timer.milliseconds() % 300) < 100) {
                    bench.setServo4(0.1); 
                } else {
                    bench.setServo4(0.3);  
                }
                if (timer.seconds() >= 1.0) {
                    currentState = State.BALL2_STEP2_1;
                    timer.reset();
                }
                break;

            case BALL2_STEP2_1:
                bench.setServo4(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL2_STEP3_1;
                    timer.reset();
                }
                break;
            case BALL2_STEP3_1:
                bench.setServo2(0.8);
                if (timer.seconds() >= 0.5) {
                    currentState = State.BALL2_STEP4_1;
                    timer.reset();
                }
                break;
            case BALL2_STEP4_1:
                bench.setServo2(0);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL2_STEP5_1;
                    timer.reset();
                }
                break;
            case BALL2_STEP5_1:
                bench.setServo3(0.2);
                if (timer.seconds() >= 0.5) {
                    bench.setServo3(0.8);
                    currentState = State.IDLE_1;
                }
                break;

            // Ball 3 Sequence
            case BALL3_STEP1_1:
                if ((timer.milliseconds() % 300) < 100) {
                    bench.setServo2(0.85); 
                } else {
                    bench.setServo2(0.75);  
                }
                if (timer.seconds() >= 1.0) {
                    currentState = State.BALL3_STEP2_1;
                    timer.reset();
                }
                break;

            case BALL3_STEP2_1:
                bench.setServo2(0.0);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL3_STEP3_1;
                    timer.reset();
                }
                break;
            case BALL3_STEP3_1:
                bench.setServo3(0.2);
                if (timer.seconds() >= 0.5) {
                    currentState = State.BALL3_STEP4_1;
                    timer.reset();
                }
                break;
            case BALL3_STEP4_1:
                bench.setServo3(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL3_STEP5_1;
                    timer.reset();
                }
                break;
            case BALL3_STEP5_1:
                bench.setServo4(0.2);
                if (timer.seconds() >= 0.5) {
                    bench.setServo4(0.8);
                    currentState = State.IDLE_1;
                }
                break;
        }
    }
}
