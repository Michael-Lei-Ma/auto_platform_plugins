package io.metersphere.platform.domain;

import lombok.Data;

/**
 * @author douyunqian
 * @date 2025/3/4
 */

@Data
public class ResetFullRequestUrl {

    private String token;
    private String projectDemandsUrl;
    private String ChangeStory;
}
