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
    final double sprintMoveMult = 1.2;
    final double sprintTurnMult = 1.2;
    final double brakeMoveMult = 0.7;
    final double brakeTurnMult = 0.7;

    double flywheelPower = 1;

    public void runOpMode() throws InterruptedException {
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");

        DcMotor LeftFront = hardwareMap.get(DcMotor.class, "leftFront");
        LeftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LeftFront.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        DcMotor RightFront = hardwareMap.get(DcMotor.class, "rightFront");
        RightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RightFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        DcMotor LeftBack = hardwareMap.get(DcMotor.class, "leftBack");
        LeftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LeftBack.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        DcMotor RightBack = hardwareMap.get(DcMotor.class, "rightBack");
        RightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RightBack.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        DcMotor IntakeMotor = hardwareMap.get(DcMotor.class, "Intake");
        IntakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        IntakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        DcMotorEx ShooterMotor = hardwareMap.get(DcMotorEx.class, "Shooter");
        ShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        ShooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(100, 0, 0, 0));

        CRServo axonServo = hardwareMap.get(CRServo.class, "axonServo");
        Input input = new Input(gamepad1, gamepad2);

        Shooter shooter = new Shooter(ShooterMotor, input, telemetry);

        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.REVERSED, GoBildaPinpointDriver.EncoderDirection.REVERSED);
        pinpoint.setOffsets(20, 0, DistanceUnit.CM);

        pinpoint.resetPosAndIMU();
        Movement movement = new Movement(LeftFront, LeftBack, RightFront, RightBack, input, pinpoint);
        apriltag tagTracker = new apriltag(limelight, pinpoint);
        tagTracker.start();
        telemetry.addData("Status", "initialized");
        telemetry.update();

        waitForStart();

        Pose2D lockedTargetPose = null;
        boolean arrived = false;
        ElapsedTime shootTimer = new ElapsedTime();

        while (opModeIsActive()) {
            pinpoint.update();
            Pose2D pos = pinpoint.getPosition();

            telemetry.addData("x(cm)", pos.getX(DistanceUnit.CM));
            telemetry.addData("y(cm)", pos.getY(DistanceUnit.CM));
            telemetry.addData("r(deg)", pos.getHeading(AngleUnit.DEGREES));

            if (!arrived) {
                Pose2D rawTarget = tagTracker.getTargetPose(30);
                if (rawTarget != null) {
                    double dxRaw = rawTarget.getX(DistanceUnit.CM) - pos.getX(DistanceUnit.CM);
                    double dyRaw = rawTarget.getY(DistanceUnit.CM) - pos.getY(DistanceUnit.CM);
                    double correctedX = pos.getX(DistanceUnit.CM) - dxRaw;
                    double correctedY = pos.getY(DistanceUnit.CM) - dyRaw;

                    double lockedHeading = (lockedTargetPose == null) ? pos.getHeading(AngleUnit.DEGREES) : lockedTargetPose.getHeading(AngleUnit.DEGREES);
                    lockedTargetPose = new Pose2D(DistanceUnit.CM, correctedX, correctedY, AngleUnit.DEGREES, lockedHeading);
                }
            }

            if (lockedTargetPose != null) {
                double dx = pos.getX(DistanceUnit.CM) - lockedTargetPose.getX(DistanceUnit.CM);
                double dy = pos.getY(DistanceUnit.CM) - lockedTargetPose.getY(DistanceUnit.CM);
                double distanceErrorCm = Math.hypot(dx, dy);

                if (distanceErrorCm <= 6.0 && !arrived) {
                    arrived = true;
                    shootTimer.reset();
                }

                if (arrived) {
                    LeftFront.setPower(0.0);
                    LeftBack.setPower(0.0);
                    RightFront.setPower(0.0);
                    RightBack.setPower(0.0);

                    ShooterMotor.setVelocity(155, AngleUnit.DEGREES);

                    if (shootTimer.seconds() > 0.75) {
                        axonServo.setPower(1.0);
                        IntakeMotor.setPower(-1.0);
                    }
                    telemetry.addData("Status", "arrived - shooting");
                } else {
                    movement.moveTo(lockedTargetPose);
                    IntakeMotor.setPower(0.0);
                    axonServo.setPower(0.0);
                    ShooterMotor.setVelocity(0, AngleUnit.DEGREES);
                    telemetry.addData("Status", "driving to target");
                }

                telemetry.addData("tag ID", tagTracker.getDetectedTagId());
                telemetry.addData("distance error(cm)", distanceErrorCm);
            } else {
                LeftFront.setPower(0.0);
                LeftBack.setPower(0.0);
                RightFront.setPower(0.0);
                RightBack.setPower(0.0);
                IntakeMotor.setPower(0.0);
                axonServo.setPower(0.0);
                ShooterMotor.setVelocity(0, AngleUnit.DEGREES);

                telemetry.addData("Status", "waiting / tag not in view");
            }
            telemetry.update();
        }
        tagTracker.stop();
    }
}