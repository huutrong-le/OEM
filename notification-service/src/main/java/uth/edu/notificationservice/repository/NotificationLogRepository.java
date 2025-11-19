package uth.edu.notificationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uth.edu.notificationservice.model.NotificationLog; // (Import model của bạn)

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    // Bạn không cần thêm bất cứ hàm (method) nào ở đây.
    // JpaRepository đã tự động cung cấp hàm .save() cho bạn.
}
