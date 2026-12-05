package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.hardware.Hardware;
@TeleOp(name = "QualTeleop")
public class QualTeleop extends OpMode {
    public Hardware robot = new Hardware();
    private Limelight3A limelight3A;
    boolean reversed = false;
    double turningPower;
    boolean launcherOn = false;
    boolean intakeOn = false;
    boolean servoForPollen = true;
    boolean turretOverride = false;
    public int START_1 = 0;
    public int CLOSE_2 = 150;
    public int SHOOT_3 = 1050;
    public int TRANSFER_TOLERANCE = 10;
    public int transferState = 1;
    public int launcherVelocityIncrement = 25;
    // Turret launcher controls
    public int turretPositionIncrement = 25; // How many encoder ticks per button press
    public int turretTargetPosition = 0;
    public double turretPower = 0.30;
    public boolean robotRelativeDrive = false;

    //transferState holds transfer positions 1-3,
    //meaning the buttons (defined later) check which one is next

    public void help() {
        //telemetry.addData("position ", String.format("x=%.2f, y=%.2f, angle=%.2f", follower.getPose().getX(), follower.getPose().getY(), Math.toDegrees(follower.getPose().getHeading())));
        telemetry.addLine("----------------------");
        telemetry.addLine("Gamepad 1");
        telemetry.addData("Left Joy", "Move drive base");
        telemetry.addData("Right Joy (X only)", "Turn drive base");
        telemetry.addData("Dpad Up", "resets IMU");
        telemetry.addData("Dpad Left", "launch servo to pollen pos");
        telemetry.addData("Dpad Right", "launch servo to nectar pos");
        telemetry.addData("RB", "transfer pos 1 & 3");
        telemetry.addData("RT", "launcher");
        telemetry.addData("LT", "intake on/off");
        telemetry.addData("B(o)", "reverse intake direction");
        telemetry.addData("Y(△)", "Increases launcher velocity by 25");
        telemetry.addData("A(х)", "Decreases launcher velocity by 25");
        telemetry.addData("X(□)", "makes robot move toward pos (0, 0, 0)");
        telemetry.addLine();
        telemetry.addLine("Gamepad 2");
        telemetry.addData("Dpad Right", "increases turret position by 25");
        telemetry.addData("Dpad Left", "decreases turret position by 25");
        telemetry.addData("x button", "robotRelativeDrive");
    }

    @Override
    public void init() {
        robot.init(this.hardwareMap, telemetry);

        //This helps so if the transfer is at 1501 (for example),
        // it still moves instead of shifting to 1500 first
        robot.transfer.transferMotor.setTargetPositionTolerance(TRANSFER_TOLERANCE);

        turretTargetPosition = robot.turret.turretMotor.getCurrentPosition();

        robot.turret.turretMotor.setTargetPosition(turretTargetPosition);
        robot.turret.turretMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        robot.turret.turretMotor.setPower(turretPower);

        //initialize camera or throw an error if it fails.
        try {
            limelight3A = hardwareMap.get(Limelight3A.class, "limelight");
            limelight3A.pipelineSwitch(0);
        } catch (IllegalArgumentException e) {
            System.out.println("Warning: No Limelight found.");
        }
    }

    //start limelight camera if it is initialized
    @Override
    public void start() {
        if (limelight3A != null) limelight3A.start();
    }

    @Override
    public void loop() {
        robot.update();
        Pose2D currentPose = robot.pinpoint.getPosition();
        //robot.turret.update(currentPose);

        double leftJoyY = -gamepad1.left_stick_y;
        double leftJoyX = gamepad1.left_stick_x;
        double rightJoyX = gamepad1.right_stick_x;

        double leftJoyRadius = Math.hypot(leftJoyX, leftJoyY);
        double leftJoyAngleDegrees = Math.toDegrees(Math.atan2(leftJoyY, leftJoyX));

        YawPitchRollAngles orientation = robot.getOrientation();

        if (limelight3A != null)
            limelight3A.updateRobotOrientation(orientation.getYaw(AngleUnit.DEGREES));

        if (gamepad2.xWasPressed()) {
            robotRelativeDrive = !robotRelativeDrive;
        }

        if (gamepad1.x) {
            robot.moveTowardsRelField(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0), currentPose);
        } else {
            if (robotRelativeDrive) {
                robot.movePowerRelRobot(leftJoyY, leftJoyX, 0);
            } else {
                double forwardX = Math.cos(Math.toRadians(leftJoyAngleDegrees)) * leftJoyRadius;
                double leftY = Math.sin(Math.toRadians(leftJoyAngleDegrees)) * leftJoyRadius;
                robot.movePowerRelField(forwardX, leftY, -rightJoyX, currentPose.getHeading(AngleUnit.DEGREES));
            }
        }

        if (gamepad1.dpadUpWasPressed()) {
            robot.imu.resetYaw();
        }

        if (gamepad1.dpadLeftWasPressed()) {
            robot.launchServo.setPosition(Hardware.POLLEN_POSITION);
            robot.pollenPosition = true;
        }

        if (gamepad1.dpadRightWasPressed()) {
            robot.launchServo.setPosition(Hardware.NECTAR_POSITION);
            robot.pollenPosition = false;
        }

        ///LAUNCHER
        // If the launcher is on and the button is pressed, turn launcher off.
        //if launcher isn't on, turn launcher on.
        if (gamepad1.rightTriggerWasPressed()) {
            launcherOn = !launcherOn;
        }
        if (launcherOn) {
            robot.launcher.setVelocity(robot.overrideVelocity);
        } else {
            robot.launcher.setVelocity(0);
        }
        if (gamepad1.yWasPressed()) {
            robot.overrideVelocity += launcherVelocityIncrement; // lVI = 25
        }
        if (gamepad1.aWasPressed()) {
            robot.overrideVelocity -= launcherVelocityIncrement; //lVI = 25
        }

        ///TURRET
        // the turret moves in positive direction
        if (gamepad2.dpadRightWasPressed()) {
            turretTargetPosition += turretPositionIncrement;
        }
        // the turret moves in negative direction
        if (gamepad2.dpadLeftWasPressed()) {
            turretTargetPosition -= turretPositionIncrement;
        }

        robot.turret.turretMotor.setTargetPosition(turretTargetPosition);
        robot.turret.turretMotor.setPower(turretPower);


        ///INTAKE
        // If the intake is on and the button is pressed, turn intake off.
        //if intake isn't on, turn intake on.
        if (gamepad1.leftTriggerWasPressed()) {
            intakeOn = !intakeOn;
        }

        if (intakeOn) {
            robot.intake.setPower(0.95);
        } else {
            robot.intake.setPower(0);
        }

        //changing direction the intake spins,
        // to either collect pollen or release pollen
        if (gamepad1.bWasPressed()) {
            if (reversed) {
                robot.intake.setDirection(DcMotorSimple.Direction.FORWARD);
            } else {
                robot.intake.setDirection(DcMotorSimple.Direction.REVERSE);
            }
            reversed = !reversed;
        }

        ///TRANSFER
        //Builders want just one button, not two separate ones
        if (gamepad1.rightBumperWasPressed()) {
            if (transferState == 1) {
                transferState = 3;
                robot.transfer.moveTransfer(SHOOT_3);
            } else if (transferState == 3) {
                transferState = 1;
                robot.transfer.moveTransfer(START_1);
            }
        }


                //basically says "if at 1 and button is pressed, go to 2.
                // If not at 1 and button is pressed, go to 1"
        /*if (gamepad1.xWasPressed()) { // equal to the square buttons on new controller
            if (transferState == 1) {
                transferState = 2;
                robot.transfer.moveTransfer(CLOSE_2);
            } else {
                transferState = 1;
                robot.transfer.moveTransfer(START_1);
            }
        }
        //basically says "if at 2 and button is pressed, go to 3.
        // If not at 2 and button is pressed, go to 2"
        if (gamepad1.rightBumperWasPressed()) {
            if (transferState == 2) {
                transferState = 3;
                robot.transfer.moveTransfer(SHOOT_3);
            } else if (transferState == 3) {
                transferState = 2;
                robot.transfer.moveTransfer(CLOSE_2);
            }
        }
         */
        if (servoForPollen) {
            robot.launchServo.setPosition(0.04);
        } else {
            robot.launchServo.setPosition(0.27);
        }
        if (gamepad1.dpadDownWasPressed()) {
            servoForPollen = !servoForPollen;
        }

                // if gamepad2 right stick x is pressed, turn the turret continually in that direction (counter-clockwise or clockwise)
                // else if gamepad2 left stick is pressed, turn the turret to face that direction (relative to the field)
                // else turn the turret to face the origin of the field (0,0,0)
        double joystick2Angle = Math.toDegrees(Math.atan2(-gamepad2.right_stick_y, gamepad2.right_stick_x));
        if (gamepad2.aWasPressed()) {
            turretOverride = !turretOverride;
        }
        if (turretOverride) {
            if (Math.hypot(gamepad2.right_stick_x, gamepad2.right_stick_y) > 0.01) {
                robot.turret.turnTowardsRelRobot(joystick2Angle);
            }
        }

        telemetry.addData("JoystickAngle", "%.2f", joystick2Angle);
        //turret.turretMotor.setPower(gamepad2.right_stick_x);
        telemetry.addData("Right stick X", gamepad2.right_stick_x);
        telemetry.addData("current pose", "(%.2f, %.2f, %.2f)",
                currentPose.getX(DistanceUnit.INCH),
                currentPose.getY(DistanceUnit.INCH),
                currentPose.getHeading(AngleUnit.DEGREES));

        LLResult llResult = limelight3A != null ? limelight3A.getLatestResult() : null;
        if (llResult != null && llResult.isValid()) {
            Pose3D botPose = llResult.getBotpose_MT2();
            //double distance = getDistanceFromTag(llResult.getTa());
            //telemetry.addData("Calculated Distance", distance);
            telemetry.addData("Target X", llResult.getTx());
            telemetry.addData("Target Area", llResult.getTa());
            telemetry.addData("BotPose", botPose.toString());
        }
        telemetry.addData("pinpoint forward x", robot.pinpoint.getEncoderX());
        telemetry.addData("pinpoint forward y", robot.pinpoint.getEncoderY());
        telemetry.addData("robotRelativeDrive", robotRelativeDrive);
        telemetry.addData("Current Velocity: ", robot.overrideVelocity);
        telemetry.addData("imu Angle", Math.toDegrees(robot.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS)));
        telemetry.addData("turningPower", turningPower);
        telemetry.addData("transfer current pos", robot.transfer.transferMotor.getCurrentPosition());
        telemetry.addData("transfer target pos", robot.transfer.transferMotor.getTargetPosition());
        telemetry.addData("transfer busy", robot.transfer.transferMotor.isBusy());
        telemetry.addData("Turret Current Position", robot.turret.turretMotor.getCurrentPosition());
        telemetry.addData("Turret Target Position", turretTargetPosition);
        if (robot.pollenPosition) {
            telemetry.addLine("pollen pickup ready");
        } else {
            telemetry.addLine("nectar pickup ready");
        }
        help();
        telemetry.update();
    }
}