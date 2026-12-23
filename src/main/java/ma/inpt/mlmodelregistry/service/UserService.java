
package ma.inpt.mlmodelregistry.service;

import ma.inpt.mlmodelregistry.dto.*;
import ma.inpt.mlmodelregistry.model.User;
import ma.inpt.mlmodelregistry.model.Location;
import ma.inpt.mlmodelregistry.repository.UserRepository;
import ma.inpt.mlmodelregistry.repository.ModelRepository;
import ma.inpt.mlmodelregistry.repository.EvaluationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final ModelRepository modelRepository;
    private final EvaluationRepository evaluationRepository;

    public UserService(UserRepository userRepository,
                       ModelRepository modelRepository,
                       EvaluationRepository evaluationRepository) {
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
        this.evaluationRepository = evaluationRepository;
    }

    // Afficher les utilisateurs avec pagination
    public ListResponse<UserPreviewDTO> getAllUsers(int page, int limit) {

        List<User> users = userRepository.findAll();

        users.sort(Comparator.comparing(
                User::getRegisterDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        List<UserPreviewDTO> data = users.stream()
                .skip((long) page * limit)
                .limit(limit)
                .map(this::toPreviewDTO)
                .toList();

        return new ListResponse<>(data, users.size(), page, limit);
    }

    // Consulter un utilisateur
    public UserFullDTO getUserById(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        return toFullDTO(user);
    }

    // Créer un utilisateur
    public UserFullDTO createUser(UserCreateDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email déjà utilisé");
        }

        if (dto.getDateOfBirth() != null &&
                (dto.getDateOfBirth().isBefore(LocalDate.of(1900, 1, 1))
                        || dto.getDateOfBirth().isAfter(LocalDate.now()))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Date de naissance invalide");
        }

        User user = new User();

        user.setTitle(dto.getTitle());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setOrganization(dto.getOrganization());
        user.setDateOfBirth(dto.getDateOfBirth());
        user.setPhone(dto.getPhone());
        user.setPicture(dto.getPicture());
        user.setRegisterDate(LocalDateTime.now().toString());

        if (dto.getLocation() != null) {
            user.setLocation(toLocation(dto.getLocation()));
        }

        return toFullDTO(userRepository.save(user));
    }

    // Modifier partiellement un utilisateur
    public UserFullDTO updateUser(String id, UserUpdateDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        if (dto.getDateOfBirth() != null &&
                (dto.getDateOfBirth().isBefore(LocalDate.of(1900, 1, 1))
                        || dto.getDateOfBirth().isAfter(LocalDate.now()))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Date de naissance invalide");
        }

        if (dto.getTitle() != null) user.setTitle(dto.getTitle());
        if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) user.setLastName(dto.getLastName());
        if (dto.getOrganization() != null) user.setOrganization(dto.getOrganization());
        if (dto.getDateOfBirth() != null) user.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getPicture() != null) user.setPicture(dto.getPicture());

        if (dto.getLocation() != null) {
            user.setLocation(toLocation(dto.getLocation()));
        }

        return toFullDTO(userRepository.save(user));
    }

    // Supprimer un utilisateur
    public void deleteUser(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        boolean hasModels = !modelRepository.findByOwnerId(id).isEmpty();
        boolean hasEvaluations = !evaluationRepository.findByAuthorId(id).isEmpty();

        if (hasModels || hasEvaluations) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer cet utilisateur : il possède des modèles ou des évaluations");
        }

        userRepository.delete(user);
    }

    // Conversion LocationDTO vers Location
    private Location toLocation(LocationDTO dto) {

        Location location = new Location();

        location.setStreet(dto.getStreet());
        location.setCity(dto.getCity());
        location.setState(dto.getState());
        location.setCountry(dto.getCountry());
        location.setTimezone(dto.getTimezone());

        return location;
    }

    // Conversion Location vers LocationDTO
    private LocationDTO toLocationDTO(Location location) {

        if (location == null) return null;

        LocationDTO dto = new LocationDTO();

        dto.setStreet(location.getStreet());
        dto.setCity(location.getCity());
        dto.setState(location.getState());
        dto.setCountry(location.getCountry());
        dto.setTimezone(location.getTimezone());

        return dto;
    }

    // Conversion User vers UserPreviewDTO
    private UserPreviewDTO toPreviewDTO(User user) {

        UserPreviewDTO dto = new UserPreviewDTO();

        dto.setId(user.getId());
        dto.setTitle(user.getTitle());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPicture(user.getPicture());

        return dto;
    }

    // Conversion User vers UserFullDTO
    private UserFullDTO toFullDTO(User user) {

        UserFullDTO dto = new UserFullDTO();

        dto.setId(user.getId());
        dto.setTitle(user.getTitle());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setOrganization(user.getOrganization());
        dto.setDateOfBirth(user.getDateOfBirth());
        dto.setRegisterDate(user.getRegisterDate());
        dto.setPhone(user.getPhone());
        dto.setPicture(user.getPicture());
        dto.setLocation(toLocationDTO(user.getLocation()));

        return dto;
    }
}
