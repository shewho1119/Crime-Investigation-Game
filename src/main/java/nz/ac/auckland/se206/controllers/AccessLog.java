package nz.ac.auckland.se206.controllers;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents an access log entry in the system.
 */
public class AccessLog {
  private LocalDate date;
  private LocalTime time;
  private String action;
  private String department;
  private String user;

  /**
   * Create a new access log.
   *
   * @param user the user who accessed the system
   * @param date the date of the access log
   * @param time the time of the access log
   * @param department the department that the user accessed
   * @param action the action that the user performed
   */
  public AccessLog(String user, LocalDate date, LocalTime time, String department, String action) {
    this.user = user;
    this.date = date;
    this.time = time;
    this.department = department;
    this.action = action;
  }

  /**
   * Get the user who accessed the system.
   *
   * @return the user who accessed the system
   */
  public String getUser() {
    return user;
  }

  /**
   * Set the user who accessed the system.
   *
   * @param user the user who accessed the system
   */
  public void setUser(String user) {
    this.user = user;
  }

  /**
   * Get the date of the access log.
   *
   * @return the date of the access log
   */
  public LocalDate getDate() {
    return date;
  }

  /**
   * Set the date of the access log.
   *
   * @param date the date of the access log
   */
  public void setDate(LocalDate date) {
    this.date = date;
  }

  /**
   * Get the time of the access log.
   *
   * @return the time of the access log
   */
  public LocalTime getTime() {
    return time;
  }

  /**
   * Set the time of the access log.
   *
   * @param time the time of the access log
   */
  public void setTime(LocalTime time) {
    this.time = time;
  }

  /**
   * Get the department that the user accessed.
   *
   * @return the department that the user accessed
   */
  public String getDepartment() {
    return department;
  }

  /**
   * Set the department that the user accessed.
   *
   * @param department the department that the user accessed
   */
  public void setDepartment(String department) {
    this.department = department;
  }

  /**
   * Get the action that the user performed.
   *
   * @return the action that the user performed
   */
  public String getAction() {
    return action;
  }

  /**
   * Set the action that the user performed.
   *
   * @param action the action that the user performed
   */
  public void setAction(String action) {
    this.action = action;
  }
}
