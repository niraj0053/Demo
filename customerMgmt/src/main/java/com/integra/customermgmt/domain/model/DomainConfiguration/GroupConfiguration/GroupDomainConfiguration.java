package com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.DomainConfiguration.KycConfiguration;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString
@EqualsAndHashCode
public class GroupDomainConfiguration extends Entity {

    private ProgramManagerId programManagerId;
    private GroupId groupId;
    private KycConfiguration kycConfiguration;
    private Boolean personBrokerIdRequired;

    protected GroupDomainConfiguration(
        ProgramManagerId programManagerId,
        GroupId groupId,
        KycConfiguration kycConfiguration,
        Boolean personBrokerIdRequired
    ) {
        super();
        this.setProgramManagerId(programManagerId);
        this.setGroupId(groupId);
        this.setKycConfiguration(kycConfiguration);
        this.setPersonBrokerIdRequired(personBrokerIdRequired);
    }

    public static ResultWithDomainEvent<
        GroupDomainConfiguration,
        GroupDomainConfigAdded
    > add(
        ProgramManagerId programManagerId,
        GroupId aGroupId,
        KycConfiguration aKycConfiguration,
        Boolean personBrokerIdRequired
    ) {
        GroupDomainConfiguration aGroupDomainConfiguration =
            new GroupDomainConfiguration(
                programManagerId,
                aGroupId,
                aKycConfiguration,
                personBrokerIdRequired
            );
        return new ResultWithDomainEvent<>(
            aGroupDomainConfiguration,
            new GroupDomainConfigAdded(aGroupDomainConfiguration)
        );
    }

    public GroupDomainKycConfigChanged changeKycConfiguration(
        KycConfiguration aKycConfiguration
    ) {
        this.setKycConfiguration(aKycConfiguration);
        return new GroupDomainKycConfigChanged(
            new GroupDomainConfiguration(
                this.programManagerId,
                this.groupId,
                this.kycConfiguration,
                this.personBrokerIdRequired
            )
        );
    }

    public PersonBrokerIdGroupDomainConfDisabled disablePersonBrokerId() {
        this.setPersonBrokerIdRequired(false);
        return new PersonBrokerIdGroupDomainConfDisabled(
            new GroupDomainConfiguration(
                this.programManagerId,
                this.groupId,
                this.kycConfiguration,
                this.personBrokerIdRequired
            )
        );
    }

    public PersonBrokerIdGroupDomainConfEnabled enablePersonBrokerId() {
        this.setPersonBrokerIdRequired(true);
        return new PersonBrokerIdGroupDomainConfEnabled(
            new GroupDomainConfiguration(
                this.programManagerId,
                this.groupId,
                this.kycConfiguration,
                this.personBrokerIdRequired
            )
        );
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public GroupId groupId() {
        return this.groupId;
    }

    public KycConfiguration kycConfiguration() {
        return this.kycConfiguration;
    }

    public boolean isPersonBrokerIdRequired() {
        return this.personBrokerIdRequired;
    }

    private void setProgramManagerId(ProgramManagerId programManagerId) {
        this.assertArgumentNotNull(
                programManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = programManagerId;
    }

    private void setGroupId(GroupId groupId) {
        this.assertArgumentNotNull(
                groupId,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_REQUIRED.toString()
            );
        this.groupId = groupId;
    }

    private void setKycConfiguration(KycConfiguration kycConfiguration) {
        this.assertArgumentNotNull(
                kycConfiguration,
                DefinedErrorCodes.ErrorCodes.KYC_CONFIGURATION_REQUIRED.toString()
            );
        this.kycConfiguration = kycConfiguration;
    }

    private void setPersonBrokerIdRequired(Boolean personBrokerIdRequired) {
        this.assertArgumentNotNull(
                personBrokerIdRequired,
                DefinedErrorCodes.ErrorCodes.PERSON_BROKER_ID_REQUIRED.toString()
            );
        this.personBrokerIdRequired = personBrokerIdRequired;
    }
}
