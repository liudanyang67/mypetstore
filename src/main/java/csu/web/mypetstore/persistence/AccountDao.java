package csu.web.mypetstore.persistence;

import csu.web.mypetstore.domain.Account;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AccountDao {
    Account getAccountByUsername(@Param("username")String username);

    Account getAccountByUsernameAndPassword(Account account);

    void insertAccount(Account account);

    void insertProfile(Account account);

    void insertSignon(Account account);

    void updateAccount(Account account);

    void updateProfile(Account account);

    void updateSignon(Account account);

    // AccountDao.java
    List<Account> getAllAccounts();
    void updateAccountByAdmin(Account account);  // 允许管理员修改非密码字段
    void resetPassword(@Param("username") String username, @Param("newPassword") String newPassword);
    void updateUserStatus(@Param("username") String username, @Param("status") Integer status);
}
