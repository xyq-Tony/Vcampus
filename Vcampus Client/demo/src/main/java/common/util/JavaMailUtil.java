package common.util;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;

/**
 * JavaMail 工具类，用于创建带认证的邮件会话（Session）。
 * <p>
 * 该类使用 QQ 邮箱 SMTP 服务，通过授权码进行登录认证。
 * 使用静态方法 {@link #createSession()} 获取可直接发送邮件的 Session 对象。
 * <p>
 * 注意：
 * <ul>
 *     <li>邮箱密码应使用授权码而非邮箱登录密码。</li>
 *     <li>SMTP 配置针对 QQ 邮箱，其他邮箱需要修改 host、port 等参数。</li>
 * </ul>
 */
public final class JavaMailUtil {

    /** 私有构造器，防止实例化 */
    private JavaMailUtil() {}

    /**
     * 创建邮件会话（Session）。
     * <p>
     * 会话使用 SMTP 主机、端口、SSL 和身份认证配置，并返回可用于发送邮件的 Session 对象。
     *
     * @return {@link Session} 邮件会话对象
     */
    public static Session createSession() {
        String username = "2056637716@qq.com"; // 邮箱发送账号
        String password = "lbdyurellwujjigh"; // 邮箱授权码

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.qq.com");   // SMTP 主机名
        props.put("mail.smtp.port", "465");           // SMTP 端口号
        props.put("mail.smtp.auth", "true");          // 是否需要用户认证
        props.put("mail.smtp.ssl.enable", "true");    // 启用 SSL 加密

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        return session;
    }
}
