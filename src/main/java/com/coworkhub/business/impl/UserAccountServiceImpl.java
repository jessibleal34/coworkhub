

package com.coworkhub.business.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.UserAccountService;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.UserAccountRepository;

@Service
public class UserAccountServiceImpl implements UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountServiceImpl(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserAccount> findAll() {
        return userAccountRepository.findAll();
    }

    @Override
    public UserAccount findById(Long id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User account not found with id: " + id));
    }

    
@Override
public UserAccount save(UserAccount userAccount) {

    if (userAccount.getId() == null &&
            userAccountRepository.existsByUsername(userAccount.getUsername())) {

       throw new ResourceAlreadyExistsException(
        "Username already exists: " + userAccount.getUsername());
    }

    String encryptedPassword =
            passwordEncoder.encode(userAccount.getPassword());

    userAccount.setPassword(encryptedPassword);

    return userAccountRepository.save(userAccount);
}


    @Override
    public void delete(Long id) {
        UserAccount userAccount = findById(id);
        userAccountRepository.delete(userAccount);
    }
}
