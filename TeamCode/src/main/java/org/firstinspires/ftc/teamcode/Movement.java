
package org.firstinspires.ftc.teamcode;

import android.sax.StartElementListener;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.opencv.core.Mat;
import  com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

public class Movement {
    final int FLFrontDir = -1;
    final int FRFrontDir = 1;
    final int BLFrontDir = 1;
    final int BRFrontDir = 1;
    final double slowMult = 0.2;
    double basedir = 0;
    GoBildaPinpointDriver pinpoint;
    DcMotor LeftFront, LeftBack, RightFront, RightBack;
    Input input;
    Telemetry telemetry;

    public Movement(DcMotor LF, DcMotor LB, DcMotor RF, DcMotor RB, Input input, GoBildaPinpointDriver pinpoint) {
        LeftFront = LF;
        LeftBack = LB;
        RightFront = RF;
        RightBack = RB;
        this.input = input;
        this.pinpoint = pinpoint;
    }
    public Movement(DcMotor LF, DcMotor LB, DcMotor RF, DcMotor RB, Input input, GoBildaPinpointDriver pinpoint, Telemetry telemetry) {
        LeftFront = LF;
        LeftBack = LB;
        RightFront = RF;
        RightBack = RB;
        this.input = input;
        this.pinpoint = pinpoint;
        this.telemetry = telemetry;
    }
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
    public double run() {
        double x, y, rot;
        x = input.moveX();
        y = input.moveY();
        rot = input.rotation();
        x *= (slowMult + (1-input.slow())*(1-slowMult));
        y *= (slowMult + (1-input.slow())*(1-slowMult));
        rot *= (slowMult + (1-input.slow())*(1-slowMult));
        double heading = pinpoint.getHeading(AngleUnit.RADIANS);
        if (input.reset()) {
            basedir = heading;
        }
        heading -= basedir;
        if (input.toggleFieldCentric()) {
            double rotatedx = x * Math.cos(2 * Math.PI - heading) - y * Math.sin(2 * Math.PI - heading);
            double rotatedy = x * Math.sin(2 * Math.PI - heading) + y * Math.cos(2 * Math.PI - heading);
            move(rotatedx, rotatedy, rot);
            if (telemetry != null) telemetry.addData("Centric: ", "field");
        }
        else {
            move(x, y, rot);
            if (telemetry != null) telemetry.addData("Centric: ", "robot");
        }
        return heading;
    }

    PID xpid = new PID(0.01, 0, 0.5, 1);
    PID ypid = new PID(0.01, 0, 0.5, 1);
    PID rpid = new PID(0.01, 0, 0.5, 1);
    public Pose2D moveTo(Pose2D desiredPos) {
        Pose2D currentPos = pinpoint.getPosition();
        double xerror = currentPos.getX(DistanceUnit.CM) - desiredPos.getX(DistanceUnit.CM);
        double yerror = currentPos.getY(DistanceUnit.CM) - desiredPos.getY(DistanceUnit.CM);
        double diff = (currentPos.getHeading(AngleUnit.DEGREES) - desiredPos.getHeading(AngleUnit.DEGREES) + 180.0) % 360.0 - 180.0;
        double rerror =  diff < -180.0 ? diff + 360.0 : diff;
        double moveX = -xpid.update(xerror);
        double moveY = ypid.update(yerror);
        double moveR = rpid.update(rerror);
        double heading = pinpoint.getHeading(AngleUnit.RADIANS);
        double rotatedx = moveY*Math.cos(2*Math.PI-heading) - moveX*Math.sin(2*Math.PI-heading);
        double rotatedy = moveY*Math.sin(2*Math.PI-heading) + moveX*Math.cos(2*Math.PI-heading);
        move(rotatedx, rotatedy, moveR);
        return new Pose2D(DistanceUnit.CM, moveX, moveY, AngleUnit.DEGREES, moveR);
    }
    public Pose2D moveTo(double desiredX_CM, double desiredY_CM, double desiredR_DEG) {
        Pose2D currentPos = pinpoint.getPosition();
        double xerror = currentPos.getX(DistanceUnit.CM) - desiredX_CM;
        double yerror = currentPos.getY(DistanceUnit.CM) - desiredY_CM;
        double diff = (currentPos.getHeading(AngleUnit.DEGREES) - desiredR_DEG + 180.0) % 360.0 - 180.0;
        double rerror =  diff < -180.0 ? diff + 360.0 : diff;
        double moveX = -xpid.update(xerror);
        double moveY = ypid.update(yerror);
        double moveR = rpid.update(rerror);
        double heading = pinpoint.getHeading(AngleUnit.RADIANS);
        double rotatedx = moveY*Math.cos(2*Math.PI-heading) - moveX*Math.sin(2*Math.PI-heading);
        double rotatedy = moveY*Math.sin(2*Math.PI-heading) + moveX*Math.cos(2*Math.PI-heading);
        move(rotatedx, rotatedy, moveR);
        return new Pose2D(DistanceUnit.CM, moveX, moveY, AngleUnit.DEGREES, moveR);
    }
    public double ForwardRot(Vector2 movement) {
        double diff = (pinpoint.getHeading(AngleUnit.DEGREES) - movement.angle()*180/Math.PI + 180.0) % 360.0 - 180.0;
        double error =  diff < -180.0 ? diff + 360.0 : diff;
        return rpid.update(error);
    }
}
