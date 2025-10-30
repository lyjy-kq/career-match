package org.paddleproject.paddle.exception;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Arrays;

@Slf4j
@RestControllerAdvice
public class GlobalException {
    @ExceptionHandler(Exception.class)
    public Result ex(Exception e){
        log.info("Exception: "+ Arrays.toString(e.getStackTrace()));
        log.info("Exception: "+ e.getMessage());
        return Result.error(e.getMessage());
    }
}
