package com.epam.gym.service;

import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.TrainingTypeDao;
import com.epam.gym.dao.UserDao;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.TrainingType;
import com.epam.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private final TrainerDao trainerDao;
    private final TrainingTypeDao trainingTypeDao;
    private final UserDao userDao;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    @Autowired
    public TrainerService(TrainerDao trainerDao,
                          TrainingTypeDao trainingTypeDao,
                          UserDao userDao,
                          UsernameGenerator usernameGenerator,
                          PasswordGenerator passwordGenerator) {
        this.trainerDao = trainerDao;
        this.trainingTypeDao = trainingTypeDao;
        this.userDao = userDao;
        this.usernameGenerator = usernameGenerator;
        this.passwordGenerator = passwordGenerator;
    }

    @Transactional
    public Trainer create(String firstName, String lastName, String specializationName) {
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
}
