package userService.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import userService.entity.User;
import userService.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    // retry counter
    private int retryCount = 1;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody User user) {
        return userService.saveUser(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{userId}")
    @CircuitBreaker(name = "ratingHotelBreaker", fallbackMethod = "ratingHotelFallback")
    @Retry(name = "ratingHotelService", fallbackMethod = "ratingHotelFallback")
    @RateLimiter(name = "userRateLimiter",fallbackMethod ="ratingHotelFallback")
    public User getUser(@PathVariable String userId) {
        logger.info("Retry attempt: {}", retryCount++);
        return userService.getUser(userId);
    }

    public User ratingHotelFallback(String userId, Exception ex) {

        logger.info("Fallback executed because service is down: {}", ex.getMessage());

        User user = new User();
        user.setUserId("0000");
        user.setName("Dummy User");
        user.setEmail("dummy@gmail.com");
        user.setAbout("Service unavailable");

        return user;
    }
}