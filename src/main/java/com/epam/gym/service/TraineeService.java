package com.epam.gym.service;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainingDao;
import com.epam.gym.dao.UserDao;
import com.epam.gym.exception.AuthenticationException;
import com.epam.gym.model.Trainee;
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
public class TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);

    private final TraineeDao traineeDao;
    private final TrainingDao trainingDao;
    private final UserDao userDao;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    @Autowired
    public TraineeService(TraineeDao traineeDao,
                          TrainingDao trainingDao,
                          UserDao userDao,
                          UsernameGenerator usernameGenerator,
                          PasswordGenerator passwordGenerator) {
        this.traineeDao = traineeDao;
        this.trainingDao = trainingDao;
        this.userDao = userDao;
        this.usernameGenerator = usernameGenerator;
        this.passwordGenerator = passwordGenerator;
    }

    @Transactional
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        ValidationUtils.requireText(firstName, "First name");
        ValidationUtils.requireText(lastName, "Last name");

        User user = new User(firstName, lastName);
        user.setUsername(usernameGenerator.generate(firstName, lastName, userDao::existsByUsername));
        user.setPassword(passwordGenerator.generate());
        user.setActive(true);

        Trainee saved = traineeDao.save(new Trainee(user, dateOfBirth, address));
        log.info("Created trainee profile '{}' (id {})", user.getUsername(), saved.getId());
        return saved;
    }

    @Transactional
    public Trainee update(Trainee trainee) {
        if (trainee.getId() == null || traineeDao.findById(trainee.getId()).isEmpty()) {
            throw new IllegalArgumentException("Cannot update unknown trainee: " + trainee.getId());
        }
        Trainee saved = traineeDao.update(trainee);
        log.info("Updated trainee profile (id {})", saved.getId());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        traineeDao.deleteById(id);
        log.info("Deleted trainee with id {}", id);
    }

    @Transactional(readOnly = true)
    public Optional<Trainee> findById(Long id) {
        return traineeDao.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Trainee> findByUsername(String username) {
        return traineeDao.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<Trainee> findAll() {
        return traineeDao.findAll();
    }

    /**
     * Returns true if the username and password match a trainee.
     */
    @Transactional(readOnly = true)
    public boolean authenticate(String username, String password) {
        return traineeDao.findByUsername(username)
                .map(trainee -> trainee.getUser().getPassword().equals(password))
                .orElse(false);
    }

    /**
     * Returns the trainee with this username after the credentials are checked.
     */
    @Transactional(readOnly = true)
    public Trainee getByUsername(String username, String password) {
        Trainee trainee = authenticated(username, password);
        log.info("Selected trainee profile '{}'", username);
        return trainee;
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        ValidationUtils.requireText(newPassword, "New password");
        Trainee trainee = authenticated(username, oldPassword);
        trainee.getUser().setPassword(newPassword);
        traineeDao.update(trainee);
        log.info("Changed password for trainee '{}'", username);
    }

    /**
     * Updates the profile fields of an authenticated trainee.
     */
    @Transactional
    public Trainee updateProfile(String username, String password,
                                 String firstName, String lastName,
                                 LocalDate dateOfBirth, String address) {
        ValidationUtils.requireText(firstName, "First name");
        ValidationUtils.requireText(lastName, "Last name");

        Trainee trainee = authenticated(username, password);
        trainee.getUser().setFirstName(firstName);
        trainee.getUser().setLastName(lastName);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        Trainee saved = traineeDao.update(trainee);
        log.info("Updated trainee profile '{}'", username);
        return saved;
    }

    /**
     * Flips the active flag of an authenticated trainee. This action is not
     * idempotent: each call switches the profile to the opposite state.
     */
    @Transactional
    public boolean toggleActivation(String username, String password) {
        Trainee trainee = authenticated(username, password);
        boolean active = !trainee.getUser().isActive();
        trainee.getUser().setActive(active);
        traineeDao.update(trainee);
        log.info("Trainee '{}' active status set to {}", username, active);
        return active;
    }

    /**
     * Hard-deletes an authenticated trainee. Its trainings are removed first so
     * the profile can be deleted with its trainer links.
     */
    @Transactional
    public void deleteByUsername(String username, String password) {
        Trainee trainee = authenticated(username, password);
        trainingDao.deleteByTrainee(trainee);
        trainee.getTrainers().clear();
        traineeDao.delete(trainee);
        log.info("Deleted trainee '{}'", username);
    }

    private Trainee authenticated(String username, String password) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Unknown trainee: " + username));
        if (!trainee.getUser().getPassword().equals(password)) {
            throw new AuthenticationException("Invalid credentials for trainee: " + username);
        }
        return trainee;
    }
}
