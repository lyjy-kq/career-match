package org.paddleproject.paddle.utils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecureDigestAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.entity.Admin;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class TokenUtil {
    public static final int ACCESS_EXPIRE = 24*60*60;
    /* *
     * 加密算法
     */
    private final static SecureDigestAlgorithm<SecretKey, SecretKey> ALGORITHM = Jwts.SIG.HS256;
    /*
     * 私钥 / 生成签名的时候使用的秘钥secret，一般可以从本地配置文件中读取，切记这个秘钥不能外露，只在服务端使用，在任何场景都不应该流露出去。
     * 一旦客户端得知这个secret, 那就意味着客户端是可以自我签发jwt了。
     * 应该大于等于 256位(长度32及以上的字符串)，并且是随机的字符串
     */
    private final static String SECRET = "secretKeywsfgwddffwadsfdwagdaswdrsafgw";
    /**
     * 秘钥实例
     */
    public static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes());
    /**
     * jwt签发者
     */
    private final static String JWT_ISS = "Tiam";
    /**
     * jwt主题
     */
    private final static String SUBJECT = "Peripherals";

    /*
    这些是一组预定义的声明，它们 不是强制性的，而是推荐的 ，以 提供一组有用的、可互操作的声明 。
    iss: jwt签发者
    sub: jwt所面向的用户
    aud: 接收jwt的一方
    exp: jwt的过期时间，这个过期时间必须要大于签发时间
    nbf: 定义在什么时间之前，该jwt都是不可用的.
    iat: jwt的签发时间
    jti: jwt的唯一身份标识，主要用来作为一次性token,从而回避重放攻击
     */
    public static String genAccessToken(Map<String,Object> claim) {
        // 令牌id
        String uuid = UUID.randomUUID().toString();
        Date exprireDate = Date.from(Instant.now().plusSeconds(ACCESS_EXPIRE));
        return Jwts.builder()
                // 设置头部信息header
                .header()
                .add("typ", "JWT")
                .add("alg", "HS256")
                .and()
                // 设置自定义负载信息payload
                .claims(claim)
                // 令牌ID
                .id(uuid)
                // 过期日期
                .expiration(exprireDate)
                // 签发时间
                .issuedAt(new Date())
                // 主题
                .subject(SUBJECT)
                // 签发者
                .issuer(JWT_ISS)
                // 签名
                .signWith(KEY, ALGORITHM)
                .compact();
    }
    /**
     * 解析token
     * @param token token
     * @return Jws<Claims>
     */
    public static Jws<Claims> parseClaim(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token);
    }

    public static JwsHeader parseHeader(String token) {
        return parseClaim(token).getHeader();
    }

    public static User parsePayloadWithUser(String token) {
       try {
           Claims claim = parseClaim(token).getPayload();
           Object idObj = claim.get("id");
           Object usernameObj = claim.get("username");
           Object accountNameObj = claim.get("accountName");
           
           User user = new User();
           if (idObj != null) {
               user.setUserId(Integer.valueOf(idObj.toString()));
           }
           if (usernameObj != null) {
               user.setUsername(usernameObj.toString());
           }
           if (accountNameObj != null) {
               user.setAccountName(accountNameObj.toString());
           }
           return user;
       } catch (Exception e) {
           log.error("解析用户token失败", e);
           return null;
       }
    }

    public static Admin parsePayloadWithAdmin(String token) {
       try {
           Claims claim = parseClaim(token).getPayload();
           log.info("解析管理员token，claims: {}", claim);
           
           Object adminIdObj = claim.get("adminId");
           Object usernameObj = claim.get("username");
           Object realNameObj = claim.get("realName");
           
           log.info("解析的字段 - adminId: {}, username: {}, realName: {}", 
                   adminIdObj, usernameObj, realNameObj);
           
           Admin admin = new Admin();
           if (adminIdObj != null) {
               admin.setAdminId(Integer.valueOf(adminIdObj.toString()));
           }
           if (usernameObj != null) {
               admin.setUsername(usernameObj.toString());
           }
           if (realNameObj != null) {
               admin.setRealName(realNameObj.toString());
           }
           
           log.info("解析完成的管理员对象: {}", admin);
           return admin;
       } catch (Exception e) {
           log.error("解析管理员token失败", e);
           return null;
       }
    }

    public static String createToken(User user){
        Map<String,Object> claim=new HashMap<>();
        claim.put("id",user.getUserId());
        claim.put("username",user.getUsername());
        claim.put("accountName",user.getAccountName());
        return TokenUtil.genAccessToken(claim);
    }

    public static String generateToken(Admin admin){
        try {
            Map<String,Object> claim=new HashMap<>();
            if (admin.getAdminId() != null) {
                claim.put("adminId", admin.getAdminId());
            }
            if (admin.getUsername() != null) {
                claim.put("username", admin.getUsername());
            }
            if (admin.getRealName() != null) {
                claim.put("realName", admin.getRealName());
            }
            
            log.info("生成管理员token，claims: {}", claim);
            return TokenUtil.genAccessToken(claim);
        } catch (Exception e) {
            log.error("生成管理员token失败", e);
            return null;
        }
    }
}
