package csu.web.mypetstore.service;

import csu.web.mypetstore.domain.Log;
import csu.web.mypetstore.persistence.LogDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

@Service
public class LogService {
    
    @Autowired
    private LogDao logDao;
    
    public void recordLoginAction(String username, HttpServletRequest request) {
        Log log = new Log();
        log.setUsername(username);
        log.setActionType("LOGIN");
        log.setActionContent("用户登录");
        log.setIpAddress(request.getRemoteAddr());
        log.setUserAgent(request.getHeader("User-Agent"));
        log.setSessionId(request.getSession().getId());
        log.setRequestUrl(request.getRequestURI());
        log.setRequestParams(request.getQueryString());
        logDao.insertLog(log);
    }
    
    public void recordAction(String username, String actionType, String actionContent, HttpServletRequest request) {
        Log log = new Log();
        log.setUsername(username);
        log.setActionType(actionType);
        log.setActionContent(actionContent);
        log.setIpAddress(request.getRemoteAddr());
        log.setUserAgent(request.getHeader("User-Agent"));
        log.setSessionId(request.getSession().getId());
        log.setRequestUrl(request.getRequestURI());
        log.setRequestParams(request.getQueryString());
        logDao.insertLog(log);
    }
}

