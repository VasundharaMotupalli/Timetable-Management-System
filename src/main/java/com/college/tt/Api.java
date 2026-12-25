package com.college.tt;

import com.college.tt.Models.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.Principal;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api")
public class Api {
  record Type(JpaRepository<?,Long> repo, Class<?> cls) {}
  private final Map<String,Type> types = new HashMap<>();
  private final Repos.Users users; private final Repos.Entries entries;
  private final Repos.Notices notices; private final Repos.Subjects subjects;
  private final ObjectMapper json; private final PasswordEncoder enc;

  Api(Repos.Departments d, Repos.Sections s, Repos.Subjects sub, Repos.Rooms r, Repos.Periods p,
      Repos.Users u, Repos.Entries e, Repos.Notices n, ObjectMapper json, PasswordEncoder enc) {
    users=u; entries=e; notices=n; subjects=sub; this.json=json; this.enc=enc;
    types.put("departments", new Type(d, Department.class));
    types.put("sections", new Type(s, Section.class));
    types.put("subjects", new Type(sub, Subject.class));
    types.put("rooms", new Type(r, Room.class));
    types.put("periods", new Type(p, Period.class));
    types.put("users", new Type(u, User.class));
    types.put("entries", new Type(e, Entry.class));
  }

  private Type type(String name) {
    Type t = types.get(name);
    if (t == null) throw error(HttpStatus.NOT_FOUND, "Unknown type");
    return t;
  }
  private static ResponseStatusException error(HttpStatus s, String m) { return new ResponseStatusException(s, m); }
  private User me(Principal p) { return users.findByUsername(p.getName()).orElseThrow(); }

  @GetMapping("/me") User profile(Principal p) { return me(p); }
  @GetMapping("/notices") List<Notice> news() { return notices.findTop5ByOrderByIdDesc(); }

  @GetMapping("/timetable") List<Entry> timetable(Principal p) {
    User u = me(p);
    return entries.findAll().stream().filter(e -> switch (u.role) {
      case "ADMIN" -> true;
      case "FACULTY" -> e.published && e.faculty.id.equals(u.id);
      default -> e.published && u.section != null && e.section.id.equals(u.section.id);
    }).toList();
  }

  @GetMapping("/admin/{name}") List<?> list(@PathVariable String name) { return type(name).repo().findAll(); }

  @SuppressWarnings("unchecked")
  @PostMapping("/admin/{name}") void save(@PathVariable String name, @RequestBody Map<String,Object> body) {
    Type t = type(name);
    Object item = json.convertValue(body, t.cls());
    if (item instanceof User u) {
      if (u.password != null && !u.password.isBlank()) u.password = enc.encode(u.password);
      else if (u.id != null) u.password = users.findById(u.id).orElseThrow().password;
      else throw error(HttpStatus.BAD_REQUEST, "Password is required");
    }
    if (item instanceof Entry e) check(e);
    ((JpaRepository<Object,Long>) t.repo()).save(item);
  }

  private void check(Entry e) {
    if (e.day == null || e.period == null || e.section == null || e.subject == null || e.faculty == null || e.room == null)
      throw error(HttpStatus.BAD_REQUEST, "Fill all fields");
    if (!"FACULTY".equals(users.findById(e.faculty.id).orElseThrow().role))
      throw error(HttpStatus.BAD_REQUEST, "Selected user is not faculty");
    if (!subjects.findById(e.subject.id).orElseThrow().section.id.equals(e.section.id))
      throw error(HttpStatus.BAD_REQUEST, "Subject does not belong to this section");
    for (Entry o : entries.findByDayAndPeriodId(e.day, e.period.id)) {
      if (o.id.equals(e.id)) continue;
      if (o.section.id.equals(e.section.id)) throw error(HttpStatus.CONFLICT, "Class clash: section already has a period here");
      if (o.faculty.id.equals(e.faculty.id)) throw error(HttpStatus.CONFLICT, "Faculty clash: " + o.faculty.name + " is busy");
      if (o.room.id.equals(e.room.id)) throw error(HttpStatus.CONFLICT, "Room clash: " + o.room.name + " is occupied");
    }
    e.published = false;   // edits stay draft until published
  }

  @DeleteMapping("/admin/{name}/{id}") void delete(@PathVariable String name, @PathVariable Long id, Principal p) {
    if (name.equals("users") && me(p).id.equals(id)) throw error(HttpStatus.BAD_REQUEST, "You cannot delete yourself");
    type(name).repo().deleteById(id);
  }

  @PostMapping("/admin/publish") void publish() {
    var all = entries.findAll();
    all.forEach(e -> e.published = true);
    entries.saveAll(all);
    Notice n = new Notice();
    n.message = "Timetable updated on " + java.time.LocalDate.now();
    notices.save(n);
  }

  @ExceptionHandler(ResponseStatusException.class)
  ResponseEntity<Map<String,String>> known(ResponseStatusException e) {
    return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
  }
  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<Map<String,String>> data() {
    return ResponseEntity.status(409).body(Map.of("error", "Duplicate or missing value, or this record is used elsewhere"));
  }
}
