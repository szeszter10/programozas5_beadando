package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.dto.AvailabilityDTO;
import hu.mik.prog5.webapp.dto.AvailabilitySaveDTO;
import hu.mik.prog5.webapp.entity.Availability;
import hu.mik.prog5.webapp.entity.Sitter;
import hu.mik.prog5.webapp.repository.AvailabilityRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SitterAvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final SitterService sitterService;
    private final ModelMapper modelMapper;

    //Bejelentkezett sitter heti időpontjai

    @Transactional(readOnly = true)
    public List<AvailabilityDTO> listMyAvailability(String username) {
        Sitter sitter = sitterService.loadEntityByUsername(username);

        return availabilityRepository.findBySitter(sitter).stream()
                .map(a -> {
                    AvailabilityDTO dto = modelMapper.map(a, AvailabilityDTO.class);
                    dto.setSitterId(sitter.getId());
                    return dto;
                })
                .toList();
    }

    //új idpont felvitele
    @Transactional
    public AvailabilityDTO addAvailability(String username, AvailabilitySaveDTO saveDto) {
        Sitter sitter = sitterService.loadEntityByUsername(username);

        // üzleti validáció
        if (!saveDto.getFromTime().isBefore(saveDto.getToTime())) {
            throw new IllegalArgumentException("kezdőidőponttal kell kezdeni");
        }

        Availability availability = modelMapper.map(saveDto, Availability.class);
        availability.setId(null); // CREATE
        availability.setSitter(sitter);

        Availability saved = availabilityRepository.save(availability);

        AvailabilityDTO dto = modelMapper.map(saved, AvailabilityDTO.class);
        dto.setSitterId(sitter.getId());
        return dto;
    }

    // elérhető időpont törlése
    @Transactional
    public void deleteAvailability(String username, Long availabilityId) {
        Sitter sitter = sitterService.loadEntityByUsername(username);

        Availability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Időont nem található ezzel az ID-val: " + availabilityId));

        availabilityRepository.deleteById(availabilityId);
    }
}