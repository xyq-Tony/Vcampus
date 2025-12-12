package common.util;

import common.Entity.Session;
import common.Entity.User;
import java.util.prefs.Preferences;

/**
 * 会话管理器，用于管理当前用户会话信息。
 * <p>
 * 实现单例模式，提供登录、登出、会话过期检查、活动更新时间及本地存储管理功能。
 * <p>
 * 会话信息包括用户ID、用户名、邮箱、角色、真实姓名、会话ID、登录状态、登录时间和最后活动时间。
 * <p>
 * 本类使用 {@link java.util.prefs.Preferences} 保存重要会话信息到本地，便于下次启动时恢复。
 */
public class SessionManager {

    /** 单例实例 */
    private static SessionManager instance;

    /** 当前会话对象 */
    private Session currentSession;

    /**
     * 获取单例实例
     *
     * @return {@link SessionManager} 实例
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /** 私有构造器，初始化会话并尝试从本地加载 */
    private SessionManager() {
        currentSession = new Session();
        currentSession.setLoggedIn(false);
        loadFromStorage();
    }

    /**
     * 登录成功后更新会话信息
     *
     * @param user      当前登录用户
     * @param sessionId 会话唯一ID
     */
    public void updateSession(User user, String sessionId) {
        currentSession.setUserId(user.getId());
        currentSession.setUsername(user.getUsername());
        currentSession.setEmail(user.getEmail());
        currentSession.setRole(user.getRole());
        currentSession.setRealName(user.getRealName());

        currentSession.setLoggedIn(true);
        currentSession.setSessionId(sessionId);
        currentSession.setLoginTime(System.currentTimeMillis());
        currentSession.setLastActivityTime(System.currentTimeMillis());

        saveToStorage();
    }

    /**
     * 登出清理会话信息
     */
    public void clearSession() {
        currentSession = new Session();
        currentSession.setLoggedIn(false);
        clearStorage();
    }

    /**
     * 更新时间戳，用于记录用户活动
     */
    public void updateActivity() {
        if (currentSession.isLoggedIn()) {
            currentSession.setLastActivityTime(System.currentTimeMillis());
        }
    }

    /**
     * 检查会话是否过期（例如 30 分钟无活动）
     *
     * @return {@code true} 会话已过期, {@code false} 否
     */
    public boolean isSessionExpired() {
        long inactiveTime = System.currentTimeMillis() - currentSession.getLastActivityTime();
        return inactiveTime > 30 * 60 * 1000; // 30 分钟
    }

    /**
     * 获取当前会话ID（用于请求）
     *
     * @return 当前会话ID
     */
    public String getSessionId() {
        return currentSession.getSessionId();
    }

    /** 保存会话信息到本地存储 */
    private void saveToStorage() {
        Preferences prefs = Preferences.userNodeForPackage(SessionManager.class);
        prefs.putBoolean("isLoggedIn", currentSession.isLoggedIn());
        prefs.putLong("userId", currentSession.getUserId());
        prefs.put("username", currentSession.getUsername());
        prefs.put("sessionId", currentSession.getSessionId());
    }

    /** 从本地存储加载会话信息 */
    private void loadFromStorage() {
        Preferences prefs = Preferences.userNodeForPackage(SessionManager.class);
        boolean savedLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (savedLoggedIn) {
            currentSession.setLoggedIn(true);
            currentSession.setUserId(prefs.getLong("userId", -1));
            currentSession.setUsername(prefs.get("username", ""));
            currentSession.setSessionId(prefs.get("sessionId", ""));
        }
    }

    /** 清理本地存储的会话信息 */
    private void clearStorage() {
        Preferences prefs = Preferences.userNodeForPackage(SessionManager.class);
        prefs.remove("isLoggedIn");
        prefs.remove("userId");
        prefs.remove("username");
        prefs.remove("sessionId");
    }
}
