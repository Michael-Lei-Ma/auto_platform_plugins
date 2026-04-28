package io.metersphere.platform.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class DemandDTO {
    protected String id;
    protected String name;
    protected String status;
    protected String openedBy;
    protected String openedDate;
    protected String platform;
    protected List<? extends DemandDTO> children;
}
