package org.example;

import jakarta.persistence.*;

@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Thông tin liên hệ
    private String name;
    private String username;
    private String phone;
    private String email;
    private String dob;
    private String experienceYears;
    private String department;
    private String designation;
    private String licenseNumber;
    private String languages;
    private String bloodGroup;
    private String gender;

    @Column(length = 1000)
    private String bio;

    private Boolean featureOnWebsite;

    // Địa chỉ
    private String address1;
    private String address2;
    private String country;
    private String city;
    private String district;
    private String ward;

    // Lịch hẹn
    private String appointmentType;
    private Integer advanceBookingDays;
    private Integer appointmentDuration;
    private Double consultationFee;
    private Integer maxAppointmentsPerSlot;
    private Boolean showOnBookingPage;

    // Học vấn (lưu dạng text JSON đơn giản)
    @Column(length = 2000)
    private String education;

    // Giải thưởng
    @Column(length = 2000)
    private String awards;

    // Chứng chỉ
    @Column(length = 2000)
    private String certifications;

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getExperienceYears() { return experienceYears; }
    public void setExperienceYears(String experienceYears) { this.experienceYears = experienceYears; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getLanguages() { return languages; }
    public void setLanguages(String languages) { this.languages = languages; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Boolean getFeatureOnWebsite() { return featureOnWebsite; }
    public void setFeatureOnWebsite(Boolean featureOnWebsite) { this.featureOnWebsite = featureOnWebsite; }

    public String getAddress1() { return address1; }
    public void setAddress1(String address1) { this.address1 = address1; }

    public String getAddress2() { return address2; }
    public void setAddress2(String address2) { this.address2 = address2; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType; }

    public Integer getAdvanceBookingDays() { return advanceBookingDays; }
    public void setAdvanceBookingDays(Integer advanceBookingDays) { this.advanceBookingDays = advanceBookingDays; }

    public Integer getAppointmentDuration() { return appointmentDuration; }
    public void setAppointmentDuration(Integer appointmentDuration) { this.appointmentDuration = appointmentDuration; }

    public Double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(Double consultationFee) { this.consultationFee = consultationFee; }

    public Integer getMaxAppointmentsPerSlot() { return maxAppointmentsPerSlot; }
    public void setMaxAppointmentsPerSlot(Integer maxAppointmentsPerSlot) { this.maxAppointmentsPerSlot = maxAppointmentsPerSlot; }

    public Boolean getShowOnBookingPage() { return showOnBookingPage; }
    public void setShowOnBookingPage(Boolean showOnBookingPage) { this.showOnBookingPage = showOnBookingPage; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getAwards() { return awards; }
    public void setAwards(String awards) { this.awards = awards; }

    public String getCertifications() { return certifications; }
    public void setCertifications(String certifications) { this.certifications = certifications; }
}