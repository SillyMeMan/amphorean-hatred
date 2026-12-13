package net.vinh.hatred.exception;

public class ManuallyTriggeredCrashException extends RuntimeException {
    public ManuallyTriggeredCrashException(String message) {
        super(message);
    }
}
