package com.integra.customermgmt.application.Aspect;

import com.integra.customermgmt.application.KYC.commands.PerformNoKycCommand;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigurationRepository;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class KycAspect {

    private PersonRepository personRepository;
    private GroupDomainConfigurationRepository groupDomainConfigurationRepository;

    public KycAspect(
        PersonRepository personRepository,
        GroupDomainConfigurationRepository groupDomainConfigurationRepository
    ) {
        this.personRepository = personRepository;
        this.groupDomainConfigurationRepository =
            groupDomainConfigurationRepository;
    }

    @Pointcut(
        value = "execution(* com.integra.customermgmt.application.KYC.KYCApplicationServices.performNoKYC(..))"
    )
    private void beforePerformNoKycPointcut() {}

    @Around(value = "beforePerformNoKycPointcut() && args(command)")
    public void checkNoKycEnabled(
        ProceedingJoinPoint joinPoint,
        PerformNoKycCommand command
    ) throws Throwable {
        if (isKycEnabled(command) == false) {
            joinPoint.proceed();
        }
    }

    private Boolean isKycEnabled(PerformNoKycCommand command) {
        PersonID personID = new PersonID(command.getPersonId());
        ProgramManagerId programManagerId = new ProgramManagerId(
            command.getProgramManagerId()
        );
        Person person = personRepository.getPersonByPersonIDAndProgramManagerId(
            personID,
            programManagerId
        );
        String groupId = person.groupId().id();
        GroupDomainConfiguration configuration =
            groupDomainConfigurationRepository.findConfigurationByGroupIdAndProgramMngrId(
                programManagerId.id(),
                groupId
            );
        Boolean isKycEnabled = configuration.kycConfiguration().isKycEnabled();
        return isKycEnabled;
    }
}
