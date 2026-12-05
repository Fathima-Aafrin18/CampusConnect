package com.campusconnect.CampusConnect.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SmtpConfigurationStatus implements ApplicationRunner {
    private static final Logger log=LoggerFactory.getLogger(SmtpConfigurationStatus.class);
    private final boolean enabled;
    private final String host;
    public SmtpConfigurationStatus(@Value("${campusconnect.smtp.enabled:false}") boolean enabled,@Value("${spring.mail.host:}") String host){this.enabled=enabled;this.host=host;}
    @Override public void run(ApplicationArguments args){if(!enabled||host.isBlank())log.warn("SMTP is not configured; in-app notifications will work, but email delivery is disabled");}
}
