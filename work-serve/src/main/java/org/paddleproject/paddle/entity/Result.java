package org.paddleproject.paddle.entity;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;
    public Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public Result() {
    }

    public static <T> Result<T> success(){
        return new Result<T>(200,"success",null);
    }

    public static <T> Result<T> success(T data){
        return new Result<T>(200,"success",data);
    }

    public static <T> Result<T> error(String str){
        return new Result<T>(500,str,null);
    }
    public static <T> Result<T> error(String str,T data){
        return new Result<T>(500,str,data);
    }
}
