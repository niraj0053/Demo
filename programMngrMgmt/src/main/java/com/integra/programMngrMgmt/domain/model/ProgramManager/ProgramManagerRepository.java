package com.integra.programMngrMgmt.domain.model.ProgramManager;

/**
 * ProgramManagerRepository
 */
public interface ProgramManagerRepository {

	public ProgramManager programManagerOfId(ProgramManagerId aProgramManagerId);

	public void save(ProgramManager aProgramManager);

	public Boolean existsById(ProgramManagerId aProgramManagerId);
}
