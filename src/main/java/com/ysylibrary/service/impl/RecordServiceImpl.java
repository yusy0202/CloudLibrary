package com.ysylibrary.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ysylibrary.domain.Record;
import com.ysylibrary.domain.User;
import com.ysylibrary.mapper.RecordMapper;
import com.ysylibrary.service.RecordService;
import entity.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RecordServiceImpl implements RecordService {
    //注入新增的对象
    @Autowired(required = false)
    private RecordMapper recordMapper;

    @Override
    public Integer addRecord(Record record) {
        return recordMapper.addRecord(record);
    }

    /**
     * 查询借阅记录
     * @param record：借阅记录查询条件
     * @param user：当前登录的用户
     * @param pageNum：当前分页页码
     * @param pageSize：每页显示的大小
     * @return
     */
    @Override
    public PageResult searchRecords(Record record, User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        //如果不是管理员，则查询条件中的借阅人设置为当前登录的用户
        if (!"ADMIN".equals(user.getRole())){
            record.setBorrower(user.getName());
        }
        Page<Record> page = recordMapper.searchRecords(record);
        return new PageResult(page.getTotal(),page.getResult());
    }

}