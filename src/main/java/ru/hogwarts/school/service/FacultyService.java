package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.FacultyRepository;

import java.util.*;

@Service
public class FacultyService {
    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    public List<Faculty> searchFacultiesByNameOrColor(String query) {
        logger.info("Was invoked method for search faculties by name or color: query='{}'",query);
        List<Faculty> result = facultyRepository.findByNameIgnoreCaseOrColorIgnoreCase(query,query);
        logger.debug("Found {} faculties matching query '{}'",result.size(),query);
        return result;
    }

    public List<Student> getFacultyStudents(Long facultyId) {
        logger.info("Was invoked method for get students of faculty with id: {}", facultyId);
        Optional<Faculty> faculty = facultyRepository.findById(facultyId);
        if (faculty.isEmpty()) {
            logger.warn("Faculty with id = {} not found", facultyId);
            return List.of();
        }
        List<Student> students = faculty.get().getStudents();
        logger.debug("Faculty '{}' has {} student", faculty.get().getName(), students.size());
        return students;
    }

    public Faculty createFaculty(Faculty faculty) {
        logger.info("Was invoked method for create faculty: name='{}', color='{}'", faculty.getName(), faculty.getColor());
        Faculty savedFaculty = facultyRepository.save(faculty);
        logger.debug("Faculty created with id: {}", savedFaculty.getId());
        return savedFaculty;
    }

    public Faculty getFacultyById(Long id) {
        logger.info("Was invoked method for get faculty by id: {}", id);
        Optional<Faculty> faculty = facultyRepository.findById(id);
        if (faculty.isEmpty()) {
            logger.warn("Faculty with id = {} not found", id);
            return null;
        }
        logger.debug("Faculty found: {}", faculty.get().getName());
        return faculty.get();
    }

    public Faculty updateFaculty(Long id, Faculty faculty) {
        logger.info("Was invoked method for update faculty with id: {}", id);
        Optional<Faculty> existingFaculty = facultyRepository.findById(id);
        if (existingFaculty.isEmpty()) {
            logger.error("Faculty with id = {} not found for update", id);
            return null;
        }
        faculty.setId(id);
        Faculty updatedFaculty = facultyRepository.save(faculty);
        logger.debug("Faculty updates successfully: {}", updatedFaculty.getName());
        return updatedFaculty;
    }

    public Faculty deleteFaculty(Long id) {
        logger.info("Was invoked method for delete faculty with id: {}", id);
        Optional<Faculty> faculty = facultyRepository.findById(id);
        if (faculty.isEmpty()) {
            logger.error("Faculty with id = {} not found for deletion", id);
            return null;
        }
        facultyRepository.deleteById(id);
        logger.debug("Faculty deleted successfully: {}", faculty.get().getName());
        return faculty.get();
    }

    public List<Faculty> getAllFaculties() {
        logger.info("Was invoked method for get all faculties");
        List<Faculty> faculties = facultyRepository.findAll();
        logger.debug("Total faculties found: {}", faculties.size());
        return faculties;
    }

    public String getLongestFacultyName() {
        logger.info("Was invoked method for get longest faculty name");

        String longestName = facultyRepository.findAll().stream()
                .map(Faculty::getName)
                .filter(Objects::nonNull)
                .max(Comparator.comparingInt(String::length))
                .orElse("No faculties found");

        logger.debug("Longest faculty name: '{}' with length: {}", longestName, longestName.length());
        return longestName;
    }

    public List<Faculty> getFacultiesByColor(String color) {
        logger.info("Was invoked method for get faculties by color: '{}'", color);
        List<Faculty> faculties = facultyRepository.findByColor(color);
        logger.debug("Found {} faculties with color '{}'", faculties.size(), color);
        return faculties;
    }
}
