package com.epam.gym.service;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.UserDao;
import com.epam.gym.model.Trainee;
import com.epam.gym.model.User;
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
    private final UserDao userDao;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    @Autowired
    public TraineeService(TraineeDao traineeDao,
                          UserDao userDao,
                          UsernameGenerator usernameGenerator,
                          PasswordGenerator passwordGenerator) {
        this.traineeDao = traineeDao;
        this.userDao = userDao;
        this.usernameGenerator = usernameGenerator;
        this.passwordGenerator = passwordGenerator;
    }

    @Transactional
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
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
}
