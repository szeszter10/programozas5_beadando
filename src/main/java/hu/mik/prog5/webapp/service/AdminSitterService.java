package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.entity.Sitter;
import hu.mik.prog5.webapp.repository.SitterRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminSitterService {

    private final SitterRepository sitterRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public void setApproved(Long sitterId, boolean approved) {
        Sitter sitter = sitterRepository.findById(sitterId)
                .orElseThrow(() -> new EntityNotFoundException("Sitter nem található ezzel az ID-val: " + sitterId));
        sitter.setApproved(approved);
    }

    //adminhoz minden sitter listázás
    @Transactional(readOnly = true)
    public List<SitterDTO> listAllSitters() {
        return sitterRepository.findAll()
                .stream()
                .map(s -> {
                    SitterDTO dto = modelMapper.map(s, SitterDTO.class);
                    dto.setUsername(s.getUser().getUsername());
                    return dto;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SitterDTO loadSitter(Long id) {
        Sitter s = sitterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sitter nem található ezzel az ID-val: " + id));

        SitterDTO dto = modelMapper.map(s, SitterDTO.class);
        dto.setUsername(s.getUser().getUsername());
        return dto;
    }
}
