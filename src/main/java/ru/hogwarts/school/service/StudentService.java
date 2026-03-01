package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.webjars.NotFoundException;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.FacultyRepository;
import ru.hogwarts.school.repositories.StudentRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;

    public StudentService(StudentRepository studentRepository, FacultyRepository facultyRepository) {
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
    }

    public Integer getTotalStudentsCount() {
        logger.info("Was invoked method for get total students count");
        Integer count = studentRepository.countAllStudents();
        logger.debug("Total students count: {}", count);
        return count;
    }

    public Double getAverageAgeOfStudents() {
        logger.info("Was invoked method for get average age of students");
        Double averageAge = studentRepository.findAverageAge();
        logger.debug("Average age of students: {}", averageAge);
        return averageAge;
    }

    public List<Student> getLastStudents(int count) {
        logger.info("Was invoked method for get last {} students", count);
        if (count <= 0) {
            logger.warn("Invalid count parameter: {}, must be positive", count);
            return List.of();
        }
        List<Student> students = studentRepository.findLastStudents(count);
        logger.debug("Found {} last students", students.size());
        return students;
    }

    public List<Student> getStudentsByAgeBetween(int minAge, int maxAge) {
        logger.info("Was invoked method for get students by age between {} and {}", minAge, maxAge);
        if (minAge > maxAge) {
            logger.warn("Invalid age range: minAge={} > maxAge={}", minAge, maxAge);
            return List.of();
        }
        List<Student> students = studentRepository.findByAgeBetween(minAge, maxAge);
        logger.debug("Found {} students in age range [{}, {}]", students.size(), minAge, maxAge);
        return students;
    }

    public Faculty getStudentFaculty(Long studentId) {
        logger.info("Was invoked method for get faculty of student with id: {}", studentId);
        Student student = getStudentById(studentId);
        if (student == null) {
            logger.warn("Student with id = {} not found", studentId);
            return null;
        }
        Faculty faculty = student.getFaculty();
        if (faculty == null) {
            logger.debug("Student with id = {} has no faculty assigned", studentId);
        } else {
            logger.debug("Student's faculty: {}", faculty.getName());
        }
        return faculty;
    }

    public Student createStudent(Student student) {
        logger.info("Was invoked method for create student: name='{}', age={}",
                student.getName(), student.getAge());

        Faculty faculty = student.getFaculty();
        if (faculty != null && faculty.getId() != null) {
            Faculty existingFaculty = facultyRepository.findById(faculty.getId()).orElse(null);
            if (existingFaculty == null) {
                logger.warn("Faculty with id = {} not found, creating new", faculty.getId());
            }
            student.setFaculty(existingFaculty);
        } else if (faculty != null && faculty.getId() == null) {
            logger.debug("Saving new faculty: name='{}', color='{}'", faculty.getName(), faculty.getColor());
            faculty = facultyRepository.save(faculty);
            student.setFaculty(faculty);
        }

        Student savedStudent = studentRepository.save(student);
        logger.debug("Student created with id: {}", savedStudent.getId());
        return savedStudent;
    }

    public Student getStudentById(Long id) {
        logger.info("Was invoked method for get student by id: {}", id);
        Optional<Student> student = studentRepository.findById(id);
        if (student.isEmpty()) {
            logger.warn("Student with id = {} not found", id);
            return null;
        }
        logger.debug("Student found: {}", student.get().getName());
        return student.get();
    }

    public Student updateStudent(Long id, Student student) {
        logger.info("Was invoked method for update student with id: {}", id);

        Optional<Student> existingStudentOpt = studentRepository.findById(id);
        if (existingStudentOpt.isEmpty()) {
            logger.error("Student with id = {} not found for update", id);
            return null;
        }

        Student existingStudent = existingStudentOpt.get();
        logger.debug("Updating student: {} -> {}", existingStudent.getName(), student.getName());

        existingStudent.setName(student.getName());
        existingStudent.setAge(student.getAge());

        if (student.getFaculty() != null) {
            Faculty faculty = student.getFaculty();
            if (faculty.getId() != null) {
                Faculty existingFaculty = facultyRepository.findById(faculty.getId()).orElse(null);
                if (existingFaculty == null) {
                    logger.warn("Faculty with id = {} not found for update", faculty.getId());
                }
                existingStudent.setFaculty(existingFaculty);
            } else {
                logger.debug("Saving new faculty during student update: name='{}'", faculty.getName());
                Faculty savedFaculty = facultyRepository.save(faculty);
                existingStudent.setFaculty(savedFaculty);
            }
        }

        Student updatedStudent = studentRepository.save(existingStudent);
        logger.debug("Student updated successfully with id: {}", updatedStudent.getId());
        return updatedStudent;
    }

    public Student deleteStudent(Long id) {
        logger.info("Was invoked method for delete student with id: {}", id);
        Optional<Student> student = studentRepository.findById(id);
        if (student.isEmpty()) {
            logger.error("Student with id = {} not found for deletion", id);
            return null;
        }
        studentRepository.deleteById(id);
        logger.debug("Student deleted successfully: {}", student.get().getName());
        return student.get();
    }

    public List<Student> getAllStudents() {
        logger.info("Was invoked method for get all students");
        List<Student> students = studentRepository.findAll();
        logger.debug("Total students found: {}", students.size());
        return students;
    }

    public List<Student> getStudentsByAge(int age) {
        logger.info("Was invoked method for get students by age: {}", age);
        List<Student> students = studentRepository.findByAge(age);
        logger.debug("Found {} students with age {}", students.size(), age);
        return students;
    }

    public List<String> getStudentNamesStartingWithA() {
        logger.info("Was invoked method for student names starting with 'А'");

        List<String> filteredNames = studentRepository.findAll().stream()
                .map(Student::getName)
                .filter(name -> name != null && name.toUpperCase().startsWith("А"))
                .map(String::toUpperCase)
                .sorted()
                .collect(Collectors.toList());

        logger.debug("Found {} students with names starting with 'А'", filteredNames.size());
        return filteredNames;
    }

    public Double getAverageAgeStream() {
        logger.info("Was invoked method for get average age of students using Stream");

        Double averageAge = studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);

        logger.debug("Average age of student (stream): {}", averageAge);
        return averageAge;
    }

    public Student getStudentWithFaculty(Long id) {
        logger.info("Was invoked method for get student with faculty by id: {}", id);
        Student student = studentRepository.findById(id).orElse(null);
        if (student == null) {
            logger.error("Student with id = {} not found", id);
            throw new NotFoundException("Студент не найден");
        }
        if (student.getFaculty() == null) {
            logger.warn("Student with id = {} has no faculty assigned", id);
            throw new NotFoundException("Студент не имеет назначенного факультета.");
        }
        logger.debug("Student found with faculty: {}", student.getFaculty().getName());
        return student;
    }
}
