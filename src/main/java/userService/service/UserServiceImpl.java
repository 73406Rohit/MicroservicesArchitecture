package userService.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import userService.entity.Hotel;
import userService.entity.Rating;
import userService.entity.User;
import userService.exsternal.services.HotelService;
import userService.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final HotelService hotelService;
    private final RestTemplate restTemplate;
    private final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    public UserServiceImpl(UserRepository userRepository, HotelService hotelService, RestTemplate restTemplate) {
        this.userRepository = userRepository;
        this.hotelService = hotelService;
        this.restTemplate = restTemplate;
    }

    @Override
    public User saveUser(User user) {
        user.setUserId(UUID.randomUUID().toString());
        logger.info("Saving new user with id: {}", user.getUserId());
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        logger.info("Fetching all users");
        return userRepository.findAll();
    }

    @Override
    public User getUser(String userId) {
        logger.info("Fetching user with id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        List<Rating> ratingList = new ArrayList<>();
        try {
            // Fetch ratings from Rating Service
            var response = restTemplate.exchange(
                    "http://RATINGSERVICE/ratings/users/" + userId,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Rating>>() {}
            );

            ratingList = response.getBody();

            // Fetch hotel info for each rating
            for (Rating rating : ratingList) {
                try {
                    Hotel hotel = hotelService.getHotel(rating.getHotelId());
                    rating.setHotel(hotel);
                } catch (Exception e) {
                    logger.error("Error fetching hotel for rating {}: {}", rating.getRatingId(), e.getMessage());
                }
            }

        } catch (Exception e) {
            logger.error("Error fetching ratings for user {}: {}", userId, e.getMessage());
        }

        user.setRatings(ratingList);
        return user;
    }
}