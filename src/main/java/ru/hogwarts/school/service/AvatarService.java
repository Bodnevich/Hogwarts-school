package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.AvatarRepository;
import ru.hogwarts.school.repositories.StudentRepository;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@Service
public class AvatarService {
    private static final Logger logger = LoggerFactory.getLogger(AvatarService.class);

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    @Value("${avatars.dir.path}")
    private String avatarDir;

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    public Page<Avatar> getAllAvatars(int page, int size) {
        logger.info("Was invoked method for get all avatars with pagination: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<Avatar> result = avatarRepository.findAll(pageable);
        logger.debug("Found {} avatars", result.getTotalElements());
        return result;
    }

    public Avatar uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        logger.info("Was invoked method for upload avatar for student with id: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(()-> new RuntimeException("Студент не найден"));

        logger.debug("Student found: {}", student.getName());

        Path filePath = Path.of(avatarDir, studentId + "." + getExtension(file.getOriginalFilename()));
        Files.createDirectories(filePath.getParent());

        if (Files.exists(filePath)) {
            logger.debug("Deleting existing avatar file: {}", filePath);
            Files.deleteIfExists(filePath);
        }

        try (InputStream is = file.getInputStream();
             OutputStream os = Files.newOutputStream(filePath);
             BufferedInputStream bis = new BufferedInputStream(is, 1024);
             BufferedOutputStream bos = new BufferedOutputStream(os, 1024)) {
            bis.transferTo(bos);
            logger.debug("Avatar file saved to disk: {}", filePath);
        }

        byte[] preview = generateImagePreview(filePath);

        Avatar avatar = avatarRepository.findByStudentId(studentId).orElse(new Avatar());
        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(preview);

        Avatar savedAvatar = avatarRepository.save(avatar);
        student.setAvatar(savedAvatar);
        studentRepository.save(student);

        logger.info("Avatar successfully uploaded for student with id: {}", studentId);
        logger.debug("Avatar details - file size: {}, media type: {}", file.getSize(),file.getContentType());

        return savedAvatar;
    }

    private byte[] generateImagePreview(Path filePath) throws IOException {
        logger.debug("Generating image preview for: {}", filePath);

        try (InputStream is = Files.newInputStream(filePath);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            BufferedImage originalImage = ImageIO.read(is);
            if (originalImage == null) {
                logger.warn("Unable to read image for preview, returning original file data");
                return Files.readAllBytes(filePath);
            }

            int previewWidth = 100;
            int previewHeight = (int) Math.round(originalImage.getHeight() *
                    ((double) previewWidth / originalImage.getWidth()));

            BufferedImage previewImage = new BufferedImage(previewWidth, previewHeight,
                    originalImage.getType());
            Graphics2D graphics = previewImage.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(originalImage, 0, 0, previewWidth, previewHeight, null);
            graphics.dispose();

            ImageIO.write(previewImage, "jpg", baos);
            logger.debug("Preview generated successfully: {}x{}", previewWidth, previewHeight);
            return baos.toByteArray();
        }
    }

    private String getExtension(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".")+1);
        logger.debug("Files extension extracted: {}", extension);
        return extension;
    }

    public Optional<Avatar> findAvatar(Long studentId) {
        logger.info("Was invoked method for find avatar by student id: {}", studentId);
        return avatarRepository.findByStudentId(studentId);
    }

    public byte[] getAvatarFromDb(Long studentId) {
        logger.info("Was invoked method for get avatar from DV for student id: {}", studentId);
        return avatarRepository.findByStudentId(studentId)
                .map(Avatar::getData)
                .orElseThrow(() -> {
                    logger.error("Avatar not found in DB for student with id = {}", studentId);
                    return new RuntimeException("Аватар не найден");
                });
    }

    public byte[] getAvatarFromDisk(Long studentId) throws IOException {
        logger.info("Was invoked method for get avatar from disk for student id: {}", studentId);
        Avatar avatar = avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> {
                            logger.error("Avatar not found for student with id = {}", studentId);
                            return new RuntimeException("Аватар не найден");
                        });

        Path filePath = Path.of(avatar.getFilePath());
        if (!Files.exists(filePath)) {
            logger.error("Avatar file not found on disk: {}", filePath);
            throw new IOException("Avatar file not found");
        }

        logger.debug("Reading avatar from disk: {}", filePath);
        return Files.readAllBytes(filePath);
    }
}

