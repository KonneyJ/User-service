package org.userservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestTemplate;
import org.userservice.dao.UserDAO;
import org.userservice.dto.UserDto;
import org.userservice.mapper.UserMapper;
import org.userservice.model.UserEntity;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper mapper;
    private final UserDAO userDAO;

    // Создание пользователя
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackCreateUser")
    @Override
    public UserDto createUser(UserDto user) {
        log.info("Получение запроса на создание пользователя в слое сервис {}", user);

        return mapper.toUserDto(userDAO.createUser(mapper.toUser(user)));
    }

    // Обновление пользователя
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackUpdateUser")
    @Override
    public UserDto updateUser(int id, UserDto user) {
        log.info("Получение запроса на обновление пользователя в слое сервис {}", user);

        return mapper.toUserDto(userDAO.updateUser(id, mapper.toUser(user)));
    }

    // Удлаение пользователя по id
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackDeleteUser")
    @Override
    public boolean deleteUser(int id) {
        log.info("Получение запроса на удаление пользователя в слое сервис с id {}", id);

        return userDAO.deleteUser(id);
    }

    // Получение пользователя по id
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackGetUserById")
    @Override
    public UserDto getUserById(int id) {
        log.info("Получение запроса на получение пользователя в слое сервис с id {}", id);

        return mapper.toUserDto(userDAO.getUserById(id));
    }

    // Получение списка всех пользователей
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackGetAllUsers")
    @Override
    public Collection<UserDto> getAllUsers() {
        log.info("Получение запроса на получение списка всех пользователей в слое сервис");
        Collection<UserEntity> users = userDAO.getAllUsers();

        return users.stream()
                .map(UserMapper::toUserDto)
                .collect(Collectors.toList());
    }

    // Fallback-метод для метода createUser
    public String fallbackCreateUser(UserDto user, Throwable throwable) {
        System.out.println("Circuit Breaker fallback: " + throwable.getMessage());
        return "User " + user + " not available to create (fallback)";

    }

    // Fallback-метод для метода updateUser
    public String fallbackUpdateUser(int id, UserDto user, Throwable throwable) {
        System.out.println("Circuit Breaker fallback: " + throwable.getMessage());
        return "User с id = " + id + " with body " + user + " not available to update (fallback)";
    }

    // Fallback-метод для метода getUserById
    public String fallbackGetUserById(int id, Throwable throwable) {
        System.out.println("Circuit Breaker fallback: " + throwable.getMessage());
        return "User " + id + " not available (fallback)";
    }

    // Fallback-метод для метода deleteUser
    public String fallbackDeleteUser(int id, Throwable throwable) {
        System.out.println("Circuit Breaker fallback: " + throwable.getMessage());
        return "User " + id + " not available to delete (fallback)";

    }

    // Fallback-метод для метода getAllUsers
    public String fallbackGetAllUsers(Throwable throwable) {
        System.out.println("Circuit Breaker fallback: " + throwable.getMessage());
        return "Users not available (fallback)";
    }
}
