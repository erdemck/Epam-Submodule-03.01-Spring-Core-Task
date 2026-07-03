package com.epam.gym.service;

import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.TrainingDao;
import com.epam.gym.dao.TrainingTypeDao;
import com.epam.gym.dao.UserDao;
import com.epam.gym.exception.AuthenticationException;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.Training;
import com.epam.gym.model.TrainingType;
import com.epam.gym.model.User;
import com.epam.gym.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private final TrainerDao trainerDao;
    private final TrainingDao trainingDao;
    private final TrainingTypeDao trainingTypeDao;
    private final UserDao userDao;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    @Autowired
    public TrainerService(TrainerDao trainerDao,
                          TrainingDao trainingDao,
                          TrainingTypeDao trainingTypeDao,
                          UserDao userDao,
                          UsernameGenerator usernameGenerator,
                          PasswordGenerator passwordGenerator) {
        this.trainerDao = trainerDao;
        this.trainingDao = trainingDao;
        this.trainingTypeDao = trainingTypeDao;
        this.userDao = userDao;
        this.usernameGenerator = usernameGenerator;
        this.passwordGenerator = passwordGenerator;
    }

    @Transactional
    public Trainer create(String firstName, String lastName, String specializationName) {
        ValidationUtils.requireText(firstName, "First name");
        ValidationUtils.requireText(lastName, "Last name");

        TrainingType specialization = trainingTypeDao.findByName(specializationName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown training type: " + specializationName));

        User user = new User(firstName, lastName);
        user.setUsername(usernameGenerator.generate(firstName, lastName, userDao::existsByUsername));
        user.setPassword(passwordGenerator.generate());
        user.setActive(true);

        Trainer saved = trainerDao.save(new Trainer(user, specialization));
        log.info("Created trainer profile '{}' (id {})", user.getUsername(), saved.getId());
        return saved;
    }

    @Transactional
    public Trainer update(Trainer trainer) {
        if (trainer.getId() == null || trainerDao.findById(trainer.getId()).isEmpty()) {
            throw new IllegalArgumentException("Cannot update unknown trainer: " + trainer.getId());
        }
        Trainer saved = trainerDao.update(trainer);
        log.info("Updated trainer profile (id {})", saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Trainer> findById(Long id) {
        return trainerDao.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Trainer> findByUsername(String username) {
        return trainerDao.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<Trainer> findAll() {
        return trainerDao.findAll();
    }

    /**
     * Returns true if the username and password match a trainer.
     */
    @Transactional(readOnly = true)
    public boolean authenticate(String username, String password) {
        return trainerDao.findByUsername(username)
                .map(trainer -> trainer.getUser().getPassword().equals(password))
                .orElse(false);
    }

    /**
     * Returns the trainer with this username after the credentials are checked.
     */
    @Transactional(readOnly = true)
    public Trainer getByUsername(String username, String password) {
        Trainer trainer = authenticated(username, password);
        log.info("Selected trainer profile '{}'", username);
        return trainer;
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        ValidationUtils.requireText(newPassword, "New password");
        Trainer trainer = authenticated(username, oldPassword);
        trainer.getUser().setPassword(newPassword);
        trainerDao.update(trainer);
        log.info("Changed password for trainer '{}'", username);
    }

    /**
     * Updates the profile fields of an authenticated trainer.
     */
    @Transactional
    public Trainer updateProfile(String username, String password,
                                 String firstName, String lastName, String specializationName) {
        ValidationUtils.requireText(firstName, "First name");
        ValidationUtils.requireText(lastName, "Last name");

        TrainingType specialization = trainingTypeDao.findByName(specializationName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown training type: " + specializationName));

        Trainer trainer = authenticated(username, password);
        trainer.getUser().setFirstName(firstName);
        trainer.getUser().setLastName(lastName);
        trainer.setSpecialization(specialization);

        Trainer saved = trainerDao.update(trainer);
        log.info("Updated trainer profile '{}'", username);
        return saved;
    }

    /**
     * Returns the trainings of an authenticated trainer that match the criteria.
     * Any criterion may be null to skip it.
     */
    @Transactional(readOnly = true)
    public List<Training> getTrainings(String username, String password, LocalDate from, LocalDate to,
                                       String traineeName) {
        authenticated(username, password);
        return trainingDao.findByTrainerCriteria(username, from, to, traineeName);
    }

    /**
     * Flips the active flag of an authenticated trainer. This action is not
     * idempotent: each call switches the profile to the opposite state.
     */
    @Transactional
    public boolean toggleActivation(String username, String password) {
        Trainer trainer = authenticated(username, password);
        boolean active = !trainer.getUser().isActive();
        trainer.getUser().setActive(active);
        trainerDao.update(trainer);
        log.info("Trainer '{}' active status set to {}", username, active);
        return active;
    }

    private Trainer authenticated(String username, String password) {
        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Unknown trainer: " + username));
        if (!trainer.getUser().getPassword().equals(password)) {
            throw new AuthenticationException("Invalid credentials for trainer: " + username);
        }
        return trainer;
    }
}
