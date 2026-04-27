package com.cleaning.app;

import java.time.LocalDateTime;

public record NotificationLog(
        LocalDateTime sentAt,
        String recipient,
        String message,
        boolean smsSent
) {
}
