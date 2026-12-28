package edu.wtn.auth;


import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AccountInsert {
    @PersistenceContext private EntityManager entities;
    @Transactional
    public Account insert(Account account) {
        entities.persist(account);
        entities.flush();
        return account;
    }
}
