package com.integra.customermgmt.application.KYC.Person;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.utils.CSVParserUtils;
import com.integra.customermgmt.application.KYC.Person.commands.RegisterPersonCommand;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BulkPersonRegistrationService extends AssertionConcern {

    private final PersonApplicationServices personApplicationService;
    private final CSVParserUtils csvParserUtils;

    @Transactional
    public Map<String, Object> processCsv(MultipartFile file) {
        CSVParserUtils.BulkProcessResult<RegisterPersonCommand> result = csvParserUtils.processCsv(
            file,
            RegisterPersonCommand.class,
            this::processPersonRegistration
        );
        return result.toMap();
    }

    private String processPersonRegistration(RegisterPersonCommand command) {
        personApplicationService.registerPerson(command);
        return command.getPersonId();
    }
}
