package com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration;


public interface GroupDomainConfigurationRepository {
    public void save(GroupDomainConfiguration groupDomainConfiguration);

    public Boolean isExistsByGroupIdAndProgramMngrId(
        String programManagerId,
        String groupId
    );

    public GroupDomainConfiguration findConfigurationByGroupIdAndProgramMngrId(
        String programManagerId,
        String groupId
    );


}
