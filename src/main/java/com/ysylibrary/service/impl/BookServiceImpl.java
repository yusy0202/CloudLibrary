package com.ysylibrary.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ysylibrary.domain.Book;
import com.ysylibrary.domain.Record;
import com.ysylibrary.domain.User;
import com.ysylibrary.mapper.BookMapper;
import com.ysylibrary.service.BookService;
import com.ysylibrary.service.RecordService;
import entity.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
@Transactional
public class BookServiceImpl implements BookService {
    @Autowired
    private BookMapper bookMapper;

    @Override
    public PageResult selectNewBooks(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Page<Book> page=bookMapper.selectNewBooks();
        return new PageResult(page.getTotal(),page.getResult());
    }

    public Book findById(String id) {
        return bookMapper.findById(id);
    }

    @Override
    public Integer borrowBook(Book book) {
        // 检查图书id是否有效
        if (book.getId() == null) {
            return 0;
        }
        Book b = this.findById(book.getId() + "");
        // 检查图书是否存在
        if (b == null) {
            return 0;
        }
        String borrowTime = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        // 条件更新：只有当前状态为"0在架"时才更新成功，返回值即受影响行数
        int affected = bookMapper.borrowIfAvailable(
                book.getId() + "", book.getBorrower(), borrowTime, book.getReturnTime());
        if (affected == 0) {
            // 影响行数为0：状态已不是"在架"，说明已被他人借走或已下架
            return -1;
        }
        book.setBorrowTime(borrowTime);
        book.setStatus("1");
        return affected;
    }

    @Override
    public PageResult search(Book book, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Page<Book> page=bookMapper.searchBooks(book);
        return new PageResult(page.getTotal(),page.getResult());
    }

    public Integer addBook(Book book) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        book.setUploadTime(sdf.format(new Date()));
        book.setStatus("0");
        book.setBorrower(null);
        book.setBorrowTime(null);
        book.setReturnTime(null);
        return bookMapper.addBook(book);
    }

    public Integer editBook(Book book) {
        return bookMapper.editBook(book);
    }

    @Override
    public PageResult searchBorrowed(Book book, User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        // 管理员查看所有借阅记录，普通用户只能查看自己的
        if (!"admin".equalsIgnoreCase(user.getRole())) {
            book.setBorrower(user.getName());
        }
        Page<Book> page=bookMapper.searchBorrowed(book);
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 归还图书
     * @param id 归还的图书的id
     * @param user 归还的人员，也就是当前图书的借阅者
    */
    @Override
    public boolean returnBook(String id,User user) {
        //根据图书id查询出图书的完整信息
        Book book = this.findById(id);
        if (book == null) {
           return false;
        }
        //管理员可以归还任何图书，普通用户只能归还自己借阅的图书
        boolean rb = "admin".equalsIgnoreCase(user.getRole()) || user.getName().equals(book.getBorrower());
        //如果是同一个人或管理员，允许归还
        if(!rb){
            return false;
        }
        // 条件更新：仅"1已借出"状态可申请归还，避免已归还/未借出的书被越级流转
        return bookMapper.applyReturnIfBorrowed(id) == 1;
    }
    @Autowired
    private RecordService recordService;

    private Record setRecord(Book book) {
        Record record = new Record();
        record.setBookname(book.getName());
        record.setBookisbn(book.getIsbn());
        record.setBorrower(book.getBorrower());
        record.setBorrowTime(book.getBorrowTime());
        record.setRemandTime(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        return record;
    }

    @Override
    public Integer returnConfirm(String id) {
        Book book = this.findById(id);
        if (book == null) {
            return 0;
        }
        // 归还时间取自更新前的借阅信息
        Record record = this.setRecord(book);
        // 条件更新：仅"2归还中"状态可确认归还，防止越级流转
        if (bookMapper.confirmReturnIfReturning(id) != 1) {
            return 0;
        }
        // 状态更新与借阅记录写入在同一事务内，记录写失败则抛异常整体回滚
        if (recordService.addRecord(record) != 1) {
            throw new RuntimeException("借阅记录写入失败，事务已回滚");
        }
        return 1;
    }


}
