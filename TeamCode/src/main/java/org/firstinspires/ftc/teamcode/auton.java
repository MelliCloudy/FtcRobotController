
package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Blinker;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

//Type of Program (Auto or TeleOp)
@Autonomous(name = "auton", group = "auton")


// FR: 0
// BR: 1
// TL: 2
// BL: 3

// temp stuff so i can push Iakfjleridjfopvervji;wekf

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

        CRServo axonServo = hardwareMap.get(CRServo.class, "axonServo");
        Input input = new Input(gamepad1, gamepad2);


        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD); // fuck u this single line caused me so much pain
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.setPosition(new Pose2D(DistanceUnit.CM, 0, 0, AngleUnit.RADIANS, 0));
        pinpoint.setOffsets(20, 0, DistanceUnit.CM);

        Movement movement = new Movement(LeftFront, LeftBack, RightFront, RightBack, input, pinpoint);
        apriltag tagTracker = new apriltag(limelight, pinpoint);
        tagTracker.start();
        telemetry.addData("Status", "Initialized");
        telemetry.update();

     //   limelight.pipelineSwitch(0);
       // limelight.start();

        //pinpoint.resetPositionandIMU();

        waitForStart();

        while (opModeIsActive()) {
            pinpoint.update();

            Pose2D error = movement.moveTo(new Pose2D(DistanceUnit.CM, 0, 0, AngleUnit.DEGREES, 0));
            telemetry.addData("x error (cm)", error.getX(DistanceUnit.CM));
            telemetry.addData("y error (cm)", error.getY(DistanceUnit.CM));
            telemetry.addData("r error (deg)", error.getHeading(AngleUnit.DEGREES));

            telemetry.update();

            /*
            Pose2D targetPose = tagTracker.getTargetPose(50.0);

            if (targetPose != null) {
                Pose2D error = movement.moveTo(targetPose);
                double distanceErrorCm = Math.hypot(error.getX(DistanceUnit.CM), error.getY(DistanceUnit.CM));
                if (distanceErrorCm <= 5.0) {
                    IntakeMotor.setPower(-1.0);
                    axonServo.setPower(1.0);
                    telemetry.addData("Status", "arrived at tag - running intake");
                } else {
                    IntakeMotor.setPower(0.0);
                    axonServo.setPower(0.0);
                    telemetry.addData("Status", "driving to tag");
                }
                telemetry.addData("tag ID", tagTracker.getDetectedTagId());
                telemetry.addData("distance error (cm)", distanceErrorCm);
            } else {
                LeftFront.setPower(0.0);
                LeftBack.setPower(0.0);
                RightFront.setPower(0.0);
                RightBack.setPower(0.0);
                IntakeMotor.setPower(0.0);
                axonServo.setPower(0.0);
                telemetry.addData("Status", "searching for apriltag");
            }
            telemetry.update();
        }
        tagTracker.stop();

             */
        }
    }
}


/*
\^^^----------______________
|##\   _  _  __  _ ___ \####^\__
|##/ ((_ /< //_ )) //  /####  __/
|#/_=_=_=_-_ _ _______/#####/
/----^^^^^^^^^
a
tootpass

      



 */

