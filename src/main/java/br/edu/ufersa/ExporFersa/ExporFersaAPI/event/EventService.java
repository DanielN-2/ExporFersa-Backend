package br.edu.ufersa.ExporFersa.ExporFersaAPI.event;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import br.edu.ufersa.ExporFersa.ExporFersaAPI.auth.Auth;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.auth.AuthRole;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.shared.exceptions.domainExceptions.DataConflictException;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.shared.exceptions.domainExceptions.EntityNotFoundException;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.shared.exceptions.domainExceptions.ImageNotFoundException;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.shared.exceptions.domainExceptions.InvalidOperationException;


@Service 
class EventService {

    private final EventRepository repository;

    EventService(EventRepository repository) {
        this.repository = repository;
    }

    void ValidateCreateEvent(Event event) {
        if (repository.existsByNameIgnoreCase(event.getName())) {
            throw new DataConflictException("Já existe um evento com o nome " + event.getName() + " cadastrado.");
        };
    }

    void ValidateUpdateEvent(Event oldEvent, Event newEvent) {
        Event existing = repository.findByNameIgnoreCase(newEvent.getName());
        if (existing != null && existing.getId() != newEvent.getId()){
            throw new DataConflictException("Já existe um evento com o nome " + newEvent.getName() + " cadastrado.");
        }

        if (oldEvent.getOperatingDates().startDate().isBefore(LocalDate.now())) {
            throw new InvalidOperationException("Não é possível mudar o evento depois da data de abertura."); 
        }
    }

    void ValidateDeleteEvent(Event event) {
        if (event.getOperatingDates().startDate().isBefore(LocalDate.now())) {
            throw new InvalidOperationException("Não é possível deletar o evento depois de iniciado."); 
        }
    }

    Event ValidateEvent(Optional<Event> event) {
        if (event.isEmpty()) {
            throw new EntityNotFoundException(
                "Não foi possível encontrar o evento."
            );
        }

        return event.get();
    }

    void ValidateAcessEvent(Event event, Auth auth) {
        boolean isGuest = (auth == null || auth.getRole() == AuthRole.GUEST);
        if (isGuest && event.getCategory() != EventCategory.EXTENSAO) {
            throw new AccessDeniedException(
                "Para acessar eventos de ensino ou pesquisa é necessário estar associado à universidade."
            );
        }
    }

    void ValidateAcessListOfEvents(List<Event> events, Auth auth) {
        if (auth == null || auth.getRole() == AuthRole.GUEST) {
            events.removeIf(e -> e.getCategory() != EventCategory.EXTENSAO);
        }
    }

    void ValidateCategories(List<EventCategory> categories, Auth auth) {
        boolean isGuest = (auth == null || auth.getRole() == AuthRole.GUEST);
        boolean hasUniversityOnlyContent = categories.size() > 1 || categories.getFirst() != EventCategory.EXTENSAO;

        if (isGuest && hasUniversityOnlyContent) {
            throw new AccessDeniedException(
                "Para acessar eventos de ensino ou pesquisa é necessário estar associado à universidade."
            );
        }
    }

    EventStatus ValidateStatus(String status) {
        if (status == null) {
            throw new InvalidOperationException("Status não informado.");
        }

        try {
            return EventStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidOperationException("Status inválido.");
        }
    }

    int ValidateEventImage(Event event, UUID imageId) {
        int index = 0;

       for (var image : event.getImages()) {
            if (image.id().equals(imageId)) {
                return index;
            }
            index++;
       }

        throw new ImageNotFoundException("A imagem selecionada não pertence ao evento.");
    }
}
