package io.metersphere.platform.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * {"id":62,"account":"houming","avatar":"","realname":"\u4faf\u660e"}
 */
@Data
public class User1 {
    private long id;
    private String account;
    private String avatar;
    private String realname;

    // 无参构造函数
    public User1() {
    }

    public User1(long id, String account, String avatar, String realname) {
        this.id = id;
        this.account = account;
        this.avatar = avatar;
        this.realname = realname;
    }

    // Getters and Setters
    // 确保setter方法使用了@JsonProperty注解
    @JsonProperty("account")
    public void setAccount(String account) {
        this.account = account;
    }
}
