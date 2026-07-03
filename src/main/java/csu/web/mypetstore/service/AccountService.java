package csu.web.mypetstore.service;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.persistence.AccountDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    
    @Autowired
    private AccountDao accountDao;

    public Account getAccount(String username, String password) {
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(password);
        return accountDao.getAccountByUsernameAndPassword(account);
    }
    
    public Account getAccountByUsername(String username) {
        return accountDao.getAccountByUsername(username);
    }
    
    public void insertAccount(Account account) {
        accountDao.insertAccount(account);
        accountDao.insertProfile(account);
        accountDao.insertSignon(account);
    }
    
    public void updateAccount(Account account) {
        accountDao.updateAccount(account);
        accountDao.updateProfile(account);
        if (account.getPassword() != null && !account.getPassword().isEmpty()) {
            accountDao.updateSignon(account);
        }
    }
    // AccountService.java
    public List<Account> getAllAccounts() { return accountDao.getAllAccounts(); }
    public void updateAccountByAdmin(Account account) { accountDao.updateAccountByAdmin(account); }
    public void resetPassword(String username, String newPassword) { accountDao.resetPassword(username, newPassword); }
    public void updateUserStatus(String username, Integer status) { accountDao.updateUserStatus(username, status); }
}
