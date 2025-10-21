package bg.tuvarna.devicebackend.services;

import bg.tuvarna.devicebackend.controllers.execptions.CustomException;
import bg.tuvarna.devicebackend.models.dtos.UserCreateVO;
import bg.tuvarna.devicebackend.models.entities.User;
import bg.tuvarna.devicebackend.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
public class UserServiceTest {
    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;
    @MockBean
    private DeviceService deviceService;
    @Autowired
    private UserService userService;

    @Test
    void registerUserTest() {
        UserCreateVO createVO = new UserCreateVO(
                "Ivan",
                "123",
                "non@example.com",
                "088888888",
                "Mir 2",
                LocalDate.now(),
                "1232"
        );
        User user = new User();
        user.setPhone("1234444");
        when(userRepository.getByEmail("non@example.com")).thenReturn(user);
        when(deviceService.findDevice(anyString())).thenReturn(null);

        CustomException exception = assertThrows(
                CustomException.class,
                ()->userService.register(createVO)
        );
    }
}