package app.util;

import app.exception.InvalidUserActionException;

public enum UserStatus {

    ACTIVE,
    INACTIVE;

    public static UserStatus fromAction(String action) {

        if (action == null || action.isBlank()) {
            throw new InvalidUserActionException(
                    "Action is required. Allowed values are BLOCK and UNBLOCK"
            );
        }

        return switch (action.trim().toUpperCase()) {
            case "BLOCK" -> INACTIVE;
            case "UNBLOCK" -> ACTIVE;
            default -> throw new InvalidUserActionException(
                    "Invalid action. Allowed values are BLOCK and UNBLOCK"
            );
        };
    }
}
