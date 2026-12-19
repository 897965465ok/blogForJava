package com.jiang.blog.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;

/*

 打印日志到控制台

 */
@Component // 注册到Spring容器，必须加入这个注解
@Aspect // 该注解标示该类为切面类，切面是由通知和切点组成的
public class LogAspect {
    private final Logger log = LoggerFactory.getLogger(LogAspect.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    // 切点表达式
    @Pointcut("execution(public * com.jiang.blog.controller.*.*(..))")
    public void webLog() {

    }

    @Before("webLog()")
    public void doBefore(JoinPoint joinpoint) {
        // 收到请求，记录请求内容
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String methodName = joinpoint.getSignature().getName();
        log.info("URL:" + request.getRequestURL().toString());
        log.info("HTTP_METHOD:" + request.getMethod());
        log.info("Ip:" + request.getRemoteAddr());
        log.info("CLASS_METHOD:" + joinpoint.getSignature().getDeclaringTypeName() + "." + methodName);
        if ("userLogin".equals(methodName) || "userRegister".equals(methodName) || "userUpdate".equals(methodName)) {
            log.info("ARGS:[REDACTED]");
        } else {
            log.info("ARGS:" + Arrays.toString(joinpoint.getArgs()));
        }
    }

    // 请求后信息
    @AfterReturning(returning = "res", pointcut = "webLog()")
    public void doAfterReturning(Object res) {
        try {
            log.info("RESPONSE:" + OBJECT_MAPPER.writeValueAsString(res));
        } catch (JsonProcessingException e) {
            log.warn("RESPONSE serialization failed: {}", e.getMessage());
        }
    }

}
