package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.dto.SitterDTO;
import hu.mik.prog5.webapp.dto.SitterSaveDTO;
import hu.mik.prog5.webapp.entity.Sitter;
import hu.mik.prog5.webapp.repository.SitterRepository;
import hu.mik.prog5.webapp.repository.UserAccountRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SitterService {

    private final SitterRepository sitterRepository;
    private final UserAccountRepository userAccountRepository;
    private final ModelMapper modelMapper;

    @Transactional(readOnly = true)
    public Sitter loadEntityByUsername(String username) {
        return sitterRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Nem található a sitterhez tartózó user: " + username));
    }

    @Transactional
    public SitterDTO saveOrUpdateMySitter(String username, SitterSaveDTO saveDto) {
        Sitter sitter = sitterRepository.findByUserUsername(username)
                .orElseGet(() -> {
                    var ua = userAccountRepository.findByUsername(username)
                            .orElseThrow(() -> new EntityNotFoundException("User nem található: " + username));
                    Sitter s = new Sitter();
                    s.setUser(ua);
                    s.setApproved(false); // csak admin állíthatja
                    return s;
                });

        Boolean approved = sitter.getApproved();

        modelMapper.map(saveDto, sitter);

        sitter.setApproved(approved != null ? approved : Boolean.FALSE);

        Sitter saved = sitterRepository.save(sitter);

        SitterDTO dto = modelMapper.map(saved, SitterDTO.class);
        dto.setUsername(saved.getUser().getUsername());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<SitterDTO> listApprovedSitters() {
        return sitterRepository.findByApprovedTrue()
                .stream()
                .map(s -> {
                    SitterDTO dto = modelMapper.map(s, SitterDTO.class);
                    dto.setUsername(s.getUser().getUsername());
                    return dto;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SitterDTO> listApprovedSittersByCity(String city) {
        return sitterRepository.findByCityAndApprovedTrue(city)
                .stream()
                .map(s -> {
                    SitterDTO dto = modelMapper.map(s, SitterDTO.class);
                    dto.setUsername(s.getUser().getUsername());
                    return dto;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SitterDTO loadOrEmptyMySitter(String username) {
        return sitterRepository.findByUserUsername(username)
                .map(sitter -> {
                    SitterDTO dto = modelMapper.map(sitter, SitterDTO.class);
                    dto.setUsername(sitter.getUser().getUsername());
                    return dto;
                })
                .orElseGet(() -> {
                    SitterDTO dto = new SitterDTO();
                    dto.setUsername(username);
                    dto.setApproved(false);
                    return dto;
                });
    }

}
