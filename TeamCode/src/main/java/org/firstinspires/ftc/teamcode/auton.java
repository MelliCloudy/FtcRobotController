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

@Autonomous(name = "auton", group = "auton")
public class auton extends LinearOpMode {
    final int FLFrontDir = -1;
    final int FRFrontDir = 1;
    final int BLFrontDir = 1;
    final int BRFrontDir = 1;

    DcMotor LeftFront, LeftBack, RightFront, RightBack;

    private void move(double x, double y, double rot) {
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rot), 1);
        double frontLeftPower = (y + x + rot) / denominator;
        double backLeftPower = (y - x + rot) / denominator;
        double frontRightPower = (y - x - rot) / denominator;
        double backRightPower = (y + x - rot) / denominator;

        LeftFront.setPower(FLFrontDir * frontLeftPower);
        LeftBack.setPower(BLFrontDir * backLeftPower);
        RightFront.setPower(FRFrontDir * frontRightPower);
        RightBack.setPower(BRFrontDir * backRightPower);
    }

    public void runOpMode() throws InterruptedException {
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");

        LeftFront = hardwareMap.get(DcMotor.class, "leftFront");
        LeftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LeftFront.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        RightFront = hardwareMap.get(DcMotor.class, "rightFront");
        RightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RightFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        LeftBack = hardwareMap.get(DcMotor.class, "leftBack");
        LeftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LeftBack.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        RightBack = hardwareMap.get(DcMotor.class, "rightBack");
        RightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RightBack.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        DcMotor IntakeMotor = hardwareMap.get(DcMotor.class, "Intake");
        IntakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        IntakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        DcMotorEx ShooterMotor = hardwareMap.get(DcMotorEx.class, "Shooter");
        ShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        ShooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(100, 0, 0, 12.0));

        CRServo axonServo = hardwareMap.get(CRServo.class, "axonServo");
        Input input = new Input(gamepad1, gamepad2);
        Shooter shooter = new Shooter(ShooterMotor, input, telemetry);

        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.REVERSED, GoBildaPinpointDriver.EncoderDirection.REVERSED);
        pinpoint.setOffsets(20, 0, DistanceUnit.CM);

        pinpoint.resetPosAndIMU();
        apriltag tagTracker = new apriltag(limelight, pinpoint);
        tagTracker.start();
        telemetry.addData("Status", "initialized");
        telemetry.update();

        waitForStart();

        ElapsedTime shootTimer = new ElapsedTime();
        ElapsedTime autonTimer = new ElapsedTime();

        boolean parkingStarted = false;
        double parkingStartX = 0.0;
        double parkingStartY = 0.0;
        final double targetRightCm = 135.0;
        final double targetBackCm = 240.0;

        autonTimer.reset();
        shootTimer.reset();

        while (opModeIsActive()) {
            pinpoint.update();
            Pose2D pos = pinpoint.getPosition();

            if (autonTimer.seconds() > 15.0) {
                ShooterMotor.setVelocity(0, AngleUnit.DEGREES);
                axonServo.setPower(0.0);
                IntakeMotor.setPower(0.0);

                if (!parkingStarted) {
                    parkingStarted = true;
                    parkingStartX = pos.getX(DistanceUnit.CM);
                    parkingStartY = pos.getY(DistanceUnit.CM);
                }

                double xTraveled = pos.getX(DistanceUnit.CM) - parkingStartX;
                double yTraveled = pos.getY(DistanceUnit.CM) - parkingStartY;

                if (Math.abs(xTraveled) < targetRightCm) {
                    move(0.4, 0.0, 0.0);
                    telemetry.addData("Parking", "Moving (135cm)");
                    telemetry.addData("X Traveled (cm)", xTraveled);
                }
                else if (Math.abs(yTraveled) < targetBackCm) {
                    move(0.0, -0.4, 0.0);
                    telemetry.addData("Parking", "Moving (240cm)");
                    telemetry.addData("Y Traveled (cm)", yTraveled);
                }
                else {
                    move(0.0, 0.0, 0.0);
                    telemetry.addData("Parking", "Fully parked & yay");
                }
            }
            else {
                move(0.0, 0.0, 0.0);
                ShooterMotor.setVelocity(250, AngleUnit.DEGREES);

                if (shootTimer.seconds() > 5.0) {
                    axonServo.setPower(1.0);
                    IntakeMotor.setPower(-1.0);
                    telemetry.addData("Status", "shooting & intake");
                } else {
                    telemetry.addData("Status", "spinning shooter (5s)");
                }
            }
            telemetry.update();
        }
        tagTracker.stop();
    }
}