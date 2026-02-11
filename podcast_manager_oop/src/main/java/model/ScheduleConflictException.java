package model;

public class ScheduleConflictException extends Exception {
    public ScheduleConflictException(String message) {
        super(message);
    }

    public ScheduleConflictException(Throwable cause) {
        super("The episode schedule conflicts with an existing episode.", cause);
    }
}
