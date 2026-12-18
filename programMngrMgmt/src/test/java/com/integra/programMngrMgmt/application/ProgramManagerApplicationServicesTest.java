package com.integra.programMngrMgmt.application;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

import com.integra.programMngrMgmt.application.command.ActivateProgramMngrCommand;
import com.integra.programMngrMgmt.application.command.AddProgramManagerCommand;
import com.integra.programMngrMgmt.application.command.DeactivateProgramMngrCommand;
import com.integra.programMngrMgmt.application.command.SuspendProgramMngrcommand;
import com.integra.programMngrMgmt.config.application.ApplicationConfig;

/**
 * ProgramManagerApplicationServices
 */
public class ProgramManagerApplicationServicesTest {

  private static ProgramManagerApplicationServices applicationServices;
  private static GenericApplicationContext anApplicationContext;

  @BeforeAll
  public static void init() {
    anApplicationContext = new AnnotationConfigApplicationContext(ApplicationConfig.class);
    applicationServices = anApplicationContext.getBean(ProgramManagerApplicationServices.class);
  }

  @Test
  public void addProgramManagerTest() {

    AddProgramManagerCommand aCommand = new AddProgramManagerCommand("integra-000xx", "integra micro systems");
    applicationServices.addProgramManager(aCommand);

  }

  @Test
  public void activateProgramManagerTest() {

    AddProgramManagerCommand aCommand = new AddProgramManagerCommand("integra-000xx", "integra micro systems");
    applicationServices.addProgramManager(aCommand);

    ActivateProgramMngrCommand activateCommand = new ActivateProgramMngrCommand("integra-000xx");
    applicationServices.activateProgramManager(activateCommand);

  }

  @Test
  public void deactivateProgramManagerTest() {

    AddProgramManagerCommand aCommand = new AddProgramManagerCommand("integra-000xx", "integra micro systems");
    applicationServices.addProgramManager(aCommand);

    DeactivateProgramMngrCommand activateCommand = new DeactivateProgramMngrCommand("integra-000xx");
    applicationServices.deactivateProgramManager(activateCommand);
  }

  @Test
  public void suspendProgramManagerTest() {

    AddProgramManagerCommand aCommand = new AddProgramManagerCommand("integra-000xx", "integra micro systems");
    applicationServices.addProgramManager(aCommand);

    SuspendProgramMngrcommand activateCommand = new SuspendProgramMngrcommand("integra-000xx");
    applicationServices.suspendProgramManager(activateCommand);

  }

}
