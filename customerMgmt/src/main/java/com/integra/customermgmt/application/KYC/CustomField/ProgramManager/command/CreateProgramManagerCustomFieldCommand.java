package com.integra.customermgmt.application.KYC.CustomField.ProgramManager.command;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * CreateProgramManagerCustomFieldCommand
 */
@ToString
@NoArgsConstructor
public class CreateProgramManagerCustomFieldCommand extends Command {

    @Schema(example = "ibkart")
    public String programManagerId;

    @Schema(example = "narration")
    public String customFieldId;

    @Schema(example = "Text/List<String>")
    public String customFieldDataType;

    @Schema(example = "narration")
    public String customFieldName;

    @Schema(example = "reason of doing transaction")
    public String customFieldDescription;

    @Schema(example = "true")
    public Boolean isSearchable;

    @Schema(example = "true")
    public Boolean isUnique;

    @Schema(example = "NA/GLOBAL/PROGRAM_MANAGER")
    public String searchScope;
}
