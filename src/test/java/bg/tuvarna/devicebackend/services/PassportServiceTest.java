package bg.tuvarna.devicebackend.services;

import bg.tuvarna.devicebackend.controllers.execptions.CustomException;
import bg.tuvarna.devicebackend.models.dtos.PassportVO;
import bg.tuvarna.devicebackend.models.entities.Passport;
import bg.tuvarna.devicebackend.repositories.PassportRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class PassportServiceTest {
    @MockBean
    private PassportRepository passportRepository;

    @Autowired
    private PassportService passportService;

    @Test
    void testPassportSave(){
        PassportVO vo = new PassportVO(
                null,
                "BG",
                "P1",
                "M1",
                36,
                2,
                3
        );

        when(passportRepository.findByFromSerialNumberBetween("BG", 1, 4))
                .thenReturn(List.of());

        passportService.save(vo);

        verify(passportRepository, times(1)).save(any(Passport.class));
    }

    @Test
    void saveThrowExceptionWhenSerialConflictOnCreate() {

        Passport existing = Passport.builder()
                .id(99L)
                .model("M1")
                .serialPrefix("BG")
                .fromSerialNumber(2)
                .toSerialNumber(3)
                .name("P1")
                .warrantyMonths(3*12)
                .build();

        PassportVO vo = new PassportVO(
                null,
                "P1",
                "M1",
                "BG",
                36,
                2,
                3
        );

        when(passportRepository.findByFromSerialNumberBetween(
                eq("BG"), eq(2), eq(3)
        )).thenReturn(List.of(existing));

        CustomException ex = assertThrows(
                CustomException.class,
                () -> passportService.save(vo)
        );

        assertEquals("Serial number already exists", ex.getMessage());
        verify(passportRepository, never()).save(any());

    }
}
