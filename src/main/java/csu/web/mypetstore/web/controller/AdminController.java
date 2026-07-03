// AdminController.java
package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AccountService accountService;

    @GetMapping("/login")
    public String loginForm() {
        return "admin/login";
    }

    @PostMapping("/login")
    public ModelAndView login(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session) {
        ModelAndView mav = new ModelAndView();
        Account account = accountService.getAccount(username, password);
        System.out.println("登录账号: " + username + ", role=" + (account != null ? account.getRole() : "null"));
        if (account == null || !"admin".equals(account.getRole())) {
            mav.setViewName("admin/login");
            mav.addObject("error", "用户名或密码错误，或非管理员账号");
            return mav;
        }
        // 同时设置admin和loginAccount，让管理员也能使用普通用户功能
        session.setAttribute("admin", account);
        session.setAttribute("loginAccount", account);
        mav.setViewName("redirect:/admin/index");
        return mav;
    }



    @GetMapping("/index")
    public String index() {
        return "admin/index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("admin");
        session.removeAttribute("loginAccount");
        return "redirect:/admin/login";
    }

    // AdminUserController.java
    @Controller
    @RequestMapping("/admin/user")
    public class AdminUserController {

        @Autowired
        private AccountService accountService;

        @GetMapping("/list")
        public String listUsers(Model model) {
            model.addAttribute("users", accountService.getAllAccounts());
            return "admin/userList";
        }

        @GetMapping("/edit")
        public String editUser(@RequestParam String username, Model model) {
            Account account = accountService.getAccountByUsername(username);
            model.addAttribute("account", account);
            return "admin/editUser";
        }

        @PostMapping("/update")
        public String updateUser(Account account, HttpSession session) {
            System.out.println("Updating user: " + account.getUsername());
            Account currentAdmin = (Account) session.getAttribute("admin");
            System.out.println("Current admin in session: " + (currentAdmin != null ? currentAdmin.getUsername() : "null"));
            
            accountService.updateAccountByAdmin(account);
            
            // 如果更新的是当前登录的管理员，需要刷新session中的admin对象
            if (currentAdmin != null && currentAdmin.getUsername().equals(account.getUsername())) {
                Account updatedAdmin = accountService.getAccountByUsername(account.getUsername());
                session.setAttribute("admin", updatedAdmin);
                session.setAttribute("loginAccount", updatedAdmin);
                System.out.println("Refreshed admin in session");
            }
            
            return "redirect:/admin/user/list";
        }

        @GetMapping("/resetPwd")
        public String resetPassword(@RequestParam String username, HttpSession session) {
            System.out.println("Resetting password for user: " + username);
            Account currentAdmin = (Account) session.getAttribute("admin");
            System.out.println("Current admin: " + (currentAdmin != null ? currentAdmin.getUsername() : "null"));
            
            accountService.resetPassword(username, "123456"); // 默认密码
            return "redirect:/admin/user/list";
        }

        @GetMapping("/toggleUserStatus")
        public String toggleUserStatus(@RequestParam String username, @RequestParam Integer currentStatus, HttpSession session) {
            System.out.println("Toggling status for user: " + username + ", current status: " + currentStatus);
            Account currentAdmin = (Account) session.getAttribute("admin");
            System.out.println("Current admin: " + (currentAdmin != null ? currentAdmin.getUsername() : "null"));
            
            Integer newStatus = (currentStatus != null && currentStatus == 1) ? 0 : 1;
            accountService.updateUserStatus(username, newStatus);
            return "redirect:/admin/user/list";
        }
    }
}