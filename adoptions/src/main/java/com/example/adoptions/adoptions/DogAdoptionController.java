package com.example.adoptions.adoptions;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.annotation.Id;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collection;

@Controller
@ResponseBody
class DogAdoptionController {

    private final DogAdoptionService dogAdoptionService;

    DogAdoptionController(DogAdoptionService dogAdoptionService) {
        this.dogAdoptionService = dogAdoptionService;
    }

    @GetMapping("/dogs")
    Collection<Dog> dogs(Principal principal) {
        return this.dogAdoptionService.dogs(principal.getName());
    }

    @PostMapping("/dogs/{dogId}/adoptions")
    void adopt(@PathVariable int dogId, @RequestParam String owner) {
        this.dogAdoptionService.adopt(dogId, owner);
    }
}


@Service
@Transactional
class DogAdoptionService {

    private final DogRepository repository;
    private final ApplicationEventPublisher applicationEventPublisher;

    DogAdoptionService(DogRepository repository, ApplicationEventPublisher applicationEventPublisher) {
        this.repository = repository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    Collection<Dog> dogs(String owner) {
        return repository.findByOwner(owner);
    }

    void adopt(int dogId, String owner) {
        this.repository.findById(dogId).ifPresent(dog -> {
            var updated = this.repository.save(new Dog(dogId, dog.name(), owner, dog.description()));
            this.applicationEventPublisher.publishEvent(new DogAdoptedEvent(dogId));
            System.out.println("adopted " + updated);
        });
    }
}

interface DogRepository extends ListCrudRepository<Dog, Integer> {

    Collection<Dog> findByOwner(String owner);
}

// look mom, no Lombok!!
record Dog(@Id int id, String name, String owner, String description) {
}