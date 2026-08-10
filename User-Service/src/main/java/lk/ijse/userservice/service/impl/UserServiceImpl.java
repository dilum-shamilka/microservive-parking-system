package lk.ijse.userservice.service.impl;

import lk.ijse.userservice.dto.UserDTO;
import lk.ijse.userservice.entity.User;
import lk.ijse.userservice.repo.UserRepo;
import lk.ijse.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepo repo;

    @Override
    public String saveUser(UserDTO dto) {
        if (repo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("User already exists with email: " + dto.getEmail());
        }

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .role(dto.getRole())
                .contactNo(dto.getContactNo())
                .build();

        return repo.save(user).getUserId();
    }



    @Override
    public List<UserDTO> getAllUsers() {
        return repo.findAll().stream()
                .map(user -> new UserDTO(user.getUserId(), user.getName(), user.getEmail(), user.getContactNo(),user.getRole(), user.getPassword()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteUserByEmail(String email) {
        if (!repo.existsByEmail(email)) {
            return false;
        }
        repo.deleteByEmail(email);
        return true;
    }


    @Override
    public String updateUserByEmail(String email, UserDTO dto) {
        User user = repo.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found with email: " + email);
        }

        user.setName(dto.getName());
        user.setPassword(dto.getPassword());
        user.setContactNo(dto.getContactNo());
        user.setRole(dto.getRole());

        return repo.save(user).getUserId();
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        Optional<User> userOptional = Optional.ofNullable(repo.findByEmail(email));
        return userOptional.map(user -> new UserDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getContactNo(),
                user.getRole(),
                user.getPassword()
        )).orElse(null);
    }



    @Override
    public boolean login(String email, String password) {
        User user = repo.findByEmail(email);
        if (user == null) {
            return false; // User not found
        }
        // Simple password check (in production, hash passwords!)
        return user.getPassword().equals(password);
    }

}

