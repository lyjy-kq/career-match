/*
package org.paddleproject.paddle.config;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class WasteAspect {

    @Before("@annotation(Waste)") // 拦截使用 @Waste 注解的方法
    public void checkForWaste(JoinPoint joinPoint) throws Throwable {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Waste waste = methodSignature.getMethod().getAnnotation(Waste.class);

        if (waste != null) {
            throw new UnsupportedOperationException(waste.message()); // 直接抛出异常
        }
    }
}*/
