package com.medivax.patient;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findTop50ByLastNameStartingWithOrFiscalCodeStartingWithOrderByLastNameAscFirstNameAsc(String lastName, String fiscalCode);
}
