package com.cleaning.app;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final TwilioProperties twilioProperties;
    private final List<NotificationLog> notifications = new ArrayList<>();

    public NotificationService(TwilioProperties twilioProperties) {
        this.twilioProperties = twilioProperties;
    }

    public void notifyAll(List<Housemate> housemates, String message) {
        housemates.forEach(housemate -> send(housemate, message));
    }

    public void send(Housemate housemate, String message) {
        boolean smsSent = false;
        if (twilioProperties.configured()) {
            Twilio.init(twilioProperties.accountSid(), twilioProperties.authToken());
            Message.creator(
                    new PhoneNumber(housemate.phone()),
                    new PhoneNumber(twilioProperties.fromNumber()),
                    message
            ).create();
            smsSent = true;
        } else {
            log.info("SMS demo mode for {}: {}", housemate.phone(), message);
        }
        notifications.add(0, new NotificationLog(LocalDateTime.now(), housemate.name(), message, smsSent));
    }

    public List<NotificationLog> recent() {
        return Collections.unmodifiableList(notifications);
    }
}
