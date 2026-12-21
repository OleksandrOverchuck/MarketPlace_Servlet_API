package pl.jollycart.rating;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import pl.jollycart.offer.OfferDao;
import pl.jollycart.user.UserDao;

class UserRatingServiceTest {
    @Test void rejectsStarsOutsideOneToFiveBeforeDatabaseAccess() {
        UserRatingDao ratings=mock(UserRatingDao.class);
        UserRatingService service=new UserRatingService(ratings,mock(UserDao.class),mock(OfferDao.class));
        assertThrows(IllegalArgumentException.class,()->service.rate(2L,null,0));
        assertThrows(IllegalArgumentException.class,()->service.rate(2L,null,6));
        verifyNoInteractions(ratings);
    }
}
