package io.metersphere.platform.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @author douyunqian
 * @date 2025/3/10
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChangeStoryKeyWords {

    // private int module;//所属模块
//    private String source;//来源
//    private String sourceNote;//来源备注
    private  String pri;//优先级
    //    private String category;//类型【feature 功能 | interface 接口 | performance 性能 | safe 安全 | experience 体验 | improve 改进 | other 其他】
    private String estimate;//预计工时
    //private String keywords;//关键词
    private String Sponsor;//制定负责人ID
    private String ReleaseType;//需求类别
    //private String status;
    private String stage;
    private String[] reviewer;
    //private User1 reviewedBy;

}
