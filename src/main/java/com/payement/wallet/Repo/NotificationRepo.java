package com.payement.wallet.Repo;

import com.payement.wallet.Entity.Account;
import com.payement.wallet.Entity.Notification;
import com.payement.wallet.Entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepo extends JpaRepository<Notification,Long> {
   
    List<Notification> findByAccount(Account account);
    List<Notification> findByAccountAndIsViewed(Account account, boolean trueOrFalse);
    long countByAccountAndIsViewed(Account account, boolean falseOrTrue);
    Page<Notification> findByAccount(Account account, Pageable pageable);
}
