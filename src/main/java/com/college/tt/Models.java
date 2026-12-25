package com.college.tt;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

public class Models {
  @Entity @Table(name="departments") public static class Department {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(unique=true, nullable=false) public String name;
  }
  @Entity @Table(name="sections") public static class Section {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false) public String name;
    @ManyToOne(optional=false) public Department department;
  }
  @Entity @Table(name="subjects") public static class Subject {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false) public String name;
    @ManyToOne(optional=false) public Section section;
  }
  @Entity @Table(name="rooms") public static class Room {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(unique=true, nullable=false) public String name;
  }
  @Entity @Table(name="periods") public static class Period {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false) public String name, startTime, endTime;
  }
  @Entity @Table(name="users") public static class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(unique=true, nullable=false) public String username;
    @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) public String password;
    @Column(nullable=false) public String name, role;   // ADMIN, FACULTY, STUDENT
    @ManyToOne public Section section;                  // students only
  }
  @Entity @Table(name="timetable_entries", uniqueConstraints={
      @UniqueConstraint(columnNames={"day","period_id","section_id"}),
      @UniqueConstraint(columnNames={"day","period_id","faculty_id"}),
      @UniqueConstraint(columnNames={"day","period_id","room_id"})})
  public static class Entry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false) public String day;
    public boolean published;
    @ManyToOne(optional=false) public Period period;
    @ManyToOne(optional=false) public Section section;
    @ManyToOne(optional=false) public Subject subject;
    @ManyToOne(optional=false) public User faculty;
    @ManyToOne(optional=false) public Room room;
  }
  @Entity @Table(name="notifications") public static class Notice {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String message;
  }
}
