package com.epam.gym.service;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.model.Trainee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);

    private TraineeDao traineeDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }

    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        Trainee trainee = new Trainee(firstName, lastName, dateOfBirth, address);
        trainee.setUsername(usernameGenerator.generate(firstName, lastName,
                candidate -> traineeDao.findByUsername(candidate).isPresent()));
        trainee.setPassword(passwordGenerator.generate());
        trainee.setActive(true);
        Trainee saved = traineeDao.save(trainee);
        log.info("Created trainee profile '{}' (id {})", saved.getUsername(), saved.getUserId());
        return saved;
    }

    public Trainee update(Trainee trainee) {
        if (trainee.getUserId() == null || traineeDao.findById(trainee.getUserId()).isEmpty()) {
            throw new IllegalArgumentException("Cannot update unknown trainee: " + trainee.getUserId());
        }
        Trainee saved = traineeDao.save(trainee);
        log.info("Updated trainee profile '{}' (id {})", saved.getUsername(), saved.getUserId());
        return saved;
    }

    public void delete(Long id) {
        traineeDao.deleteById(id);
        log.info("Deleted trainee with id {}", id);
    }

    public Optional<Trainee> findById(Long id) {
        return traineeDao.findById(id);
    }

    public Optional<Trainee> findByUsername(String username) {
        return traineeDao.findByUsername(username);
    }

    public List<Trainee> findAll() {
        return traineeDao.findAll();
    }
}
