//借阅窗口中时间标签的内容改变时执行
function cg() {
    $("#savemsg").prop("disabled", false);
    var rt = $("#time").val().split("-");
    var ny = new Date().getFullYear();
    var nm = new Date().getMonth() + 1;
    var nd = new Date().getDate();
    // 空值容错，防止日期未选择报错
    if(rt.length < 3){
        alert("请选择合法日期");
        $("#savemsg").prop("disabled", true);
        return;
    }
    // 字符串转数字，避免字符串比较出错
    let rYear = parseInt(rt[0]);
    let rMonth = parseInt(rt[1]);
    let rDay = parseInt(rt[2]);

    if (rYear < ny) {
        alert("日期不能早于今天")
        $("#savemsg").prop("disabled", true);
    } else if (rYear == ny) {
        if (rMonth < nm) {
            alert("日期不能早于今天")
            $("#savemsg").prop("disabled", true);
        } else if (rMonth == nm) {
            if (rDay < nd) {
                alert("日期不能早于今天")
                $("#savemsg").prop("disabled", true);
            } else {
                $("#savemsg").prop("disabled", false);
            }
        }
    }
}

//点击借阅图书时执行
function borrow() {
    var url = getProjectPath()+ "/book/borrowBook";
    $.ajax({
        url: url,
        type: 'POST',
        data: $("#borrowBook").serialize(),
        dataType: 'json',
        success: function (response) {
            alert(response.message);
            if (response.success == true) {
                window.location.href = getProjectPath()+"/book/search";
            }
        },
        error: function (xhr, textStatus, errorThrown) {
            if (xhr.responseText && xhr.responseText.indexOf('login') >= 0) {
                alert('登录已过期，请重新登录！');
                window.location.href = getProjectPath() + '/admin/login.jsp';
            } else {
                var detail = xhr.responseText || '(无响应内容)';
                // 截取前500字符，避免HTML页面太长
                if (detail.length > 500) detail = detail.substring(0, 500) + '...';
                alert('请求失败: HTTP ' + xhr.status + ' ' + textStatus + '\nURL: ' + url + '\n响应:\n' + detail);
            }
        }
    });
}

//重置添加和编辑窗口中输入框的内容
function resetFrom() {
    $("#aoe").prop("disabled",true)
    var $vals=$("#addOrEditBook input");
    $vals.each(function(){
        $(this).attr("style","").val("")
    });
}
//重置添加和编辑窗口中输入框的样式
function resetStyle() {
    $("#aoe").prop("disabled",false)
    var $vals=$("#addOrEditBook input");
    $vals.each(function(){
        $(this).attr("style","")
    });
}

//重置新增图书窗口中输入框的内容
function resetAddForm() {
    var $vals=$("#addBookForm input");
    $vals.each(function(){
        $(this).attr("style","").val("")
    });
}

//新增图书提交
function addBookSubmit() {
    var url = getProjectPath()+"/book/addBook";
    $.ajax({
        url: url,
        type: "POST",
        data: $("#addBookForm").serialize(),
        success: function (response) {
            if(response.success == true){
                alert(response.message);
                $("#addBookModal").modal("hide");
                window.location.href = getProjectPath()+"/book/search";
            } else {
                alert(response.message);
            }
        },
        error: function (xhr, textStatus, errorThrown) {
            if(xhr.responseText && xhr.responseText.indexOf("login") >= 0){
                alert("登录已过期，请重新登录！");
                window.location.href = getProjectPath()+"/admin/login.jsp";
            } else {
                alert("请求失败：" + textStatus);
            }
        }
    });
}

//检查新增图书窗口中，图书信息填写是否完整
function checkAddVal(){
    var $inputs=$("#addBookTab input")
    var count=0;
    $inputs.each(function () {
        if($(this).val()==''||$(this).val()=="不能为空！"){
            count+=1;
        }
    })
    if(count==0){
        $("#addBookBtn").prop("disabled",false)
    }
}

//查询id对应的图书信息，并将图书信息回显到编辑或借阅的窗口中
function findBookById(id,doname) {
    // 先清空表单旧数据，防止上一次编辑的数据残留
    if(doname=='edit'){
        var $editInputs=$("#addOrEditBook input");
        $editInputs.each(function(){
            $(this).attr("style","").val("")
        });
        $("#ebstatus").val("0");
        $("#aoe").prop("disabled",false)
    }
    if(doname=='borrow'){
        $("#savemsg").prop("disabled",true)
        $("#time").val("");
        $("#bid").val("");
        $("#bname").val("");
        $("#bisbn").val("");
        $("#bpress").val("");
        $("#bauthor").val("");
        $("#bpagination").val("");
    }
    var url = getProjectPath()+"/book/findById?id=" + id;
    $.ajax({
        url: url,
        type: 'GET',
        dataType: 'json',
        cache: false,
        success: function (response) {
            //如果是编辑图书，将获取的图书信息回显到编辑的窗口中
            if(doname=='edit'){
                $("#ebid").val(response.data.id);
                $("#ebname").val(response.data.name);
                $("#ebisbn").val(response.data.isbn);
                $("#ebpress").val(response.data.press);
                $("#ebauthor").val(response.data.author);
                $("#ebpagination").val(response.data.pagination);
                $("#ebprice").val(response.data.price);
                $("#ebstatus").val(response.data.status);
            }
            //如果是借阅图书，将获取的图书信息回显到借阅的窗口中
            if(doname=='borrow'){
                $("#savemsg").prop("disabled",true)
                $("#time").val("");
                $("#bid").val(response.data.id);
                $("#bname").val(response.data.name);
                $("#bisbn").val(response.data.isbn);
                $("#bpress").val(response.data.press);
                $("#bauthor").val(response.data.author);
                $("#bpagination").val(response.data.pagination);
            }
        },
        error: function (xhr, textStatus, errorThrown) {
            var detail = xhr.responseText || '(无响应内容)';
            if (detail.length > 300) detail = detail.substring(0, 300) + '...';
            alert('查询图书失败: HTTP ' + xhr.status + ' ' + textStatus + '\nURL: ' + url + '\n' + detail);
        }
    });
}

//点击添加或编辑的窗口的确定按钮时，提交图书信息
function addOrEdit() {
    //获取表单中图书id的内容
    var ebid = $("#ebid").val();
    //如果表单中有图书id的内容，说明本次为编辑操作
    if (ebid > 0) {
        var url = getProjectPath()+"/book/editBook";
        $.ajax({
            url: url,
            type: "POST",
            data: $("#addOrEditBook").serialize(),
            dataType: "json",
            success: function (response) {
                alert(response.message);
                if (response.success == true) {
                    window.location.href = getProjectPath()+"/book/search";
                }
            },
            error: function (xhr, textStatus, errorThrown) {
                if (xhr.responseText && xhr.responseText.indexOf('login') >= 0) {
                    alert('登录已过期，请重新登录！');
                    window.location.href = getProjectPath() + '/admin/login.jsp';
                } else {
                    var detail = xhr.responseText || '(无响应内容)';
                    if (detail.length > 300) detail = detail.substring(0, 300) + '...';
                    alert('编辑失败: HTTP ' + xhr.status + ' ' + textStatus + '\n' + detail);
                }
            }
        });
    }
    //========= 新增图书 ==========
    else {
        var url = getProjectPath()+"/book/addBook";
        $.ajax({
            url: url,
            type: "POST",
            data: $("#addOrEditBook").serialize(),
            dataType: "json",
            success: function (response) {
                alert(response.message);
                if (response.success == true) {
                    $("#addOrEditModal").modal("hide");
                    window.location.href = getProjectPath()+"/book/search";
                }
            },
            error: function (xhr, textStatus, errorThrown) {
                if (xhr.responseText && xhr.responseText.indexOf('login') >= 0) {
                    alert('登录已过期，请重新登录！');
                    window.location.href = getProjectPath() + '/admin/login.jsp';
                } else {
                    var detail = xhr.responseText || '(无响应内容)';
                    if (detail.length > 300) detail = detail.substring(0, 300) + '...';
                    alert('新增失败: HTTP ' + xhr.status + ' ' + textStatus + '\n' + detail);
                }
            }
        });
    }

}

//归还图书时执行
function returnBook(bid) {
    var r = confirm("确定归还图书?");
    if (r) {
        var url = getProjectPath()+"/book/returnBook?id=" + bid;
        $.ajax({
            url: url,
            type: "GET",
            dataType: "json",
            success: function (response) {
                alert(response.message)
                if (response.success == true) {
                    window.location.href = getProjectPath()+"/book/searchBorrowed";
                }
            },
            error: function (xhr, textStatus, errorThrown) {
                if(xhr.responseText && xhr.responseText.indexOf("login") >= 0){
                    alert("登录已过期，请重新登录！");
                    window.top.location.href = getProjectPath()+"/admin/login.jsp";
                } else {
                    alert("归还请求失败：" + textStatus);
                }
            }
        });
    }
}

//确认图书已经归还
function returnConfirm(bid) {
    var r = confirm("确定图书已归还?");
    if (r) {
        var url = getProjectPath()+"/book/returnConfirm?id=" + bid;
        $.ajax({
            url: url,
            type: "GET",
            dataType: "json",
            success: function (response) {
                alert(response.message)
                if (response.success == true) {
                    window.location.href = getProjectPath()+"/book/searchBorrowed";
                }
            },
            error: function (xhr, textStatus, errorThrown) {
                if(xhr.responseText && xhr.responseText.indexOf("login") >= 0){
                    alert("登录已过期，请重新登录！");
                    window.top.location.href = getProjectPath()+"/admin/login.jsp";
                } else {
                    alert("确认归还请求失败：" + textStatus);
                }
            }
        });
    }
}

//检查图书信息的窗口中，图书信息填写是否完整
function checkval(){
    var $inputs=$("#addOrEditTab input")
    var count=0;
    $inputs.each(function () {
        if($(this).val()==''||$(this).val()=="不能为空！"){
            count+=1;
        }
    })
    //如果全部输入框都填写完整，解除确认按钮的禁用状态
    if(count==0){
        $("#aoe").prop("disabled",false)
    }
}

//页面加载完成后，给图书模态窗口的输入框绑定失去焦点和获取焦点事件
$(function() {
    //编辑窗口的事件绑定
    var $inputs=$("#addOrEditTab input")
    var eisbn="";
    $inputs.each(function () {
        //给输入框绑定失去焦点事件
        $(this).blur(function () {
            if($(this).val()==''){
                $("#aoe").prop("disabled",true)
                $(this).attr("style","color:red").val("不能为空！")
            }
            else if($(this).attr("name")=="isbn"&&eisbn!==$(this).val()){
                if($(this).val().length!=13){
                    $("#aoe").prop("disabled",true)
                    alert("必须为13位数的标准ISBN，请重新输入！")
                    $(this).val("")
                }else{
                    checkval()
                }
            }else{
                checkval()
            }
        }).focus(function () {
            if($(this).val()=='不能为空！'){
                $(this).attr("style","").val("")
            }else{
                $(this).attr("style","")
            }
            if($(this).attr("name")=="isbn"){
                eisbn=$(this).val();
            }
        })
    })

    //新增图书窗口的事件绑定
    var $addInputs=$("#addBookTab input")
    var addIsbn="";
    $addInputs.each(function () {
        $(this).blur(function () {
            if($(this).val()==''){
                $(this).attr("style","color:red").val("不能为空！")
            }
            else if($(this).attr("name")=="isbn"&&addIsbn!==$(this).val()){
                if($(this).val().length!=13){
                    alert("必须为13位数的标准ISBN，请重新输入！")
                    $(this).val("")
                }
            }
        }).focus(function () {
            if($(this).val()=='不能为空！'){
                $(this).attr("style","").val("")
            }else{
                $(this).attr("style","")
            }
            if($(this).attr("name")=="isbn"){
                addIsbn=$(this).val();
            }
        })
    })
});

//获取当前项目的contextPath
function getProjectPath() {
    var path = window.location.pathname;
    // 从URL中提取contextPath: /cloudlibrary/xxx → /cloudlibrary, /xxx → ""
    var idx = path.indexOf("/", 1);
    return idx > 0 ? path.substring(0, idx) : "";
}

/**
 * 数据展示页面分页插件的参数
 * cur 当前页
 * total 总页数
 * len   显示多少页数
 * pagesize 1页显示多少条数据
 * gourl 页码变化时 跳转的路径
 * targetId 分页插件作用的id
 */
var pageargs = {
    cur: 1,
    total: 0,
    len: 5,
    pagesize:10,
    gourl:"",
    targetId: 'pagination',
    callback: function (total) {
        var oPages = document.getElementsByClassName('page-index');
        for (var i = 0; i < oPages.length; i++) {
            oPages[i].onclick = function () {
                changePage(this.getAttribute('data-index'), pageargs.pagesize);
            }
        }
        var goPage = document.getElementById('go-search');
        goPage.onclick = function () {
            var index = document.getElementById('yeshu').value;
            if (!index || (+index > total) || (+index < 1)) {
                return;
            }
            changePage(index, pageargs.pagesize);
        }
    }
}
/**
 *图书查询栏的查询参数
 * name 图书名称
 * author 图书作者
 * press 图书出版社
 */
var bookVO={
    name:'',
    author:'',
    press:''
}
/**
 *借阅记录查询栏的查询参数
 * name 图书名称
 * borrower 借阅人
 */
var recordVO={
    bookname:'',
    borrower:''
}
/**
 *员工管理查询栏的查询参数
 * name 员工姓名
 * email 员工邮箱
 */
var userVO={
    name:'',
    email:''
}
//数据展示页面分页插件的页码发送变化时执行
function changePage(pageNo,pageSize) {
    pageargs.cur=pageNo;
    pageargs.pagesize=pageSize;
    document.write("<form action="+pageargs.gourl +" method=post name=form1 style='display:none'>");
    document.write("<input type=hidden name='pageNum' value="+pageargs.cur+" >");
    document.write("<input type=hidden name='pageSize' value="+pageargs.pagesize+" >");
    //如果跳转的是图书信息查询的相关链接，提交图书查询栏中的参数
    if(pageargs.gourl.indexOf("book")>=0){
        document.write("<input type=hidden name='name' value="+bookVO.name+" >");
        document.write("<input type=hidden name='author' value="+bookVO.author+" >");
        document.write("<input type=hidden name='press' value="+bookVO.press+" >");
    }
    //如果跳转的是图书记录查询的相关链接，提交图书记录查询栏中的参数
    if(pageargs.gourl.indexOf("record")>=0){
        document.write("<input type=hidden name='bookname' value="+recordVO.bookname+" >");
        document.write("<input type=hidden name='borrower' value="+recordVO.borrower+" >");
    }
    //如果跳转的是员工管理查询的相关链接，提交员工管理查询栏中的参数
    if(pageargs.gourl.indexOf("user")>=0){
        document.write("<input type=hidden name='name' value="+userVO.name+" >");
        document.write("<input type=hidden name='email' value="+userVO.email+" >");
    }
    document.write("</form>");
    document.form1.submit();
    pagination(pageargs);
}