package uth.edu.notificationservice.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

import uth.edu.notificationservice.model.NotificationLog;
import uth.edu.notificationservice.repository.NotificationLogRepository;
import uth.edu.notificationservice.service.EmailService;

@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final EmailService emailService;
    private final NotificationLogRepository logRepository;

    // (1) Định nghĩa một "Hàng đợi" (Queue)
    // (Chúng ta sẽ bảo các service khác gửi vào queue tên là 'notificationQueue')
    public static final String QUEUE_NAME = "notificationQueue";

    // (2) Tạo một "Yêu cầu Thông báo" DTO
    // (LỚP NÀY CẦN ĐƯỢC COPY SANG CÁC SERVICE KHÁC)
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotificationRequest {
        private String toEmail;
        private String subject;
        private String body;
    }

    // (3) HÀM LẮNG NGHE
    @RabbitListener(queues = QUEUE_NAME)
    public void handleNotification(NotificationRequest request) {
        System.out.println("Received notification request: " + request.getSubject());

        NotificationLog log = new NotificationLog();
        log.setRecipient(request.getToEmail());
        log.setSubject(request.getSubject());
        log.setBody(request.getBody());
        log.setSentAt(LocalDateTime.now());

        try {
            // (4) Gửi email
            emailService.sendSimpleEmail(
                    request.getToEmail(),
                    request.getSubject(),
                    request.getBody()
            );
            log.setStatus("SENT");

        } catch (Exception e) {
            log.setStatus("FAILED: " + e.getMessage());
        } finally {
            // (5) Lưu log (dù thành công hay thất bại)
            logRepository.save(log);
        }
    }
}
