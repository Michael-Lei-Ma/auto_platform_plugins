package io.metersphere.platform.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZentaoStory {

    private String estimate;
    private String pri;
    private String Sponsor;
    private String ReleaseType;
    private String keywords;
    private String type;
    private String category;
    private String status;
    private String subStatus;
    private String stage;
    private User1 openedBy;
    private User1 reviewedBy;
    private String[] reviewer;

}
