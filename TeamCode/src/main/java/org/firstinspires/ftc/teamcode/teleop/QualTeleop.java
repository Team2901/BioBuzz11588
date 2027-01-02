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
import org.firstinspires.ftc.teamcode.hardware.Transfer;
import org.firstinspires.ftc.teamcode.hardware.TransferPosition;

import java.util.ArrayList;

@TeleOp(name = "QualTeleopV2")
public class QualTeleop extends OpMode {
    // TODO: Clean up commented variables (please)
    public Hardware robot = new Hardware();
    private Limelight3A limelight3A;
    private Transfer transfer;
    boolean reversed = false;
    //double turningPower;
    boolean launcherOn = false;
    boolean intakeOn = false;
    boolean servoForPollen = true;
    boolean turretOverride = false;
    boolean turretTestMode = false;
    boolean posClose = true;
    public int START_1 = 0; //encoder position (ticks)
    //public int CLOSE_2 = 150;
    public int SHOOT_3 = 1000; //encoder position (ticks) //no more than 1100 adjust
    //public int TRANSFER_TOLERANCE = 1;
    //public int transferState = 1;
    public int launcherVelocityIncrement = 50;
    // Turret launcher controls
    public int turretPositionIncrement = 50; // How many encoder ticks per button press
    public double turretPower = 0.35; //35% of full power
    //public boolean robotRelativeDrive = false;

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
        telemetry.addData("RT", "launcher on/off");
        telemetry.addData("LT", "intake on/off");
        telemetry.addData("LB", "reverse intake direction");
        telemetry.addData("Y(△)", "Increases launcher velocity by 25");
        telemetry.addData("A(х)", "Decreases launcher velocity by 25");
        telemetry.addData("X(□)", "makes robot move toward pos (0, 0, 0)");
        telemetry.addLine();
        telemetry.addLine("Gamepad 2");
        telemetry.addData("X(□)", "robotRelativeDrive");
        telemetry.addData("a","manual turret toggle (r joystick)");
        telemetry.addData("b","increment/debug toggle");
        telemetry.addLine("debug controls");
        telemetry.addData("Dpad Right", "increases turret pos by 25");
        telemetry.addData("Dpad Left", "decreases turret pos by 25");
    }

    @Override
    public void init() {
        robot.init(this.hardwareMap, telemetry);
        robot.genValues();

        //This helps so if the transfer is at 1501 (for example),
        // it still moves instead of shifting to 1500 first
        //robot.transfer.transferMotor.setTargetPositionTolerance(TRANSFER_TOLERANCE);
        TransferPosition START = new TransferPosition("START", START_1);
        TransferPosition SHOOT = new TransferPosition("SHOOT", SHOOT_3);
        ArrayList<TransferPosition> positions = new ArrayList<>();
        positions.add(START);
        positions.add(SHOOT);
        transfer = new Transfer(this.hardwareMap, telemetry, positions);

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

    ///DRIVEBASE
        double leftJoyY = -gamepad1.left_stick_y;
        double leftJoyX = gamepad1.left_stick_x;
        double rightJoyX = gamepad1.right_stick_x;

        YawPitchRollAngles orientation = robot.getOrientation();

        if (limelight3A != null)
            limelight3A.updateRobotOrientation(orientation.getYaw(AngleUnit.DEGREES));

        if (gamepad2.xWasPressed()) {
            robot.robotRelativeDrive = !robot.robotRelativeDrive;
        }

        if (gamepad1.x) {
            robot.moveTowardsRelField(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0), currentPose);
        } else {
            if (robot.robotRelativeDrive) {
                robot.movePowerRelRobot(leftJoyY, -leftJoyX, -rightJoyX); //robot oriented
            } else {
                robot.movePowerRelField( //field oriented
                        leftJoyY,
                        -leftJoyX,
                        -rightJoyX,
                        currentPose.getHeading(AngleUnit.DEGREES)
                );
            }
        }

        if (gamepad1.dpadUpWasPressed()) {
            robot.imu.resetYaw();
            robot.pinpoint.resetPosAndIMU();
        }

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

        //changing direction the intake spins to either collect pollen or release pollen
        if (gamepad1.leftBumperWasPressed()) {
            if (reversed) {
                robot.intake.setDirection(DcMotorSimple.Direction.FORWARD);
            } else {
                robot.intake.setDirection(DcMotorSimple.Direction.REVERSE);
            }
            reversed = !reversed;
        }

    ///LAUNCH SERVO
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
        // Have to press to turn on AND turn off (two modes can't work at same time)
        if (gamepad2.aWasPressed()) {
            turretOverride = !turretOverride;
        }
        if (gamepad2.bWasPressed()){
            turretTestMode = !turretTestMode;
        }

        double joystick2Angle = Math.toDegrees(Math.atan2(-gamepad2.right_stick_y, gamepad2.right_stick_x));

        // Starts at auto target mode (the final "else") bc both modes start at false
        // turret test mode increments turret position through ticks using dpad l & r
        // turret override uses joysticks to determine heading
        // works in the simulator!! robot testing needed
        if (turretTestMode) {
            robot.turretTargetPosition = robot.turret.turretMotor.getCurrentPosition();
            robot.turret.turretMotor.setTargetPosition(robot.turretTargetPosition);
            robot.turret.turretMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

            // the turret moves in positive direction
            if (gamepad2.dpadRightWasPressed()) {
                robot.turretTargetPosition += turretPositionIncrement;
            }
            // the turret moves in negative direction
            if (gamepad2.dpadLeftWasPressed()) {
                robot.turretTargetPosition -= turretPositionIncrement;
            }
            // Ensures turret stays within safe range
            if (robot.turretTargetPosition > 1470) {
                robot.turretTargetPosition = 1470;
            }
            if (robot.turretTargetPosition < 0) {
                robot.turretTargetPosition = 0;
            }
            robot.turret.turretMotor.setTargetPosition(robot.turretTargetPosition);
            robot.turret.turretMotor.setPower(turretPower);
        } else if (turretOverride) {
            robot.turret.turretMotor.setDirection(DcMotorSimple.Direction.FORWARD);
            robot.turret.turretMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            robot.turret.turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            if (Math.hypot(gamepad2.right_stick_x, gamepad2.right_stick_y) > 0.01) {
                robot.turret.turnTowardsRelRobot(joystick2Angle);
            }
        } else {
            robot.turret.turretMotor.setDirection(DcMotorSimple.Direction.FORWARD);
            robot.turret.turretMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            robot.turret.turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            robot.turret.update(currentPose);
        }

    ///TRANSFER
        //basically says "if at 1 and button is pressed, go to 3.
        // If not at 3 and button is pressed, go to 1"
        if(gamepad1.rightBumperWasPressed()){
            if (posClose) {
                transfer.moveToNext();
            } else { transfer.moveToPrevious(); }
            posClose = !posClose;
        }

        /*
        if (gamepad1.rightBumperWasPressed()) {
            if (transferState == 1) {
                transferState = 3;
                robot.transfer.moveTransfer(SHOOT_3);
            } else if (transferState == 3) {
                transferState = 1;
                robot.transfer.moveTransfer(START_1);
            }
        }
        */

    ///TELEMETRY
        telemetry.addData("JoystickAngle", "%.2f", joystick2Angle);
        telemetry.addData("Right stick X", gamepad2.right_stick_x);
        telemetry.addData("current pose", "(%.2f, %.2f, %.2f)",
                currentPose.getX(DistanceUnit.INCH),
                currentPose.getY(DistanceUnit.INCH),
                currentPose.getHeading(AngleUnit.DEGREES));

        LLResult llResult = limelight3A != null ? limelight3A.getLatestResult() : null;
        if (llResult != null && llResult.isValid()) {
            Pose3D botPose = llResult.getBotpose_MT2();
            //double distance = getDistanceFromTag(llResult.getTa());
            telemetry.addData("Target X", llResult.getTx());
            telemetry.addData("Target Area", llResult.getTa());
            telemetry.addData("BotPose", botPose.toString());
        }
        robot.genValues();
        help();
        telemetry.update();
    }
}