package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class MainController {
    
    @Autowired
    private CatalogService catalogService;
    
    @GetMapping("/mainForm")
    public ModelAndView mainForm() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("catalog/main");
        mav.addObject("categoryList", catalogService.getCategoryList());
        return mav;
    }
}
