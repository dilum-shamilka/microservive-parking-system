package lk.ijse.userservice.service;

import lk.ijse.userservice.dto.UserDTO;

import java.util.List;

public interface UserService {
    String saveUser(UserDTO dto);
    List<UserDTO> getAllUsers();
    boolean login(String email, String password);
    boolean deleteUserByEmail(String email);
    String updateUserByEmail(String email, UserDTO dto);
    UserDTO getUserByEmail(String email);

}