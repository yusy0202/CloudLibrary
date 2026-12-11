package com.ysylibrary.domain;

import java.io.Serializable;

public class Record implements Serializable {
    //图书借阅id
    private Integer id;
    //图书借阅名称
    private String bookname;
    //图书的ISBN
    private String bookisbn;
    //图书借阅人
    private String borrower;
    //图书借阅时间
    private String borrowTime;
    //图书归还时间
    private String remandTime;

    public Record() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBookname() {
        return bookname;
    }

    public void setBookname(String bookname) {
        this.bookname = bookname;
    }

    public String getBookisbn() {
        return bookisbn;
    }

    public void setBookisbn(String bookisbn) {
        this.bookisbn = bookisbn;
    }

    public String getBorrower() {
        return borrower;
    }

    public void setBorrower(String borrower) {
        this.borrower = borrower;
    }

    public String getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(String borrowTime) {
        this.borrowTime = borrowTime;
    }

    public String getRemandTime() {
        return remandTime;
    }

    public void setRemandTime(String remandTime) {
        this.remandTime = remandTime;
    }

    @Override
    public String toString() {
        return "Record{" +
                "id=" + id +
                ", bookName='" + bookname + '\'' +
                ", bookIsbn='" + bookisbn + '\'' +
                ", borrower='" + borrower + '\'' +
                ", borrowTime='" + borrowTime + '\'' +
                ", remandTime='" + remandTime + '\'' +
                '}';
    }
}
