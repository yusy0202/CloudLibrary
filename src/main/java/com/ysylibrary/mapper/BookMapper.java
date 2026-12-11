package com.ysylibrary.mapper;

import com.github.pagehelper.Page;
import com.ysylibrary.domain.Book;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface BookMapper {

    @Select("SELECT * FROM book where book_status !='3' order by book_uploadtime DESC")
    @Results(id = "bookMap",value = {
            //id字段默认为false，表示不是主键
            //column表示数据库表字段，property表示实体类属性名。
            @Result(id = true,column = "book_id",property = "id"),
            @Result(column = "book_name",property = "name"),
            @Result(column = "book_isbn",property = "isbn"),
            @Result(column = "book_press",property = "press"),
            @Result(column = "book_author",property = "author"),
            @Result(column = "book_pagination",property = "pagination"),
            @Result(column = "book_price",property = "price"),
            @Result(column = "book_uploadtime",property = "uploadTime"),
            @Result(column = "book_status",property = "status"),
            @Result(column = "book_borrower",property = "borrower"),
            @Result(column = "book_borrowtime",property = "borrowTime"),
            @Result(column = "book_returntime",property = "returnTime")
    })
    Page<Book> selectNewBooks();

    @Select("SELECT * FROM book where book_id=#{id}")
    @ResultMap("bookMap")
    //根据id查询图书信息
    Book findById(String id);

    @Select({"<script>" +
            "SELECT * FROM book " +
            "where book_status !='3'" +
            "<if test=\"name != null\"> AND  book_name  like  CONCAT('%',#{name},'%')</if>" +
            "<if test=\"press != null\"> AND book_press like  CONCAT('%', #{press},'%') </if>" +
            "<if test=\"author != null\"> AND book_author like  CONCAT('%', #{author},'%')</if>" +
            "order by book_borrowtime" +
            "</script>"
    })
    @ResultMap("bookMap")
    //分页查询图书
    Page<Book> searchBooks(Book book);
    //新增图书
    Integer addBook(Book book);
    Integer editBook(Book book);

    /**
     * 借阅：状态机 0在架 -> 1已借出。
     * 把状态前置条件写进 WHERE，由数据库保证只允许从"在架"流转，
     * 返回值为受影响行数，为 0 说明该书已被他人借走或已下架，用于并发控制。
     * 应归还时间(book_returntime)由借阅表单传入，必须一并写入，否则列表页该列为空。
     */
    @Update("UPDATE book SET book_status = '1', book_borrower = #{borrower}, " +
            "book_borrowtime = #{borrowTime}, book_returntime = #{returnTime} " +
            "WHERE book_id = #{id} AND book_status = '0'")
    int borrowIfAvailable(@Param("id") String id,
                          @Param("borrower") String borrower,
                          @Param("borrowTime") String borrowTime,
                          @Param("returnTime") String returnTime);

    /**
     * 申请归还：状态机 1已借出 -> 2归还中，仅"已借出"状态可申请归还。
     */
    @Update("UPDATE book SET book_status = '2' WHERE book_id = #{id} AND book_status = '1'")
    int applyReturnIfBorrowed(@Param("id") String id);

    /**
     * 确认归还：状态机 2归还中 -> 0在架，仅"归还中"状态可确认，防止越级流转。
     */
    @Update("UPDATE book SET book_status = '0', book_borrower = '', book_borrowtime = '', book_returntime = '' " +
            "WHERE book_id = #{id} AND book_status = '2'")
    int confirmReturnIfReturning(@Param("id") String id);

    @Select({"<script>" +
            "SELECT * FROM book " +
            "WHERE (book_status = '1' OR book_status = '2')" +
            "<if test=\"borrower != null\"> AND book_borrower = #{borrower}</if>" +
            "<if test=\"name != null\"> AND book_name LIKE CONCAT('%', #{name}, '%')</if>" +
            "<if test=\"press != null\"> AND book_press LIKE CONCAT('%', #{press}, '%')</if>" +
            "<if test=\"author != null\"> AND book_author LIKE CONCAT('%', #{author}, '%')</if>" +
            " ORDER BY book_borrowtime" +
            "</script>"})
    @ResultMap("bookMap")
    Page<Book> searchBorrowed(Book book);

}
