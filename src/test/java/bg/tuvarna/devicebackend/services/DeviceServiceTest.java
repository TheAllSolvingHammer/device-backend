package bg.tuvarna.devicebackend.services;


import bg.tuvarna.devicebackend.controllers.execptions.CustomException;
import bg.tuvarna.devicebackend.controllers.execptions.ErrorCode;
import bg.tuvarna.devicebackend.models.dtos.DeviceCreateVO;
import bg.tuvarna.devicebackend.models.entities.Device;
import bg.tuvarna.devicebackend.models.entities.Passport;
import bg.tuvarna.devicebackend.models.entities.User;
import bg.tuvarna.devicebackend.repositories.DeviceRepository;
import bg.tuvarna.devicebackend.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
public class DeviceServiceTest {
    @Autowired
    private DeviceService deviceService;
    @MockBean
    private DeviceRepository deviceRepository;
    @MockBean
    private PassportService passportService;
    @MockBean
    private UserRepository userRepository;

    @Test
    void registerNewDevice(){
        String serialNumber = "SN111";
        LocalDate dateOfPurchase = LocalDate.now();
        Long userId = 1L;
        DeviceCreateVO createVO = new DeviceCreateVO(serialNumber,dateOfPurchase,userId);
        User newUser = new User();
        Passport mockPassport = new Passport();
        mockPassport.setWarrantyMonths(24);

        when(deviceRepository.findById(serialNumber)).thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.of(newUser));
        when(passportService.findPassportBySerialId("SN111")).thenReturn(mockPassport);

        deviceService.registerNewDevice(createVO);
        // servica ne trqbva da e MOCKBEAN!!!
        verify(deviceRepository, times(1)).save(any(Device.class));

    }

    @Test
    void registerNewDeviceUserNotFoundAndThrowException(){
        String serialNumber = "SN111";
        LocalDate dateOfPurchase = LocalDate.now();
        Long userId = 2L;
        DeviceCreateVO createVO = new DeviceCreateVO(serialNumber,dateOfPurchase,userId);

        when(deviceRepository.findById(anyString())).thenReturn(Optional.empty());

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> deviceService.registerNewDevice(createVO)
        );

        assertEquals(ErrorCode.EntityNotFound, exception.getErrorCode());
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void registerNewDeviceDeviceNotFoundAndThrowException(){
        String serialNumber = "SN111";
        LocalDate dateOfPurchase = LocalDate.now();
        Long userId = 2L;
        DeviceCreateVO createVO = new DeviceCreateVO(serialNumber,dateOfPurchase,userId);

        Device existingDevice = new Device();
        when(deviceRepository.findById(serialNumber)).thenReturn(Optional.of(existingDevice));

        CustomException exception = assertThrows(
                CustomException.class,
                () -> deviceService.registerNewDevice(createVO)
        );

        assertEquals(ErrorCode.AlreadyExists, exception.getErrorCode());
    }

    @Test
    void deleteDeviceConstraintViolationShouldThrowException() {
        String serial = "SN123";
        doThrow(new RuntimeException("Constraint violation"))
                .when(deviceRepository).deleteBySerialNumber(serial);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> deviceService.deleteDevice(serial)
        );

        assertEquals("Renovations exits", exception.getMessage());
    }
}
