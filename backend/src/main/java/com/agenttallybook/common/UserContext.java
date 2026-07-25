package com.agenttallybook.common;

/**
 * 当前请求的用户上下文。
 * <p>
 * 在 JwtAuthFilter 中从 token 解析后设置，在 Service 层通过 {@link #getUserId()} 获取当前操作用户。
 * 请求处理完成后由过滤器清理，避免线程污染。
 * </p>
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        Long userId = USER_ID_HOLDER.get();
        if (userId == null) {
            throw new IllegalStateException("当前请求未认证");
        }
        return userId;
    }

    public static void clear() {
        USER_ID_HOLDER.remove();
    }
}
