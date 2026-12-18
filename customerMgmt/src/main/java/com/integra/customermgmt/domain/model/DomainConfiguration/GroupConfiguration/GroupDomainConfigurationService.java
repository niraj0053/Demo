package com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration;

import com.integra.common.AssertionConcern;

/**
 * GroupDomainConfigurationService
 */

public class GroupDomainConfigurationService extends AssertionConcern {

    private final GroupDomainConfigurationRepository groupDomainConfigurationRepository;

    public GroupDomainConfigurationService(
            GroupDomainConfigurationRepository groupDomainConfigurationRepository) {
        this.groupDomainConfigurationRepository = groupDomainConfigurationRepository;
    }

    public boolean isPersonBrokerIdRequiredConfigured(
            String programManagerId,
            String groupId) {
        GroupDomainConfiguration groupConfiguration = groupDomainConfigurationRepository
                .findConfigurationByGroupIdAndProgramMngrId(
                        programManagerId,
                        groupId);
        return groupConfiguration.isPersonBrokerIdRequired();
    }
}
