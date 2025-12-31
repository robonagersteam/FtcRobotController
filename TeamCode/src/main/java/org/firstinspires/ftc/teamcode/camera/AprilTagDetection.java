package org.firstinspires.ftc.teamcode.camera;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

/**
 * This OpMode demonstrates AprilTag detection and pose estimation using a webcam.
 * It displays X, Y, Z coordinates and distance from detected AprilTags.
 */
@TeleOp(name = "AprilTag Detection", group = "Vision")
public class AprilTagDetection extends LinearOpMode {

    private static final boolean USE_WEBCAM = true;  // Set to true for webcam, false for phone camera

    /**
     * The variable to store our instance of the AprilTag processor.
     */
    private AprilTagProcessor aprilTag;

    /**
     * The variable to store our instance of the vision portal.
     */
    private VisionPortal visionPortal;

    @Override
    public void runOpMode() {

        initAprilTag();

        // Wait for the DS start button to be touched.
        telemetry.addData("DS preview on/off", "3 dots, Camera Stream");
        telemetry.addData(">", "Touch START to start OpMode");
        telemetry.update();
        waitForStart();

        if (opModeIsActive()) {
            while (opModeIsActive()) {

                telemetryAprilTag();

                // Push telemetry to the Driver Station.
                telemetry.update();

                // Save CPU resources; can resume streaming when needed.
                if (gamepad1.dpad_down) {
                    visionPortal.stopStreaming();
                } else if (gamepad1.dpad_up) {
                    visionPortal.resumeStreaming();
                }

                // Share the CPU.
                sleep(20);
            }
        }

        // Save more CPU resources when camera is no longer needed.
        visionPortal.close();

    }   // end method runOpMode()

    /**
     * Initialize the AprilTag processor.
     */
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
    private void telemetryAprilTag() {

        List<org.firstinspires.ftc.vision.apriltag.AprilTagDetection> currentDetections = aprilTag.getDetections();
        telemetry.addData("# AprilTags Detected", currentDetections.size());

        // Step through the list of detections and display info for each one.
        for (org.firstinspires.ftc.vision.apriltag.AprilTagDetection detection : currentDetections) {
            if (detection.metadata != null) {
                telemetry.addLine(String.format("\n==== (ID %d) %s", detection.id, detection.metadata.name));
                
                // FTC SDK provides measurements in inches, convert to centimeters
                // 1 inch = 2.54 cm
                double x_inches = detection.ftcPose.x;
                double y_inches = detection.ftcPose.y;
                double z_inches = detection.ftcPose.z;
                
                // Convert to centimeters
                double x_cm = x_inches * 2.54;
                double y_cm = y_inches * 2.54;
                double z_cm = z_inches * 2.54;
                
                // Calculate distance from AprilTag using 3D distance formula
                // Distance = sqrt(x^2 + y^2 + z^2)
                double distance_inches = Math.sqrt(x_inches * x_inches + y_inches * y_inches + z_inches * z_inches);
                double distance_cm = distance_inches * 2.54;
                
                // Display X, Y, Z coordinates in centimeters
                telemetry.addLine(String.format("X: %6.1f cm (Right)", x_cm));
                telemetry.addLine(String.format("Y: %6.1f cm (Forward)", y_cm));
                telemetry.addLine(String.format("Z: %6.1f cm (Up)", z_cm));
                
                // Display distance prominently
                telemetry.addLine(String.format("Distance: %6.1f cm", distance_cm));
                telemetry.addLine(String.format("Range (Y): %6.1f cm", detection.ftcPose.range * 2.54));
                
                // Display orientation information
                telemetry.addLine(String.format("Pitch: %6.1f deg", detection.ftcPose.pitch));
                telemetry.addLine(String.format("Roll: %6.1f deg", detection.ftcPose.roll));
                telemetry.addLine(String.format("Yaw: %6.1f deg", detection.ftcPose.yaw));
                
            } else {
                telemetry.addLine(String.format("\n==== (ID %d) Unknown", detection.id));
                telemetry.addLine(String.format("Center %6.0f %6.0f   (pixels)", detection.center.x, detection.center.y));
            }
        }   // end for() loop

        // Add "key" information to telemetry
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

    }   // end method telemetryAprilTag()

}   // end class
