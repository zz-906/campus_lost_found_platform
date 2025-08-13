package com.campuslostfoundplatform.repository;

import com.campuslostfoundplatform.entity.Message;
import com.campuslostfoundplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying; // <-- 确保导入这个类
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional; // <-- 确保导入这个类

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE (m.sender = :user1 AND m.receiver = :user2) OR (m.sender = :user2 AND m.receiver = :user1) ORDER BY m.sentAt ASC")
    List<Message> findConversationBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);

    long countByReceiverAndIsReadFalse(User receiver);

    /**
     * 查找所有与指定用户相关的消息（作为发送者或接收者），按发送时间降序排列
     */
    List<Message> findAllBySenderOrReceiverOrderBySentAtDesc(User sender, User receiver);

    /**
     * 计算某个接收者收到的、来自某个特定发送者的未读消息数量
     */
    long countByReceiverAndSenderAndIsReadFalse(User receiver, User sender);

    /**
     * 将来自某个特定发送者的、发送给某个接收者的所有未读消息，标记为已读
     */
    @Modifying      // <-- 这里是关键的修正：告诉JPA这是一个修改操作
    @Transactional  // <-- 推荐：确保操作在事务中执行
    @Query("UPDATE Message m SET m.isRead = true WHERE m.receiver = :receiver AND m.sender = :sender AND m.isRead = false")
    void markMessagesAsReadFromSender(@Param("receiver") User receiver, @Param("sender") User sender);
}