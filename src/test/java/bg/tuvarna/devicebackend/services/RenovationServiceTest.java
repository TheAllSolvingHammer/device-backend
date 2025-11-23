package bg.tuvarna.devicebackend.services;

import bg.tuvarna.devicebackend.models.dtos.RenovationCreateVO;
import bg.tuvarna.devicebackend.models.entities.Device;
import bg.tuvarna.devicebackend.models.entities.Renovation;
import bg.tuvarna.devicebackend.repositories.RenovationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;

import static org.mockito.Mockito.*;

@SpringBootTest
public class RenovationServiceTest {
    @Autowired
    private RenovationService renovationService;
    @MockBean
    private RenovationRepository renovationRepository;

    @MockBean
    private DeviceService deviceService;

    @Test
    public void testRenovation() {

        RenovationCreateVO createVO = new RenovationCreateVO("S1N1","Cool description", LocalDate.now());
        when(deviceService.isDeviceExists("S1N1")).thenReturn(new Device());

        renovationService.save(createVO);
        verify(renovationRepository, times(1)) .save(any(Renovation.class));
    }
}
