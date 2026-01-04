package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.dto.OwnerDTO;
import hu.mik.prog5.webapp.dto.OwnerSaveDTO;
import hu.mik.prog5.webapp.entity.Owner;
import hu.mik.prog5.webapp.repository.OwnerRepository;
import hu.mik.prog5.webapp.repository.UserAccountRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final UserAccountRepository userAccountRepository;
    private final ModelMapper modelMapper;

    @Transactional(readOnly = true)
    public Owner loadEntityByUsername(String username) {
        return ownerRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Gazda nem található ezzel a user-rel: " + username));
    }

    @Transactional(readOnly = true)
    public OwnerDTO loadMyOwner(String username) {
        Owner owner = loadEntityByUsername(username);
        OwnerDTO dto = modelMapper.map(owner, OwnerDTO.class);
        dto.setUsername(owner.getUser().getUsername());
        return dto;
    }

    @Transactional
    public OwnerDTO saveOrUpdateMyOwner(String username, OwnerSaveDTO saveDto) {
        Owner owner = ownerRepository.findByUserUsername(username)
                .orElseGet(() -> {
                    var ua = userAccountRepository.findByUsername(username)
                            .orElseThrow(() -> new EntityNotFoundException("ehhez a usernamhez nem található fiók " + username));
                    Owner o = new Owner();
                    o.setUser(ua);
                    return o;
                });

        modelMapper.map(saveDto, owner);
        Owner saved = ownerRepository.save(owner);

        OwnerDTO dto = modelMapper.map(saved, OwnerDTO.class);
        dto.setUsername(saved.getUser().getUsername());
        return dto;
    }

}
