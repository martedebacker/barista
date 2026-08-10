package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputVestigingDTO;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.VestigingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VestigingServiceTest {

    @Mock
    private VestigingRepository repository;

    @Mock
    private BaristaRepository baristaRepository;

    private VestigingService service() {
        return new VestigingService(repository, baristaRepository);
    }

    @Test
    void dubbeleNaamStadCombinatieWordtGeweigerd() {
        InputVestigingDTO dto = new InputVestigingDTO("Centrum", "Gent", 10);
        when(repository.existsByNaamIgnoreCaseAndStadIgnoreCase("Centrum", "Gent")).thenReturn(true);

        assertThatThrownBy(() -> service().addVestiging(dto))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("bestaat al");

        verify(repository, never()).save(any());
    }

    @Test
    void nieuweUniekeVestigingWordtOpgeslagen() {
        InputVestigingDTO dto = new InputVestigingDTO("Station", "Gent", 20);
        when(repository.existsByNaamIgnoreCaseAndStadIgnoreCase("Station", "Gent")).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service().addVestiging(dto);

        verify(repository).save(any());
    }
}