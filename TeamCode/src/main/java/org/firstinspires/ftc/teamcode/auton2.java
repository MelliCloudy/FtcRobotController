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



@Autonomous(name = "parking", group = "auton")
public class auton2 extends LinearOpMode {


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
        ShooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(100, 0, 0, 12.0));

        CRServo axonServo = hardwareMap.get(CRServo.class, "axonServo");
        Input input = new Input(gamepad1, gamepad2);
        Shooter shooter = new Shooter(ShooterMotor, input, telemetry);

        Movement movement = new Movement(LeftFront, LeftBack, RightFront, RightBack, input, pinpoint, telemetry);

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
        ElapsedTime shootTimer = new ElapsedTime();
        ElapsedTime autonTimer = new ElapsedTime();

        final double targetStopDistanceCm = 195.0;
        boolean parkingStarted = false;
        double parkingStartX = 0.0;
        double parkingStartY = 0.0;
        final double maxParkingDistanceCm = 30.0;

        autonTimer.reset();

        while (opModeIsActive()) {
            pinpoint.update();
            movement.moveTo(new Pose2D(DistanceUnit.CM, 240, 135, AngleUnit.DEGREES, 0));

        }

        tagTracker.stop();

    }

}