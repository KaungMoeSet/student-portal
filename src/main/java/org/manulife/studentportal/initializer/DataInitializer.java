package org.manulife.studentportal.initializer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.manulife.studentportal.entity.*;
import org.manulife.studentportal.enums.Role;
import org.manulife.studentportal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final ClassroomRepository classroomRepository;
    private final SubjectRepository subjectRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final ExamCycleRepository examCycleRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final MarkRepository markRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        createAdmin();

        List<Classroom> classrooms = ensureClassrooms();
        List<Subject> subjects = ensureSubjects();
        List<Teacher> teachers = ensureTeachers();
        List<ClassSubject> classSubjects = ensureClassSubjects(classrooms, subjects, teachers);
        List<Student> students = ensureStudents(classrooms);
        List<ExamCycle> cycles = ensureExamCycles(classrooms);
        List<ExamSubject> examSubjects = ensureExamSubjects(cycles, classSubjects);
        ensureMarks(students, examSubjects);

        log.info("Data initialization completed.");
    }

    private void createAdmin() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            log.info("Created default admin user.");
        }
    }

    private List<Classroom> ensureClassrooms() {
        if (classroomRepository.count() == 0) {
            Classroom grade1 = new Classroom();
            grade1.setName("Grade 1");

            Classroom grade2 = new Classroom();
            grade2.setName("Grade 2");

            Classroom grade3 = new Classroom();
            grade3.setName("Grade 3");

            classroomRepository.saveAll(List.of(grade1, grade2, grade3));
            log.info("Created sample classrooms.");
        }
        return classroomRepository.findAll();
    }

    private List<Subject> ensureSubjects() {
        if (subjectRepository.count() == 0) {
            Subject myanmar = new Subject();
            myanmar.setName("Myanmar");
            myanmar.setCode("MYA101");

            Subject english = new Subject();
            english.setName("English");
            english.setCode("ENG101");

            Subject math = new Subject();
            math.setName("Mathematics");
            math.setCode("MATH101");

            subjectRepository.saveAll(List.of(myanmar, english, math));
            log.info("Created sample subjects.");
        }
        return subjectRepository.findAll();
    }

    private List<Teacher> ensureTeachers() {
        if (teacherRepository.count() == 0) {
            User u1 = new User();
            u1.setUsername("teacher1");
            u1.setPassword(passwordEncoder.encode("password"));
            u1.setRole(Role.TEACHER);
            userRepository.save(u1);

            Teacher t1 = new Teacher();
            t1.setUser(u1);
            teacherRepository.save(t1);

            User u2 = new User();
            u2.setUsername("teacher2");
            u2.setPassword(passwordEncoder.encode("password"));
            u2.setRole(Role.TEACHER);
            userRepository.save(u2);

            Teacher t2 = new Teacher();
            t2.setUser(u2);
            teacherRepository.save(t2);

            log.info("Created sample teachers.");
        }
        return teacherRepository.findAll();
    }

    private List<ClassSubject> ensureClassSubjects(List<Classroom> classrooms, List<Subject> subjects, List<Teacher> teachers) {
        if (classSubjectRepository.count() == 0 && classrooms.size() >= 2 && subjects.size() >= 2 && teachers.size() >= 1) {
            List<ClassSubject> list = new ArrayList<>();

            // Grade1 - Myanmar (teacher1)
            list.add(buildClassSubject(classrooms.get(0), subjects.get(0), teachers.get(0)));
            // Grade1 - English (teacher1)
            list.add(buildClassSubject(classrooms.get(0), subjects.get(1), teachers.get(0)));
            // Grade2 - Math (teacher2 if present else teacher1)
            Teacher mathTeacher = teachers.size() > 1 ? teachers.get(1) : teachers.get(0);
            list.add(buildClassSubject(classrooms.get(1), subjects.get(2), mathTeacher));

            classSubjectRepository.saveAll(list);
            log.info("Created sample class-subject assignments.");
        }
        return classSubjectRepository.findAll();
    }

    private ClassSubject buildClassSubject(Classroom classroom, Subject subject, Teacher teacher) {
        ClassSubject cs = new ClassSubject();
        cs.setClassroom(classroom);
        cs.setSubject(subject);
        cs.setTeacher(teacher);
        return cs;
    }

    private List<Student> ensureStudents(List<Classroom> classrooms) {
        if (studentRepository.count() == 0 && !classrooms.isEmpty()) {
            List<Student> list = new ArrayList<>();

            list.add(buildStudent("student1", classrooms.get(0)));
            list.add(buildStudent("student2", classrooms.get(0)));
            list.add(buildStudent("student3", classrooms.get(1)));

            studentRepository.saveAll(list);
            log.info("Created sample students.");
        }
        return studentRepository.findAll();
    }

    private Student buildStudent(String username, Classroom classroom) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("password"));
        user.setRole(Role.STUDENT);
        userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setClassroom(classroom);
        return student;
    }

    private List<ExamCycle> ensureExamCycles(List<Classroom> classrooms) {
        if (examCycleRepository.count() == 0) {
            List<ExamCycle> cycles = new ArrayList<>();
            for (Classroom classroom : classrooms) {
                ExamCycle cycle = new ExamCycle();
                cycle.setName("January Exam - " + classroom.getName());
                cycle.setClassroom(classroom);
                cycles.add(cycle);
            }
            examCycleRepository.saveAll(cycles);
            log.info("Created sample exam cycles.");
        }
        return examCycleRepository.findAll();
    }

    private List<ExamSubject> ensureExamSubjects(List<ExamCycle> cycles, List<ClassSubject> classSubjects) {
        if (examSubjectRepository.count() == 0 && !cycles.isEmpty() && !classSubjects.isEmpty()) {
            List<ExamSubject> examSubjects = new ArrayList<>();
            LocalDateTime now = LocalDateTime.now();

            for (ClassSubject cs : classSubjects) {
                ExamCycle cycle = cycles.stream()
                        .filter(c -> c.getClassroom().getId().equals(cs.getClassroom().getId()))
                        .findFirst()
                        .orElse(null);
                if (cycle == null) continue;

                ExamSubject es = new ExamSubject();
                es.setExamCycle(cycle);
                es.setClassSubject(cs);
                es.setStartTime(now.plusDays(5));
                es.setEndTime(now.plusDays(5).plusHours(2));
                es.setMaxMarks(100);
                examSubjects.add(es);
            }

            examSubjectRepository.saveAll(examSubjects);
            log.info("Created sample exam subjects.");
        }
        return examSubjectRepository.findAll();
    }

    private void ensureMarks(List<Student> students, List<ExamSubject> examSubjects) {
        if (markRepository.count() == 0 && !students.isEmpty() && !examSubjects.isEmpty()) {
            List<Mark> marks = new ArrayList<>();
            for (Student student : students) {
                examSubjects.stream()
                        .filter(es -> es.getClassSubject().getClassroom().getId().equals(student.getClassroom().getId()))
                        .forEach(es -> {
                            Mark mark = new Mark();
                            mark.setStudent(student);
                            mark.setExamSubject(es);
                            mark.setScore(80); // sample score
                            marks.add(mark);
                        });
            }
            markRepository.saveAll(marks);
            log.info("Created sample marks.");
        }
    }
}
