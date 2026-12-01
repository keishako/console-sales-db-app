package model;

public class SalesRep {
    private String salesRepId;
    private String lastName;
    private String firstName;
    private String assignedBrand;
    private String dateHired;
    private String activityStatus;

    public SalesRep(String salesRepId, String lastName, String firstName,
                    String assignedBrand, String dateHired, String activityStatus) {
        this.salesRepId = salesRepId;
        this.lastName = lastName;
        this.firstName = firstName;
        this.assignedBrand = assignedBrand;
        this.dateHired = dateHired;
        this.activityStatus = activityStatus;
    }

    // --- Getters and Setters ---

    public String getSalesRepId() {
        return this.salesRepId;
    }

    public void setSalesRepId(String salesRepId) {
        this.salesRepId = salesRepId;
    }

    public String getLastName() {
        return this.lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return this.firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getAssignedBrand() {
        return this.assignedBrand;
    }

    public void setAssignedBrand(String assignedBrand) {
        this.assignedBrand = assignedBrand;
    }

    public String getDateHired() {
        return this.dateHired;
    }

    public void setDateHired(String dateHired) {
        this.dateHired = dateHired;
    }

    public String getActivityStatus() {
        return this.activityStatus;
    }

    public void setActivityStatus(String activityStatus) {
        this.activityStatus = activityStatus;
    }
}