package com.ysylibrary.controller;

import com.ysylibrary.domain.Record;
import com.ysylibrary.domain.User;
import com.ysylibrary.service.RecordService;
import entity.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/record")
public class RecordController {
    @Autowired
    private RecordService recordService;

    /**
     * 分页查询借阅记录
     * @param record 查询条件
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     */
    @RequestMapping("/searchRecords")
    public ModelAndView searchRecords(Record record,
                                      @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                      @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                      HttpServletRequest request) {
        if (pageNum == null) {
            pageNum = 1;
        }
        if (pageSize == null) {
            pageSize = 10;
        }
        // 获取当前登录用户
        User user = (User) request.getSession().getAttribute("USER_SESSION");
        // 查询借阅记录
        PageResult pageResult = recordService.searchRecords(record, user, pageNum, pageSize);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("record");
        modelAndView.addObject("pageResult", pageResult);
        // 查询参数回显
        modelAndView.addObject("search", record);
        // 当前页码回传，供分页插件使用
        modelAndView.addObject("pageNum", pageNum);
        // 当前请求路径，供分页插件页码变化时跳转
        modelAndView.addObject("gourl", request.getRequestURI());
        return modelAndView;
    }
}
