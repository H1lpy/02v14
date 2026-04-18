package ru.demo.sessia14.repository;

import ru.demo.sessia14.model.Patient;

public class PatientDao extends BaseDao<Patient> {
    public PatientDao() { super(Patient.class); }
}