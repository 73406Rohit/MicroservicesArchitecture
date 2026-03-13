package userService.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    private String userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String about;

    @Transient
    private List<Rating> ratings;

    public void setUserId(String number) {
    }

    public void setName(String dummyUser) {
    }

    public void setEmail(String mail) {
    }

    public void setAbout(String serviceUnavailable) {
    }

    public String getUserId() {
        return userId;
    }

    public void setRatings(List<Rating> ratingList) {
    }
}