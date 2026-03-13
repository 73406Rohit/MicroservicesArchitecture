package userService.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rating {

    private String ratingId;
    private String userId;
    private String hotelId;
    private int rating;
    private String feedback;

    private Hotel hotel;

    public String getHotelId() {
        return hotelId;
    }

    public void setHotel(Hotel hotel) {
    }

    public String getRatingId() {
        return ratingId;
    }
}