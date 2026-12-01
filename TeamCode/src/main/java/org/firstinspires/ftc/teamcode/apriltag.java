package org.firstinspires.ftc.teamcode;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import java.util.List;

public class apriltag {
    private final Limelight3A limelight;
    private final GoBildaPinpointDriver pinpoint;
    public apriltag(Limelight3A limelight, GoBildaPinpointDriver pinpoint) {
        this.limelight = limelight;
        this.pinpoint = pinpoint;
        this.limelight.pipelineSwitch(0);
    }
    public void start() {
        limelight.start();
    }
    public void stop() {
        limelight.stop();
    }
    public Pose2D getTargetPose(double stopDistanceCm) {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            return null;
        }
        List<FiducialResult> fiducials = result.getFiducialResults();
        if (fiducials.isEmpty()) {
            return null;
        }
        Pose3D robotInTagSpace = fiducials.get(0).getRobotPoseTargetSpace();
        double lateralOffsetCm = robotInTagSpace.getPosition().x * 100.0;
        double forwardDistCm = Math.abs(robotInTagSpace.getPosition().z) * 100.0;
        double yawErrorDeg = robotInTagSpace.getOrientation().getYaw(AngleUnit.DEGREES);
        Pose2D currentPos = pinpoint.getPosition();
        double headingRad = currentPos.getHeading(AngleUnit.RADIANS);

        double forwardDelta = forwardDistCm - stopDistanceCm;
        double strafeDelta = -lateralOffsetCm;

        double targetX = currentPos.getX(DistanceUnit.CM)
                + forwardDelta * Math.cos(headingRad) - strafeDelta * Math.sin(headingRad);
        double targetY = currentPos.getY(DistanceUnit.CM)
                + forwardDelta * Math.sin(headingRad) + strafeDelta * Math.cos(headingRad);
        double targetHead = currentPos.getHeading(AngleUnit.DEGREES) - yawErrorDeg;
        return new Pose2D(DistanceUnit.CM, targetX, targetY, AngleUnit.DEGREES, targetHead);
    }
    public int getDetectedTagId() {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            return -1;
        }

        List<FiducialResult> fiducials = result.getFiducialResults();
        if (fiducials.isEmpty()) {
            return -1;
        }
        return fiducials.get(0).getFiducialId();
    }
}
