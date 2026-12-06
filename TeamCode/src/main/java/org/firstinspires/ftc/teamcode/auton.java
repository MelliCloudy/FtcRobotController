package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;

@Autonomous(name = "auton", group = "auton")
public class auton extends LinearOpMode {

    public void runOpMode() throws InterruptedException {
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");

        DcMotor leftFront = hardwareMap.get(DcMotor.class, "leftFront");
        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftFront.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        DcMotor rightFront = hardwareMap.get(DcMotor.class, "rightFront");
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        DcMotor leftBack = hardwareMap.get(DcMotor.class, "leftBack");
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        DcMotor rightBack = hardwareMap.get(DcMotor.class, "rightBack");
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        DcMotor intakeMotor = hardwareMap.get(DcMotor.class, "Intake");
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        DcMotorEx shooterMotor = hardwareMap.get(DcMotorEx.class, "Shooter");
        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(100, 0, 0, 12.0));

        CRServo axonServo = hardwareMap.get(CRServo.class, "axonServo");
        Input input = new Input(gamepad1, gamepad2);

        Movement movement = new Movement(leftFront, leftBack, rightFront, rightBack, input, pinpoint, telemetry);

        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.REVERSED, GoBildaPinpointDriver.EncoderDirection.REVERSED);
        pinpoint.setOffsets(20, 0, DistanceUnit.CM);

        pinpoint.resetPosAndIMU();
        apriltag tagTracker = new apriltag(limelight, pinpoint);
        tagTracker.start();

        telemetry.addData("Status", "initialized");
        telemetry.update();

        waitForStart();

        boolean arrived = false;
        boolean parkingStarted = false;

        ElapsedTime shootTimer = new ElapsedTime();
        ElapsedTime autonTimer = new ElapsedTime();

        double parkingTargetX = 0.0;
        double parkingTargetY = 0.0;

        final double targetStopDistanceCm = 195.0;
        final double targetRightCm = 135.0;
        final double targetBackCm = 240.0;

        PID distancePid = new PID(0.03, 0, 0.1, 0.5);
        autonTimer.reset();

        while (opModeIsActive()) {
            pinpoint.update();
            Pose2D currentPos = pinpoint.getPosition();

            if (autonTimer.seconds() > 15.0) {
                shooterMotor.setVelocity(0, AngleUnit.DEGREES);
                axonServo.setPower(0.0);
                intakeMotor.setPower(0.0);

                if (!parkingStarted) {
                    parkingStarted = true;
                    parkingTargetX = currentPos.getX(DistanceUnit.CM) + targetRightCm;
                    parkingTargetY = currentPos.getY(DistanceUnit.CM);
                }

                double xTraveled = Math.abs(currentPos.getX(DistanceUnit.CM) - (parkingTargetX - targetRightCm));

                if (xTraveled < targetRightCm) {
                    movement.moveTo(parkingTargetX, parkingTargetY, 0.0);
                    telemetry.addData("Parking", "moving right (135cm)");
                    telemetry.addData("X Traveled (cm)", xTraveled);
                }
                else {
                    double finalTargetY = parkingTargetY - targetBackCm;

                    if (Math.abs(currentPos.getY(DistanceUnit.CM) - finalTargetY) > 5.0) {
                        movement.moveTo(parkingTargetX, finalTargetY, 0.0);
                        telemetry.addData("Parking", "moving back (240cm)");
                        telemetry.addData("Y Traveled (cm)", Math.abs(currentPos.getY(DistanceUnit.CM) - parkingTargetY));
                    } else {
                        movement.moveTo(parkingTargetX, finalTargetY, 0.0);
                        telemetry.addData("Parking", "fully done/parked");
                    }
                }
            }
            else if (arrived) {
                movement.moveTo(currentPos.getX(DistanceUnit.CM), currentPos.getY(DistanceUnit.CM), 0.0);
                shooterMotor.setVelocity(250, AngleUnit.DEGREES);

                if (shootTimer.seconds() > 5.0) {
                    axonServo.setPower(1.0);
                    intakeMotor.setPower(-1.0);
                    telemetry.addData("Status", "shooting & intake happening");
                } else {
                    telemetry.addData("Status", "spinning shooter warmup (5s)");
                }
            }
            else {
                LLResult result = limelight.getLatestResult();
                if (result != null && result.isValid() && !result.getFiducialResults().isEmpty()) {
                    FiducialResult fiducial = result.getFiducialResults().get(0);
                    double distanceErrorCm = Math.abs(fiducial.getRobotPoseTargetSpace().getPosition().z) * 100.0;

                    if (distanceErrorCm <= targetStopDistanceCm) {
                        arrived = true;
                        shootTimer.reset();
                    } else {
                        double drivePower = distancePid.update(distanceErrorCm - targetStopDistanceCm);
                        movement.moveTo(currentPos.getX(DistanceUnit.CM), currentPos.getY(DistanceUnit.CM) - drivePower, 0.0);
                        telemetry.addData("Status", "driving to AprilTag");
                    }
                    telemetry.addData("Tag ID", fiducial.getFiducialId());
                    telemetry.addData("Distance Error (cm)", distanceErrorCm);
                } else {
                    movement.moveTo(currentPos.getX(DistanceUnit.CM), currentPos.getY(DistanceUnit.CM), 0.0);
                    shooterMotor.setVelocity(0, AngleUnit.DEGREES);
                    telemetry.addData("Status", "waiting / tag not in view");
                }
            }
            telemetry.update();
        }
        tagTracker.stop();
    }
}