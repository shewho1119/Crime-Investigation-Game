package nz.ac.auckland.se206.controllers;

import java.time.LocalDate;
import java.time.LocalTime;

public class AccessLog {
  private String user;
  private LocalDate date;
  private LocalTime time;
  private String department;
  private String action;

  public AccessLog(String user, LocalDate date, LocalTime time, String department, String action) {
    this.user = user;
    this.date = date;
    this.time = time;
    this.department = department;
    this.action = action;
  }

  public String getUser() {
    return user;
  }

  public void setUser(String user) {
    this.user = user;
  }

  public LocalDate getDate() {
    return date;
  }

  public void setDate(LocalDate date) {
    this.date = date;
  }

  public LocalTime getTime() {
    return time;
  }

  public void setTime(LocalTime time) {
    this.time = time;
  }

  public String getDepartment() {
    return department;
  }

  public void setDepartment(String department) {
    this.department = department;
  }

  public String getAction() {
    return action;
  }

  public void setAction(String action) {
    this.action = action;
  }
}
