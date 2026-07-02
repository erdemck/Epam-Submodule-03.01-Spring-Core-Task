package com.epam.gym.service;

import com.epam.gym.dao.TrainerDao;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private TrainerDao trainerDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }

    public Trainer create(String firstName, String lastName, TrainingType specialization) {
        Trainer trainer = new Trainer(firstName, lastName, specialization);
        trainer.setUsername(usernameGenerator.generate(firstName, lastName,
                candidate -> trainerDao.findByUsername(candidate).isPresent()));
        trainer.setPassword(passwordGenerator.generate());
        trainer.setActive(true);
        Trainer saved = trainerDao.save(trainer);
        log.info("Created trainer profile '{}' (id {})", saved.getUsername(), saved.getUserId());
        return saved;
    }

    public Trainer update(Trainer trainer) {
        if (trainer.getUserId() == null || trainerDao.findById(trainer.getUserId()).isEmpty()) {
            throw new IllegalArgumentException("Cannot update unknown trainer: " + trainer.getUserId());
        }
        Trainer saved = trainerDao.save(trainer);
        log.info("Updated trainer profile '{}' (id {})", saved.getUsername(), saved.getUserId());
        return saved;
    }

    public Optional<Trainer> findById(Long id) {
        return trainerDao.findById(id);
    }

    public Optional<Trainer> findByUsername(String username) {
        return trainerDao.findByUsername(username);
    }

    public List<Trainer> findAll() {
        return trainerDao.findAll();
    }
}
