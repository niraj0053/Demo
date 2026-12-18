package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.AssertionConcern;
import com.integra.customermgmt.domain.model.KYC.Account;
import com.integra.customermgmt.domain.model.KYC.ContactInformation;
import com.integra.customermgmt.domain.model.KYC.EmailAddress;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.PostalAddress;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

public class PersonProfileService extends AssertionConcern {

    private final PersonRepository personRepository;

    public PersonProfileService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public PersonProfileUpdatedEvent updatePersonProfile(
            Person person,
            String firstName,
            String lastName,
            String email,
            String street,
            String city,
            String state,
            String postal,
            String country,
            String mobile,
            String mobileCode,
            String accountNo,
            String ifsc) {

        FullName updatedFullName = determineUpdatedFullName(person, firstName, lastName);
        EmailAddress updatedEmail = determineUpdatedEmailAddress(person, email);
        PostalAddress updatedPostal = determineUpdatedPostalAddress(
                person, street, city, state, postal, country);
        MobileNumber updatedMobile = determineUpdatedMobileNumber(
                person, mobile, mobileCode);

        validateMobileNumberUniquenessIfChanged(person, updatedMobile);

        ContactInformation updatedContactInformation = new ContactInformation(
                updatedEmail,
                updatedPostal,
                updatedMobile);

        Account updatedSettlementAccount = determineUpdatedSettlementAccount(
                person, accountNo, ifsc);

        return person.changeProfile(
                updatedFullName,
                updatedContactInformation,
                updatedSettlementAccount);
    }

    private FullName determineUpdatedFullName(
            Person person,
            String firstName,
            String lastName) {

        return new FullName(
                isProvided(firstName) ? firstName : person.name().firstName(),
                isProvided(lastName) ? lastName : person.name().lastName());
    }

    private EmailAddress determineUpdatedEmailAddress(
            Person person,
            String email) {

        return isProvided(email)
                ? new EmailAddress(email)
                : person.contactInformation().emailAddress();
    }

    private PostalAddress determineUpdatedPostalAddress(
            Person person,
            String street,
            String city,
            String state,
            String postal,
            String country) {

        PostalAddress current = person.contactInformation().postalAddress();

        if (!isProvided(street)
                && !isProvided(city)
                && !isProvided(state)
                && !isProvided(postal)
                && !isProvided(country)) {
            return current;
        }

        return new PostalAddress(
                isProvided(street) ? street : current.streetAddress(),
                isProvided(city) ? city : current.city(),
                isProvided(state) ? state : current.stateProvince(),
                isProvided(postal) ? postal : current.postalCode(),
                isProvided(country) ? country : current.countryCode());
    }

    private MobileNumber determineUpdatedMobileNumber(
            Person person,
            String mobile,
            String mobileCode) {

        MobileNumber current = person.contactInformation().mobileNumber();

        if (!isProvided(mobile) && !isProvided(mobileCode)) {
            return current;
        }

        return new MobileNumber(
                isProvided(mobile) ? mobile : current.number(),
                isProvided(mobileCode) ? mobileCode : current.countryCode());
    }

    private void validateMobileNumberUniquenessIfChanged(
            Person person,
            MobileNumber updatedMobile) {

        MobileNumber currentMobile = person.contactInformation().mobileNumber();

        boolean mobileChanged = !currentMobile.number().equals(updatedMobile.number()) ||
                !currentMobile.countryCode().equals(updatedMobile.countryCode());

        if (!mobileChanged) {
            return;
        }

        boolean exists = personRepository.existsBymobileNumberAndProgramManagerId(
                updatedMobile,
                person.programManagerId());

        this.assertStateFalse(
                exists,
                DefinedErrorCodes.ErrorCodes.PERSON_MOBILE_NUMBER_ALREADY_EXISTS.toString());
    }

    private Account determineUpdatedSettlementAccount(
            Person person,
            String accountNo,
            String ifsc) {

        return new Account(
                isProvided(accountNo)
                        ? accountNo
                        : person.settlementAccount().accountNumber(),
                isProvided(ifsc)
                        ? ifsc
                        : person.settlementAccount().ifscCode());
    }

    private boolean isProvided(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
