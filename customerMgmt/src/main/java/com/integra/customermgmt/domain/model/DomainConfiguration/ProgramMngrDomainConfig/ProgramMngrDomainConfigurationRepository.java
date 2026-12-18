package com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig;


public interface ProgramMngrDomainConfigurationRepository {
    public void save(ProgramMngrDomainConfig programMngrDomainConfiguration);

    public Boolean isExistsByProgramMngrId(String programManagerId);

    public ProgramMngrDomainConfig findKycConfigurationByProgramMngrId(
        String programManagerId
    );
}
