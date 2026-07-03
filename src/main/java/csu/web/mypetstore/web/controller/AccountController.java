package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.CartService;
import csu.web.mypetstore.service.CatalogService;
import csu.web.mypetstore.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;

@Controller
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private CatalogService catalogService;
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private LogService logService;
    
    @GetMapping("/signonForm")
    public ModelAndView signonForm() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("account/signon");
        return mav;
    }
    
    @PostMapping("/signon")
    public ModelAndView signon(@RequestParam String username,
                              @RequestParam String password,
                              @RequestParam(required = false) String captcha,
                              HttpSession session,
                              HttpServletRequest request) {
        ModelAndView mav = new ModelAndView();
        
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null || captcha == null || !sessionCaptcha.equalsIgnoreCase(captcha.trim())) {
            mav.setViewName("account/signon");
            mav.addObject("errorMessage", "验证码错误");
            return mav;
        }
        session.removeAttribute("captcha");
        
        Account loginAccount = accountService.getAccount(username, password);
        if (loginAccount == null) {
            mav.setViewName("account/signon");
            mav.addObject("errorMessage", "用户名或密码错误");
            return mav;
        }
        
        Cart userCart = cartService.loadCartFromDatabase(loginAccount.getUsername());
        
        Cart tempCart = (Cart) session.getAttribute("cart");
        if (tempCart != null && tempCart.getNumberOfItems() > 0) {
            for (CartItem tempItem : tempCart.getCartItemList()) {
                userCart.addItem(tempItem.getItem(), tempItem.isInStock());
                userCart.setQuantityByItemId(
                    tempItem.getItem().getItemId(),
                    userCart.containsItemId(tempItem.getItem().getItemId()) ? 
                        userCart.getCartItemById(tempItem.getItem().getItemId()).getQuantity() : 
                        tempItem.getQuantity()
                );
            }
            cartService.saveCartToDatabase(loginAccount.getUsername(), userCart);
        }
        
        session.setAttribute("cart", userCart);
        session.setAttribute("loginAccount", loginAccount);
        
        logService.recordLoginAction(loginAccount.getUsername(), request);
        
        if (loginAccount.isListOption()) {
            List<Product> myList = catalogService.getProductListByCategory(loginAccount.getFavouriteCategoryId());
            session.setAttribute("myList", myList);
        }
        
        String redirectUrl = (String) session.getAttribute("redirectAfterLogin");
        if (redirectUrl != null) {
            session.removeAttribute("redirectAfterLogin");
            mav.setViewName("redirect:" + redirectUrl);
        } else {
            mav.setViewName("redirect:/mainForm");
        }
        
        return mav;
    }
    
    @GetMapping("/registerForm")
    public ModelAndView registerForm() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("account/registerForm");
        return mav;
    }
    
    @PostMapping("/register")
    public ModelAndView register(@ModelAttribute Account account) {
        ModelAndView mav = new ModelAndView();
        accountService.insertAccount(account);
        mav.setViewName("redirect:/signonForm");
        return mav;
    }
    
    @GetMapping("/myAccount")
    public ModelAndView myAccount(HttpSession session) {
        ModelAndView mav = new ModelAndView();
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            mav.setViewName("redirect:/signonForm");
            return mav;
        }
        mav.setViewName("account/myAccount");
        mav.addObject("account", loginAccount);
        return mav;
    }
    
    @PostMapping("/updateAccount")
    public ModelAndView updateAccount(@ModelAttribute Account account, HttpSession session) {
        // 更新ACCOUNT表
        accountService.updateAccount(account);
        
        // 重新从数据库加载完整的账户信息
        Account updatedAccount = accountService.getAccountByUsername(account.getUsername());
        
        session.setAttribute("loginAccount", updatedAccount);
        
        ModelAndView mav = new ModelAndView();
        mav.setViewName("redirect:/myAccount");
        return mav;
    }
    
    @GetMapping("/signout")
    public ModelAndView signout(HttpSession session) {
        session.removeAttribute("loginAccount");
        session.removeAttribute("admin");
        session.invalidate();
        ModelAndView mav = new ModelAndView();
        mav.setViewName("redirect:/mainForm");
        return mav;
    }
    
    @GetMapping("/changeUsernameForm")
    public ModelAndView changeUsernameForm(HttpSession session) {
        ModelAndView mav = new ModelAndView();
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            mav.setViewName("redirect:/signonForm");
            return mav;
        }
        mav.setViewName("account/changeUsername");
        mav.addObject("account", loginAccount);
        return mav;
    }
    
    @PostMapping("/changeUsername")
    public ModelAndView changeUsername(@RequestParam String newUsername, HttpSession session) {
        ModelAndView mav = new ModelAndView();
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        
        if (loginAccount == null) {
            mav.setViewName("redirect:/signonForm");
            return mav;
        }
        
        // 检查新用户名是否为空
        if (newUsername == null || newUsername.trim().isEmpty()) {
            mav.setViewName("account/changeUsername");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "用户名不能为空");
            return mav;
        }
        
        // 检查新用户名长度
        if (newUsername.length() < 3 || newUsername.length() > 20) {
            mav.setViewName("account/changeUsername");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "用户名长度必须在3-20个字符之间");
            return mav;
        }
        
        // 检查新用户名是否与旧用户名相同
        if (newUsername.equals(loginAccount.getUsername())) {
            mav.setViewName("account/changeUsername");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "新用户名不能与当前用户名相同");
            return mav;
        }
        
        // 检查用户名是否已被使用
        Account existingAccount = accountService.getAccountByUsername(newUsername);
        if (existingAccount != null) {
            mav.setViewName("account/changeUsername");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "该用户名已被使用");
            return mav;
        }
        
        // 检查是否在一天内已经修改过用户名
        String lastChangeDate = (String) session.getAttribute("lastUsernameChangeDate");
        String today = LocalDate.now().toString();
        if (today.equals(lastChangeDate)) {
            mav.setViewName("account/changeUsername");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "您今天已经修改过用户名，请明天再试");
            return mav;
        }
        
        // 保存旧用户名用于日志
        String oldUsername = loginAccount.getUsername();
        
        // 更新用户名
        loginAccount.setUsername(newUsername.trim());
        accountService.updateAccount(loginAccount);
        
        // 记录最后修改日期
        session.setAttribute("lastUsernameChangeDate", today);
        
        // 更新session中的账户信息
        session.setAttribute("loginAccount", loginAccount);
        
        // 记录日志
        logService.recordAction(oldUsername, "CHANGE_USERNAME", 
            "修改用户名：" + oldUsername + " -> " + newUsername, null);
        
        mav.setViewName("account/changeUsername");
        mav.addObject("account", loginAccount);
        mav.addObject("successMessage", "用户名修改成功！");
        return mav;
    }
    
    @GetMapping("/changePasswordForm")
    public ModelAndView changePasswordForm(HttpSession session) {
        ModelAndView mav = new ModelAndView();
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            mav.setViewName("redirect:/signonForm");
            return mav;
        }
        mav.setViewName("account/changePassword");
        mav.addObject("account", loginAccount);
        return mav;
    }
    
    @PostMapping("/changePassword")
    public ModelAndView changePassword(@RequestParam String oldPassword,
                                      @RequestParam String newPassword,
                                      @RequestParam String confirmPassword,
                                      @RequestParam String captcha,
                                      HttpSession session) {
        ModelAndView mav = new ModelAndView();
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        
        if (loginAccount == null) {
            mav.setViewName("redirect:/signonForm");
            return mav;
        }
        
        // 验证验证码
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null || captcha == null || !sessionCaptcha.equalsIgnoreCase(captcha.trim())) {
            mav.setViewName("account/changePassword");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "验证码错误");
            return mav;
        }
        session.removeAttribute("captcha");
        
        // 验证旧密码
        if (!oldPassword.equals(loginAccount.getPassword())) {
            mav.setViewName("account/changePassword");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "旧密码错误");
            return mav;
        }
        
        // 验证新密码长度
        if (newPassword.length() < 6) {
            mav.setViewName("account/changePassword");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "新密码长度至少为6个字符");
            return mav;
        }
        
        // 验证两次输入的新密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            mav.setViewName("account/changePassword");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "两次输入的新密码不一致");
            return mav;
        }
        
        // 验证新密码是否与旧密码相同
        if (newPassword.equals(oldPassword)) {
            mav.setViewName("account/changePassword");
            mav.addObject("account", loginAccount);
            mav.addObject("errorMessage", "新密码不能与旧密码相同");
            return mav;
        }
        
        // 更新密码
        loginAccount.setPassword(newPassword);
        accountService.updateAccount(loginAccount);
        
        // 更新session中的账户信息
        session.setAttribute("loginAccount", loginAccount);
        
        // 记录日志
        logService.recordAction(loginAccount.getUsername(), "CHANGE_PASSWORD", 
            "修改密码", null);
        
        mav.setViewName("account/changePassword");
        mav.addObject("account", loginAccount);
        mav.addObject("successMessage", "密码修改成功！");
        return mav;
    }
}


