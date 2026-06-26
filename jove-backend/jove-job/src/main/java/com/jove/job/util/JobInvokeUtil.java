package com.jove.job.util;

import cn.hutool.core.util.StrUtil;
import com.jove.common.exception.ServiceException;
import com.jove.common.utils.SpringUtils;
import com.jove.job.domain.entity.SysJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.regex.Pattern;

/**
 * 定时任务反射调用工具
 *
 * @author jove
 */
@Slf4j
public final class JobInvokeUtil {

    private static final Pattern INVOKE_TARGET_PATTERN =
            Pattern.compile("^[a-zA-Z][\\w]*\\.[a-zA-Z][\\w]*(\\(.*\\))?$");

    private static final String[] BLOCK_LIST = {
            "java.net.URL", "javax.naming", "org.yaml", "java.lang.Runtime", "java.lang.ProcessBuilder"
    };

    private JobInvokeUtil() {
    }

    /**
     * 校验调用目标格式与安全性
     */
    public static void validateInvokeTarget(String invokeTarget) {
        if (StrUtil.isBlank(invokeTarget)) {
            throw new ServiceException("调用目标不能为空");
        }
        if (!INVOKE_TARGET_PATTERN.matcher(invokeTarget).matches()) {
            throw new ServiceException("调用目标格式不正确，示例：demoTask.run()");
        }
        for (String block : BLOCK_LIST) {
            if (invokeTarget.contains(block)) {
                throw new ServiceException("调用目标存在安全风险");
            }
        }
    }

    /**
     * 执行定时任务
     */
    public static void invokeMethod(SysJob job) throws Exception {
        String invokeTarget = job.getInvokeTarget();
        String beanName = StrUtil.subBefore(invokeTarget, ".", false);
        String methodPart = StrUtil.subAfter(invokeTarget, ".", false);

        Object bean = SpringUtils.getBean(beanName);
        if (bean == null) {
            throw new ServiceException("未找到任务 Bean: " + beanName);
        }

        if (methodPart.contains("(")) {
            String methodName = StrUtil.subBefore(methodPart, "(", false);
            String paramStr = StrUtil.subBetween(methodPart, "(", ")");
            if (StrUtil.isBlank(paramStr)) {
                invokeNoArgMethod(bean, methodName);
            } else {
                invokeSingleStringArgMethod(bean, methodName, paramStr);
            }
        } else {
            invokeNoArgMethod(bean, methodPart);
        }
    }

    private static void invokeNoArgMethod(Object bean, String methodName) throws Exception {
        Method method = ReflectionUtils.findMethod(bean.getClass(), methodName);
        if (method == null) {
            throw new ServiceException("未找到无参方法: " + methodName);
        }
        ReflectionUtils.makeAccessible(method);
        method.invoke(bean);
    }

    private static void invokeSingleStringArgMethod(Object bean, String methodName, String paramStr) throws Exception {
        String param = paramStr.replace("'", "").replace("\"", "");
        Method method = ReflectionUtils.findMethod(bean.getClass(), methodName, String.class);
        if (method == null) {
            throw new ServiceException("未找到方法: " + methodName + "(String)");
        }
        ReflectionUtils.makeAccessible(method);
        method.invoke(bean, param);
    }
}
