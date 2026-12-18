package com.integra.customermgmt.domain.model.KYC;

import java.util.ArrayList;
import java.util.List;

import com.integra.common.domain.model.DomainEvent;

/**
 * KYCService
 */
public class KYCService {

  public List<DomainEvent> performMinimalKyc(KYCDocument aKycDocument,
      OfficallyValidDocument anOfficallyValidDocument) {

    List<DomainEvent> eventList = new ArrayList<>();

    aKycDocument.addOfficallyValidDocument(anOfficallyValidDocument);
    aKycDocument.assignTypeToMinimumKYC();
    StatusChangedToSuccess eventStatusChangedToSuccess = aKycDocument.changeKycStatusToSuccess();

    eventList.add(eventStatusChangedToSuccess);

    return eventList;
  }

  public List<DomainEvent> performFullKyc(KYCDocument aKycDocument,
      FullKycData fullKycData) {

    List<DomainEvent> eventList = new ArrayList<>();

    aKycDocument.addFullKycData(fullKycData);
    aKycDocument.assignTypeToFullKYC();
    StatusChangedToSuccess eventStatusChangedToSuccess = aKycDocument.changeKycStatusToSuccess();

    eventList.add(eventStatusChangedToSuccess);

    return eventList;
  }

  public List<DomainEvent> performNoKyc(KYCDocument aKycDocument, NoKycData noKycData) {
    List<DomainEvent> eventList = new ArrayList<>();

    aKycDocument.addNoKycData(noKycData);
    aKycDocument.assignTypeToNoKYC();
    StatusChangedToSuccess eventStatusChangedToSuccess = aKycDocument.changeKycStatusToSuccess();

    eventList.add(eventStatusChangedToSuccess);

    return eventList;
  }

}
