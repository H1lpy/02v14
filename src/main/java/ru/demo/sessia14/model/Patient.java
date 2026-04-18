package ru.demo.sessia14.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "patients")
public class Patient implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int numberpp;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "address", length = 100)
    private String address;

    @Column(name = "site_number")
    private int siteNumber;

    @Column(name = "discharge_day")
    private int dischargeDay;

    @Column(name = "discharge_month")
    private int dischargeMonth;

    public Patient() {}

    public Patient(String fullName, String address, int siteNumber, int dischargeDay, int dischargeMonth) {
        this.fullName = fullName;
        this.address = address;
        this.siteNumber = siteNumber;
        this.dischargeDay = dischargeDay;
        this.dischargeMonth = dischargeMonth;
    }

    public String getId() { return String.valueOf(numberpp); }
    public void setId(int id) { this.numberpp = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getSiteNumber() { return siteNumber; }
    public void setSiteNumber(int siteNumber) { this.siteNumber = siteNumber; }

    public int getDischargeDay() { return dischargeDay; }
    public void setDischargeDay(int dischargeDay) { this.dischargeDay = dischargeDay; }

    public int getDischargeMonth() { return dischargeMonth; }
    public void setDischargeMonth(int dischargeMonth) { this.dischargeMonth = dischargeMonth; }

    public String getDischargeDateString() {
        return String.format("%02d.%02d", dischargeDay, dischargeMonth);
    }

    public int getDischargeSortValue() {
        return dischargeMonth * 100 + dischargeDay;
    }
}