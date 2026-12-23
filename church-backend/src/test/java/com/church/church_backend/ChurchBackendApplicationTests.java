package com.church.church_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.church.church_backend.service.EmailService;
import com.church.church_backend.service.PushNotificationService;

@SpringBootTest
class ChurchBackendApplicationTests {

    @MockitoBean
    private EmailService emailService;

    @MockitoBean
    private PushNotificationService pushNotificationService;

    @Test
    void contextLoads() {
    }

}
