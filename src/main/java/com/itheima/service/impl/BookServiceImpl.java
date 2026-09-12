package com.itheima.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.domain.Book;
import com.itheima.domain.Record;
import com.itheima.domain.User;
import com.itheima.mapper.BookMapper;
import com.itheima.service.BookService;
import com.itheima.service.RecordService;
import entity.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DateFormat;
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
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        book.setBorrowTime(dateFormat.format(new Date()));
        book.setStatus("1");
        book.setPrice(b.getPrice());
        book.setUploadTime(b.getUploadTime());
        return bookMapper.editBook(book);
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
        boolean rb = "admin".equalsIgnoreCase(user.getRole()) || book.getBorrower().equals(user.getName());
        //如果是同一个人或管理员，允许归还
        if(rb){
            //将图书借阅状态修改为归还中
            book.setStatus("2");
            bookMapper.editBook(book);
        }
        return rb;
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
        Record record = this.setRecord(book);
        book.setStatus("0");
        book.setBorrower("");
        book.setBorrowTime("");
        book.setReturnTime("");
        Integer count = bookMapper.editBook(book);
        if (count == 1) {
            return recordService.addRecord(record);
        }
        return 0;
    }


}
