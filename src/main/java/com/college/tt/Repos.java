package com.college.tt;

import com.college.tt.Models.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public class Repos {
  public interface Departments extends JpaRepository<Department,Long> {}
  public interface Sections extends JpaRepository<Section,Long> {}
  public interface Subjects extends JpaRepository<Subject,Long> {}
  public interface Rooms extends JpaRepository<Room,Long> {}
  public interface Periods extends JpaRepository<Period,Long> {}
  public interface Users extends JpaRepository<User,Long> { Optional<User> findByUsername(String username); }
  public interface Entries extends JpaRepository<Entry,Long> { List<Entry> findByDayAndPeriodId(String day, Long periodId); }
  public interface Notices extends JpaRepository<Notice,Long> { List<Notice> findTop5ByOrderByIdDesc(); }
}
