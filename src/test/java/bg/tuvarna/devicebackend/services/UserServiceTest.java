package bg.tuvarna.devicebackend.services;

import bg.tuvarna.devicebackend.controllers.execptions.CustomException;
import bg.tuvarna.devicebackend.controllers.execptions.ErrorCode;
import bg.tuvarna.devicebackend.models.dtos.ChangePasswordVO;
import bg.tuvarna.devicebackend.models.dtos.UserCreateVO;
import bg.tuvarna.devicebackend.models.dtos.UserListing;
import bg.tuvarna.devicebackend.models.dtos.UserUpdateVO;
import bg.tuvarna.devicebackend.models.entities.Device;
import bg.tuvarna.devicebackend.models.entities.User;
import bg.tuvarna.devicebackend.models.enums.UserRole;
import bg.tuvarna.devicebackend.repositories.UserRepository;
import bg.tuvarna.devicebackend.utils.CustomPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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

    @Test
    void registerRollbackUserWhenDeviceRegistrationFails() {
        UserCreateVO createVO = new UserCreateVO(
                "Vanko 1"
                , "password123"
                , "vanko@gmail.com"
                , "0888123123"
                , "mazeclub varna"
                , LocalDate.now()
                , "SNFAIL"

        );

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(createVO.email());

        when(userRepository.getByEmail(anyString())).thenReturn(null);
        when(userRepository.getByPhone(anyString())).thenReturn(null);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        doThrow(new CustomException("Invalid serial", ErrorCode.Failed))
                .when(deviceService).registerDevice(eq("SNFAIL"), any(), any());

        assertThrows(CustomException.class, () -> userService.register(createVO));

        verify(userRepository, times(1)).delete(any(User.class));
    }

    @Test
    void registerSuccess() {
        UserCreateVO createVO = new UserCreateVO(
                "Vanko 1"
                , "password123"
                , "vanko@gmail.com"
                , "0888123123"
                , "mazeclub varna"
                , LocalDate.now()
                , "SNOK"

        );

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("vanko@gmail.com");

        when(userRepository.getByEmail(anyString())).thenReturn(null);
        when(userRepository.getByPhone(anyString())).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password_example");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        //!!!!!!!!!!!!!!!!!!!!!!!!!!!! tova fixna nqkaksi problema s testa mi
        clearInvocations(userRepository);

        userService.register(createVO);


        verify(userRepository, times(1)).save(any(User.class));
        verify(deviceService, times(1)).registerDevice(eq("SNOK"), any(), any());
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void updatePasswordThrowExceptionWhenOldPasswordDoesNotMatch() {
        Long userId = 1L;
        ChangePasswordVO passwordVO = new ChangePasswordVO("passold", "passnew");

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setPassword("$2a$12$vXmLJUu3j6drurl/Fa6hrufT31sTybi4YopHWlUYp.Z3rXbBmpyu2");

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        when(passwordEncoder.matches("wrong_old", "actual_hashed_password")).thenReturn(false);

        CustomException exception = assertThrows(CustomException.class,
                () -> userService.updatePassword(userId, passwordVO));

        Assertions.assertEquals("Old password didn't match", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_ShouldThrowException_IfUserIsAdmin() {
        UserUpdateVO updateVO = new UserUpdateVO(1L, "New Name", "New Addr", "0888", "new@gmail.com");

        User adminUser = new User();
        adminUser.setRole(UserRole.ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));


        CustomException exception = assertThrows(CustomException.class,
                () -> userService.updateUser(updateVO));

        Assertions.assertEquals("Admin password can't be changed", exception.getMessage());
    }


    //getBy testove i podobni

    @Test
    void getUserById_ShouldReturnUser_WhenExists() {
        User user = new User();
        user.setId(10L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));

        User found = userService.getUserById(10L);
        Assertions.assertEquals(10L, found.getId());
    }

    @Test
    void getUserById_ShouldThrow_WhenNotFound() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        CustomException ex = assertThrows(
                CustomException.class,
                () -> userService.getUserById(999L)
        );

        Assertions.assertEquals("User not found", ex.getMessage());
    }

    @Test
    void getUserByUsername_ShouldReturnUser_WhenExists() {
        User user = new User();
        user.setEmail("email@example.com");

        when(userRepository.findByEmailOrPhone("email@example.com"))
                .thenReturn(Optional.of(user));

        User found = userService.getUserByUsername("email@example.com");

        Assertions.assertEquals("email@example.com", found.getEmail());
    }

    @Test
    void getUserByUsername_ShouldThrow_WhenNotFound() {
        when(userRepository.findByEmailOrPhone(anyString()))
                .thenReturn(Optional.empty());

        CustomException ex = assertThrows(
                CustomException.class,
                () -> userService.getUserByUsername("unknown")
        );

        Assertions.assertEquals("User not found", ex.getMessage());
    }

    @Test
    void updateUser_ShouldUpdateSuccessfully() {
        User existing = new User();
        existing.setId(5L);
        existing.setRole(UserRole.USER);
        existing.setEmail("old@gmail.com");
        existing.setPhone("0888");

        UserUpdateVO vo = new UserUpdateVO(5L, "New Name", "New Addr", "0999", "new@gmail.com");

        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(userRepository.getByEmail("new@gmail.com")).thenReturn(null);
        when(userRepository.getByPhone("0999")).thenReturn(null);

        userService.updateUser(vo);

        verify(userRepository, times(1)).save(existing);
        Assertions.assertEquals("New Name", existing.getFullName());
        Assertions.assertEquals("0999", existing.getPhone());
        Assertions.assertEquals("new@gmail.com", existing.getEmail());
    }

    @Test
    void updateUser_ShouldThrow_WhenEmailTaken() {
        User existing = new User();
        existing.setId(5L);
        existing.setRole(UserRole.USER);
        existing.setEmail("old@gmail.com");

        UserUpdateVO vo = new UserUpdateVO(5L, "Test", "Addr", "0888", "taken@gmail.com");

        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(userRepository.getByEmail("taken@gmail.com")).thenReturn(new User());

        CustomException ex = assertThrows(
                CustomException.class,
                () -> userService.updateUser(vo)
        );

        Assertions.assertEquals("Email already taken", ex.getMessage());
    }

    @Test
    void updateUser_ShouldThrow_WhenPhoneTaken() {
        User existing = new User();
        existing.setId(5L);
        existing.setRole(UserRole.USER);
        existing.setPhone("1111");

        UserUpdateVO vo = new UserUpdateVO(5L, "Test", "Addr", "2222", "mail@gmail.com");

        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(userRepository.getByEmail("mail@gmail.com")).thenReturn(null);
        when(userRepository.getByPhone("2222")).thenReturn(new User());

        CustomException ex = assertThrows(
                CustomException.class,
                () -> userService.updateUser(vo)
        );

        Assertions.assertEquals("Phone already taken", ex.getMessage());
    }

    @Test
    void updatePassword_ShouldUpdateSuccessfully() {
        Long userId = 3L;
        ChangePasswordVO vo = new ChangePasswordVO("old123", "new456");

        User existing = new User();
        existing.setId(userId);
        existing.setRole(UserRole.USER);
        existing.setPassword("encrypted");

        when(userRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("old123", "encrypted")).thenReturn(true);
        when(passwordEncoder.encode("new456")).thenReturn("new_hashed");

        userService.updatePassword(userId, vo);

        verify(userRepository, times(1)).save(existing);
        Assertions.assertEquals("new_hashed", existing.getPassword());
    }

    @Test
    void getUsers_ShouldReturnPagedUsers_WhenNoSearch() {
        Page<User> page = new PageImpl<>(List.of(new User(), new User()));

        when(userRepository.getAllUsers(any(PageRequest.class))).thenReturn(page);

        CustomPage<UserListing> result = userService.getUsers(null, 1, 10);

        Assertions.assertEquals(2, result.getTotalItems());
    }

    @Test
    void getUsers_ShouldFilterDevices_WhenSearchProvided() {
        User user = new User();
        Device d1 = new Device();
        d1.setSerialNumber("SN-KEEP");

        Device d2 = new Device();
        d2.setSerialNumber("OTHER");

        user.setDevices(List.of(d1, d2));

        Page<User> page = new PageImpl<>(List.of(user));

        when(userRepository.searchBy(eq("SN"), any(PageRequest.class))).thenReturn(page);

        CustomPage<UserListing> result = userService.getUsers("SN", 1, 10);

        //getDevices() e devices() :((((
        Assertions.assertEquals(1, result.getItems().getFirst().devices().size());
        Assertions.assertEquals("SN-KEEP", result.getItems().getFirst().devices().getFirst().getSerialNumber());
    }
}