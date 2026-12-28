package com.payement.wallet.Service.interfaces;

import com.payement.wallet.Entity.Notification;
import com.payement.wallet.KafkaGroup.TransactionKafkaPayload;
import org.springframework.data.domain.Page;

import java.util.List;

public interface NotificationService {
    public Page<Notification> getAllNotification(String accountNumber,int page, int size);
    public long countReadAndUnreadmessages(String accountNumber, boolean readOrUnread);
    public List<Notification> FilterNotification(String AccountNumber, boolean trueOrFalse);
    public void sendDepositNotification(TransactionKafkaPayload payLoad);
    public void sendCreditNotification(TransactionKafkaPayload payLoad);
    public void sendDebitNotification(TransactionKafkaPayload payLoad);

}
