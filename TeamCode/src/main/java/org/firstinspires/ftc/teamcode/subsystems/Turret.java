package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.TouchSensor;

import org.firstinspires.ftc.teamcode.util.GlobalConstants;

public class Turret {
    private final DcMotorEx turretMotor;
    private final Servo turret1;
    private final Servo turret2;
    private boolean wasPressed = false;

    private double targetAngle = 0;

    // Tune PID!!!
    public static double kP = 0.018;
    public static double kD = 0.0008;
    public static double kS = 0.025; // friction
    public static double DEADBAND_DEG = 1.2;
    private double previousError = 0;
    private long previousTimeNanos = 0;

    public static final double GOAL_X = GlobalConstants.GOAL_X;
    public static final double GOAL_Y = GlobalConstants.GOAL_Y;

    private static final double MIN_ANGLE = -120;
    private static final double MAX_ANGLE = 140;

    private static final double SERVO_RANGE = 350.0;

    public static double SERVO1_CENTER = 0.5;
    public static double SERVO2_CENTER = 0.5;

    private final boolean usesServoTurret;

    public Turret(HardwareMap hardwareMap) {
        turretMotor = hardwareMap.tryGet(DcMotorEx.class, "turret");
        turret1 = hardwareMap.tryGet(Servo.class, "turret1");
        turret2 = hardwareMap.tryGet(Servo.class, "turret2");

        usesServoTurret = turret1 != null && turret2 != null;

        if (usesServoTurret) {
            turret1.setDirection(Servo.Direction.FORWARD);
            turret2.setDirection(Servo.Direction.REVERSE);
            setTargetAngle(0);
        } else if (turretMotor != null) {
            turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            turretMotor.setDirection(DcMotor.Direction.FORWARD);
        }
    }
    }

    public double getTargetAngle() {
        return targetAngle;
    }

    public double getError() {
        return normalizeDegrees(targetAngle - getCurrentAngle());
    }

    public void setTargetAngle(double angle) {
        angle = normalizeDegrees(angle);
        angle = Math.max(MIN_ANGLE, Math.min(MAX_ANGLE, angle));
        targetAngle = angle;

        if (usesServoTurret) {
            update();
        }
    }

    public void update() {
        if (usesServoTurret) {
            double position1 = SERVO1_CENTER + targetAngle / SERVO_RANGE;
            double position2 = SERVO2_CENTER + targetAngle / SERVO_RANGE;

            position1 = Math.max(0.0, Math.min(1.0, position1));
            position2 = Math.max(0.0, Math.min(1.0, position2));

            turret1.setPosition(position1);
            turret2.setPosition(position2);
            return;
        }

        if (turretMotor == null) {
            return;
        }

        double error = getError();

        long currentTimeNanos = System.nanoTime();
        if (previousTimeNanos == 0) {
            previousTimeNanos = currentTimeNanos;
            previousError = error;
            turretMotor.setPower(0);
            return;
        }

        double deltaTime = (currentTimeNanos - previousTimeNanos) / 1_000_000_000.0;
        if (deltaTime <= 0) {
            return;
        }

        double proportional = kP * error;
        double derivative = (error - previousError) / deltaTime;
        double derivativePower = kD * derivative;
        double power = proportional + derivativePower;

        if (Math.abs(error) > DEADBAND_DEG) {
            power += Math.signum(error) * kS;
        } else {
            power = 0;
        }

        if (power > 0.8) power = 0.8;
        if (power < -0.8) power = -0.8;

        turretMotor.setPower(power);

        previousError = error;
        previousTimeNanos = currentTimeNanos;
    }

    public double autoAim(double robotX, double robotY, double robotHeadingDeg) {
        double dx = GOAL_X - robotX;
        double dy = GOAL_Y - robotY;

        double fieldAngleToGoal = Math.toDegrees(Math.atan2(dy, dx));
        double turretAngle = fieldAngleToGoal - robotHeadingDeg + 180;

        return normalizeDegrees(turretAngle);
    }
        return normalizeDegrees(turretAngle);
    }

    public double normalizeDegrees(double angle) {
    public double normalizeDegrees(double angle) {
        while (angle > 180) {
            angle -= 360;
        }

        while (angle < -180) {
            angle += 360;
        }

        return angle;
    }

    public void manual(double power) {
        if (usesServoTurret) {
            setTargetAngle(power);
        } else if (turretMotor != null) {
            turretMotor.setPower(power);
        }
    }
}
