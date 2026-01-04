package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.dto.DogDTO;
import hu.mik.prog5.webapp.dto.DogSaveDTO;
import hu.mik.prog5.webapp.entity.Dog;
import hu.mik.prog5.webapp.entity.Owner;
import hu.mik.prog5.webapp.repository.DogRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DogService {

    private final DogRepository dogRepository;
    private final OwnerService ownerService;
    private final ModelMapper modelMapper;

    @Transactional(readOnly = true)
    public List<DogDTO> listMyDogs(String username) {
        Owner owner = ownerService.loadEntityByUsername(username);
        return dogRepository.findByOwner(owner).stream()
                .map(d -> {
                    DogDTO dto = modelMapper.map(d, DogDTO.class);
                    dto.setOwnerId(owner.getId());
                    return dto;
                })
                .toList();
    }

    @Transactional
    public DogDTO addDog(String username, DogSaveDTO saveDto) {
        Owner owner = ownerService.loadEntityByUsername(username);

        Dog dog = modelMapper.map(saveDto, Dog.class);
        dog.setId(null);
        dog.setOwner(owner);

        Dog saved = dogRepository.save(dog);

        DogDTO dto = modelMapper.map(saved, DogDTO.class);
        dto.setOwnerId(owner.getId());
        return dto;
    }

    @Transactional
    public DogDTO editMyDog(String username, Long dogId, DogSaveDTO saveDto) {
        Owner owner = ownerService.loadEntityByUsername(username);

        Dog dog = dogRepository.findById(dogId)
                .orElseThrow(() -> new EntityNotFoundException("A kutya nem található ezzel az ID-val: " + dogId));

        // jogosultság: csak saját kutyát törölhet
        if (!dog.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("Csak a saját kutyát lehet módosítani.");
        }

        modelMapper.map(saveDto, dog);
        Dog saved = dogRepository.save(dog);

        DogDTO dto = modelMapper.map(saved, DogDTO.class);
        dto.setOwnerId(owner.getId());
        return dto;
    }

    @Transactional
    public void deleteMyDog(String username, Long dogId) {
        Owner owner = ownerService.loadEntityByUsername(username);

        Dog dog = dogRepository.findById(dogId)
                .orElseThrow(() -> new EntityNotFoundException("A kutya nem található ezzel az ID-val: " + dogId));

        if (!dog.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("Csak a saját kutyát lehet törölni.");
        }

        dogRepository.deleteById(dogId);
    }
}
